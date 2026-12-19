package de.horstblocks.flytotem.core.totem;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.labymod.api.client.component.Component;
import net.labymod.api.client.component.serializer.plain.PlainTextComponentSerializer;
import net.labymod.api.client.resources.ResourceLocation;
import net.labymod.api.client.world.item.ItemStack;
import net.labymod.api.component.data.BuiltinDataComponents;
import net.labymod.api.component.data.DataComponentContainer;
import net.labymod.api.nbt.tags.NBTTagCompound;

/**
 * Extracts flight charge information from a HorstBlocks "Totem der Flugkraft" ItemStack
 * using LabyMod's DataComponentContainer API with a lore fallback.
 */
public final class FlyTotemParser {

  private static final String MINECRAFT_NAMESPACE = "minecraft";
  private static final String TOTEM_PATH = "totem_of_undying";
  private static final String CUSTOM_NAME = "Totem der Flugkraft";

  private static final String PUBLIC_BUKKIT_VALUES = "PublicBukkitValues";
  private static final String KEY_TOOL = "horstblocks:tool";
  private static final String TOOL_VALUE = "fly_totem";
  private static final String KEY_CHARGE = "horstblocks:fly_charge";
  private static final String KEY_CAPACITY = "horstblocks:fly_capacity";

  private static final Pattern LORE_PATTERN = Pattern.compile("Flugkraft:\\s*(\\d+)\\s*/\\s*(\\d+)");

  private FlyTotemParser() {
  }

  /**
   * Parses the given {@link ItemStack} as a HorstBlocks FlyTotem.
   *
   * @param itemStack the item stack to inspect
   * @return parsed charge data, or {@code null} if the item is not a FlyTotem
   */
  public static FlyTotemData parse(ItemStack itemStack) {
    if (itemStack == null || itemStack.isAir()) {
      return null;
    }

    ResourceLocation identifier = itemStack.getAsItem().getIdentifier();
    if (identifier == null
        || !MINECRAFT_NAMESPACE.equals(identifier.getNamespace())
        || !TOTEM_PATH.equals(identifier.getPath())) {
      return null;
    }

    if (itemStack.hasDataComponentContainer()) {
      DataComponentContainer container = itemStack.getDataComponentContainer();
      Object customDataObj = container.get(BuiltinDataComponents.CUSTOM_DATA);
      if (customDataObj instanceof NBTTagCompound customData
          && customData.contains(PUBLIC_BUKKIT_VALUES)) {
        NBTTagCompound bukkitValues = customData.getCompound(PUBLIC_BUKKIT_VALUES);
        if (bukkitValues != null && bukkitValues.contains(KEY_TOOL)) {
          if (!TOOL_VALUE.equals(bukkitValues.getString(KEY_TOOL))) {
            return null;
          }

          if (bukkitValues.contains(KEY_CHARGE)) {
            int charge = bukkitValues.getInt(KEY_CHARGE);
            int capacity = bukkitValues.contains(KEY_CAPACITY)
                ? bukkitValues.getInt(KEY_CAPACITY)
                : charge;
            return new FlyTotemData(charge, capacity);
          }

          return parseFromLore(itemStack);
        }
      }
    }

    Component displayName = itemStack.getDisplayName();
    if (displayName != null) {
      String plainName = PlainTextComponentSerializer.plainText().serialize(displayName);
      if (plainName.contains(CUSTOM_NAME)) {
        return parseFromLore(itemStack);
      }
    }

    return null;
  }

  private static FlyTotemData parseFromLore(ItemStack itemStack) {
    List<Component> tooltipLines = itemStack.getTooltipLines(false);
    if (tooltipLines == null || tooltipLines.isEmpty()) {
      return null;
    }

    PlainTextComponentSerializer serializer = PlainTextComponentSerializer.plainText();
    for (int i = 0; i < tooltipLines.size(); i++) {
      Component line = tooltipLines.get(i);
      if (line == null) {
        continue;
      }

      String plainLine = serializer.serialize(line);
      Matcher matcher = LORE_PATTERN.matcher(plainLine);
      if (matcher.find()) {
        try {
          int charge = Integer.parseInt(matcher.group(1));
          int capacity = Integer.parseInt(matcher.group(2));
          return new FlyTotemData(charge, capacity);
        } catch (NumberFormatException ignored) {
          return null;
        }
      }
    }

    return null;
  }
}
