package de.horstblocks.flytotem.core.listener;

import de.horstblocks.flytotem.core.FlyTotemConfiguration;
import de.horstblocks.flytotem.core.FlyTotemWarnAddon;
import de.horstblocks.flytotem.core.config.WarningMode;
import de.horstblocks.flytotem.core.config.WarningSound;
import de.horstblocks.flytotem.core.totem.FlyTotemData;
import de.horstblocks.flytotem.core.totem.FlyTotemParser;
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
 * Monitors the player's off-hand item every few client ticks and emits a one-time
 * chat or subtitle warning (plus selectable sound) when the FlyTotem charge drops
 * to or below the configured threshold.
 */
public class FlyTotemTickListener {

  private static final int CHECK_INTERVAL_TICKS = 4;

  private final FlyTotemWarnAddon addon;
  private int tickCounter;
  private boolean warned;

  public FlyTotemTickListener(FlyTotemWarnAddon addon) {
    this.addon = addon;
  }

  @Subscribe
  public void onGameTick(GameTickEvent event) {
    if (event.phase() != Phase.POST) {
      return;
    }

    FlyTotemConfiguration config = this.addon.configuration();
    if (!config.enabled().get()) {
      this.warned = false;
      return;
    }

    this.tickCounter++;
    if (this.tickCounter % CHECK_INTERVAL_TICKS != 0) {
      return;
    }

    if (config.onlyOnHorstBlocks().get() && !HorstBlocksServerCheck.isOnHorstBlocks()) {
      this.warned = false;
      return;
    }

    Minecraft minecraft = Laby.labyAPI().minecraft();
    ClientPlayer player = minecraft.getClientPlayer();
    if (player == null) {
      this.warned = false;
      return;
    }

    ItemStack offHand = player.getOffHandItemStack();
    FlyTotemData totemData = FlyTotemParser.parse(offHand);
    if (totemData == null) {
      return;
    }

    int threshold = config.warningThreshold().get();
    int charge = totemData.charge();
    if (charge > threshold) {
      this.warned = false;
      return;
    }

    if (!this.warned) {
      this.warned = true;
      this.sendWarning(minecraft, config, threshold, totemData.capacity());
    }
  }

  @Subscribe
  public void onServerDisconnect(ServerDisconnectEvent event) {
    this.warned = false;
    this.tickCounter = 0;
  }

  private void sendWarning(
      Minecraft minecraft,
      FlyTotemConfiguration config,
      int threshold,
      int capacity
  ) {
    String thresholdLabel = capacity > 0
        ? Math.round((threshold * 100.0) / capacity) + "%"
        : String.valueOf(threshold);

    Component body = Component.translatable(
        "horstblocks_flytotem.warning.low_charge",
        NamedTextColor.YELLOW,
        Component.text(thresholdLabel, NamedTextColor.YELLOW)
    );

    WarningMode mode = config.warningMode().get();
    if (mode == WarningMode.SUBTITLE) {
      Title.builder()
          .title(Component.empty())
          .subTitle(body)
          .timing(5, 40, 10)
          .show();
    } else {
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
