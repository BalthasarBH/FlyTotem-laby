package de.horstblocks.flytotem.core.listener;

import de.horstblocks.flytotem.core.FlyTotemConfiguration;
import de.horstblocks.flytotem.core.FlyTotemWarnAddon;
import de.horstblocks.flytotem.core.util.HorstBlocksServerCheck;
import java.util.regex.Pattern;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.serializer.plain.PlainTextComponentSerializer;
import net.labymod.api.event.Phase;
import net.labymod.api.event.Subscribe;
import net.labymod.api.event.client.chat.ActionBarReceiveEvent;

/**
 * Suppresses the server-side "Flugkraft: X / Y" actionbar on horstblocks.de when
 * configured, preventing duplicate display alongside the LabyMod HUD widget.
 */
public class FlyTotemActionBarListener {

  private static final Pattern SERVER_FLIGHT_PATTERN =
      Pattern.compile("Flugkraft:\\s*\\d+\\s*/\\s*\\d+");

  private final FlyTotemWarnAddon addon;

  public FlyTotemActionBarListener(FlyTotemWarnAddon addon) {
    this.addon = addon;
  }

  @Subscribe
  public void onActionBarReceive(ActionBarReceiveEvent event) {
    if (event.phase() != Phase.PRE) {
      return;
    }

    FlyTotemConfiguration config = this.addon.configuration();
    if (!config.enabled().get() || !config.hideServerFlightText().get()) {
      return;
    }

    if (!HorstBlocksServerCheck.isOnHorstBlocks()) {
      return;
    }

    Component message = event.getMessage();
    if (message == null) {
      return;
    }

    String plainText = PlainTextComponentSerializer.plainText().serialize(message);
    if (SERVER_FLIGHT_PATTERN.matcher(plainText).find()) {
      event.setCancelled(true);
    }
  }
}
