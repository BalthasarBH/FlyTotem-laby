package de.horstblocks.flytotem.core.listener;

import de.horstblocks.flytotem.core.FlyTotemAddon;
import de.horstblocks.flytotem.core.FlyTotemConfiguration;
import de.horstblocks.flytotem.core.config.WarningMode;
import de.horstblocks.flytotem.core.config.WarningSound;
import de.horstblocks.flytotem.core.totem.FlyTotemData;
import de.horstblocks.flytotem.core.totem.FlyTotemParser;
import de.horstblocks.flytotem.core.totem.FlyTotemTracker;
import de.horstblocks.flytotem.core.util.HorstBlocksServerCheck;
import net.labymod.api.Laby;
import net.labymod.api.client.Minecraft;
import net.labymod.api.client.chat.Title;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.format.NamedTextColor;
import net.labymod.api.client.component.format.TextDecoration;
import net.labymod.api.client.entity.player.ClientPlayer;
import net.labymod.api.client.world.item.ItemStack;
import net.labymod.api.event.Phase;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.client.lifecycle.GameTickEvent;
import net.labymod.api.event.client.network.server.ServerDisconnectEvent;

/**
 * Monitors the player's off-hand item every few client ticks on horstblocks.de and
 * emits a one-time chat or subtitle warning (plus selectable sound) when the FlyTotem
 * charge drops to or below the configured threshold.
 */
public class FlyTotemTickListener {

  private static final int CHECK_INTERVAL_TICKS = 4;

  private final FlyTotemAddon addon;
  private int tickCounter;
  private boolean warned;
  private ItemStack lastOffHandSnapshot;

  public FlyTotemTickListener(FlyTotemAddon addon) {
    this.addon = addon;
  }

  @Subscribe
  public void onGameTick(GameTickEvent event) {
    if (event.phase() != Phase.POST) {
      return;
    }

    FlyTotemConfiguration config = this.addon.configuration();
    if (!config.enabled().get()) {
      this.resetState();
      return;
    }

    this.tickCounter++;
    if (this.tickCounter % CHECK_INTERVAL_TICKS != 0) {
      return;
    }

    if (!HorstBlocksServerCheck.isOnHorstBlocks()) {
      this.resetState();
      return;
    }

    Minecraft minecraft = Laby.labyAPI().minecraft();
    ClientPlayer player = minecraft.getClientPlayer();
    if (player == null) {
      this.resetState();
      return;
    }

    ItemStack offHand = player.getOffHandItemStack();
    FlyTotemTracker tracker = this.addon.tracker();
    if (this.lastOffHandSnapshot == null || !ItemStack.matches(this.lastOffHandSnapshot, offHand)) {
      this.lastOffHandSnapshot = offHand != null && !offHand.isAir() ? offHand.copy() : null;
      FlyTotemData totemData = FlyTotemParser.parse(offHand);
      tracker.update(totemData);
    }

    if (!tracker.isHoldingTotem()) {
      return;
    }

    int capacity = tracker.maxCapacity();
    int threshold = FlyTotemTracker.effectiveThreshold(config.warningThreshold().get(), capacity);
    int charge = tracker.currentCharge();
    if (charge > threshold) {
      this.warned = false;
      return;
    }

    if (!this.warned) {
      this.warned = true;
      this.sendWarning(minecraft, config, charge, threshold, capacity);
    }
  }

  @Subscribe
  public void onServerDisconnect(ServerDisconnectEvent event) {
    this.tickCounter = 0;
    this.resetState();
  }

  private void resetState() {
    this.warned = false;
    this.lastOffHandSnapshot = null;
    this.addon.tracker().clear();
  }

  private void sendWarning(
      Minecraft minecraft,
      FlyTotemConfiguration config,
      int charge,
      int threshold,
      int capacity
  ) {
    WarningMode mode = config.warningMode().get();
    if (mode == WarningMode.SUBTITLE) {
      Component subtitle = Component.translatable(
          "horstblocks_flytotem.warning.subtitle",
          NamedTextColor.GOLD,
          Component.text(String.valueOf(charge), NamedTextColor.RED)
      );
      Title.builder()
          .title(Component.empty())
          .subTitle(subtitle)
          .timing(5, 35, 10)
          .show();
    } else {
      String thresholdLabel = capacity > 0
          ? threshold + " (" + Math.round((threshold * 100.0) / capacity) + "%)"
          : String.valueOf(threshold);

      Component body = Component.translatable(
          "horstblocks_flytotem.warning.low_charge",
          NamedTextColor.YELLOW,
          Component.text(thresholdLabel, NamedTextColor.YELLOW)
      );

      Component chatMessage = Component.text("F", NamedTextColor.GOLD, TextDecoration.BOLD)
          .append(Component.text("lyTotem ", NamedTextColor.YELLOW, TextDecoration.BOLD))
          .append(Component.text("» ", NamedTextColor.DARK_GRAY))
          .append(body);
      minecraft.chatExecutor().displayClientMessage(chatMessage);
    }

    WarningSound sound = config.warningSound().get();
    if (sound != null && sound.location() != null) {
      minecraft.sounds().playSound(sound.location(), 1.0F, sound.pitch());
    }
  }
}
