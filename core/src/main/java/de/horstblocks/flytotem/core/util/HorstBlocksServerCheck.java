package de.horstblocks.flytotem.core.util;

import java.util.Locale;
import net.labymod.api.Laby;
import net.labymod.api.client.network.server.ServerAddress;
import net.labymod.api.client.network.server.ServerData;

/**
 * Utility for checking whether the client is currently connected to horstblocks.de.
 */
public final class HorstBlocksServerCheck {

  private static final String HORSTBLOCKS_HOST = "horstblocks.de";
  private static final String HORSTBLOCKS_SUBDOMAIN_SUFFIX = ".horstblocks.de";

  private HorstBlocksServerCheck() {
  }

  /**
   * Returns {@code true} if the active server connection targets {@code horstblocks.de}
   * or one of its subdomains.
   */
  public static boolean isOnHorstBlocks() {
    ServerData serverData = Laby.labyAPI().serverController().getCurrentServerData();
    if (serverData == null) {
      return false;
    }

    ServerAddress address = serverData.address();
    if (address == null || address.getHost() == null) {
      return false;
    }

    String host = address.getHost().toLowerCase(Locale.ROOT);
    return HORSTBLOCKS_HOST.equals(host) || host.endsWith(HORSTBLOCKS_SUBDOMAIN_SUFFIX);
  }
}
