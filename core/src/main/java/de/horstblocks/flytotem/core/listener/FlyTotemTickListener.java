package de.horstblocks.flytotem.core.listener;

import de.horstblocks.flytotem.core.FlyTotemConfiguration;
import de.horstblocks.flytotem.core.FlyTotemWarnAddon;
import de.horstblocks.flytotem.core.totem.FlyTotemData;
import de.horstblocks.flytotem.core.totem.FlyTotemParser;
import de.horstblocks.flytotem.core.util.HorstBlocksServerCheck;
import net.labymod.api.Laby;
import net.labymod.api.client.Minecraft;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.format.NamedTextColor;
import net.labymod.api.client.entity.player.ClientPlayer;
import net.labymod.api.client.resources.ResourceLocation;
import net.labymod.api.client.world.item.ItemStack;
import net.labymod.api.event.Phase;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.client.lifecycle.GameTickEvent;
import net.labymod.api.event.client.network.server.ServerDisconnectEvent;

/**
 * Monitors the player's off-hand item every few client ticks and emits a one-time
 * actionbar (and optional sound) warning when the FlyTotem charge drops to or below
 * the configured threshold.
 */
public class FlyTotemTickListener {

  private static final int CHECK_INTERVAL_TICKS = 4;
  private static final ResourceLocation WARNING_SOUND =
      ResourceLocation.create("minecraft", "block.note_block.pling");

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
      this.sendWarning(minecraft, config, charge, totemData.capacity());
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
      int charge,
      int capacity
  ) {
    Component message = Component.translatable(
        "horstblocks_flytotem.warning.low_charge",
        NamedTextColor.RED,
        Component.text(String.valueOf(charge), NamedTextColor.GOLD),
        Component.text(String.valueOf(capacity), NamedTextColor.YELLOW)
    );
    minecraft.chatExecutor().displayActionBar(message);

    if (config.soundEnabled().get()) {
      minecraft.sounds().playSound(WARNING_SOUND, 1.0F, 0.8F);
    }
  }
}
