package de.horstblocks.flytotem.core.listener;

import de.horstblocks.flytotem.core.FlyTotemConfiguration;
import de.horstblocks.flytotem.core.FlyTotemWarnAddon;
import de.horstblocks.flytotem.core.totem.FlyTotemData;
import de.horstblocks.flytotem.core.totem.FlyTotemParser;
import de.horstblocks.flytotem.core.util.HorstBlocksServerCheck;
import net.labymod.api.Laby;
import net.labymod.api.client.Minecraft;
import net.labymod.api.client.entity.player.ClientPlayer;
import net.labymod.api.client.gui.screen.key.Key;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.client.input.KeyEvent;

/**
 * Listens for the configured autofill hotkey and executes {@code /totem fill}
 * when the player is ingame and holding a FlyTotem in their off-hand.
 */
public class FlyTotemKeyListener {

  private static final String AUTOFILL_COMMAND = "/totem fill";

  private final FlyTotemWarnAddon addon;

  public FlyTotemKeyListener(FlyTotemWarnAddon addon) {
    this.addon = addon;
  }

  @Subscribe
  public void onKey(KeyEvent event) {
    if (event.state() != KeyEvent.State.PRESS) {
      return;
    }

    FlyTotemConfiguration config = this.addon.configuration();
    if (!config.enabled().get() || !config.enableAutofillHotkey().get()) {
      return;
    }

    Key configuredKey = config.autofillHotkey().get();
    if (configuredKey == null || configuredKey == Key.NONE || !configuredKey.equals(event.key())) {
      return;
    }

    if (config.onlyOnHorstBlocks().get() && !HorstBlocksServerCheck.isOnHorstBlocks()) {
      return;
    }

    Minecraft minecraft = Laby.labyAPI().minecraft();
    if (!minecraft.isIngame() || !minecraft.isWorldInputActive()) {
      return;
    }

    ClientPlayer player = minecraft.getClientPlayer();
    if (player == null) {
      return;
    }

    FlyTotemData totemData = FlyTotemParser.parse(player.getOffHandItemStack());
    if (totemData == null) {
      return;
    }

    this.addon.sendMessage(AUTOFILL_COMMAND);
  }
}
