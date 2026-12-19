package de.horstblocks.flytotem.core;

import de.horstblocks.flytotem.core.config.WarningMode;
import de.horstblocks.flytotem.core.config.WarningSound;
import net.labymod.api.addon.AddonConfig;
import net.labymod.api.client.gui.screen.key.Key;
import net.labymod.api.client.gui.screen.widget.widgets.input.KeybindWidget.KeyBindSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.SliderWidget.SliderSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.SwitchWidget.SwitchSetting;
import net.labymod.api.client.gui.screen.widget.widgets.input.dropdown.DropdownWidget.DropdownSetting;
import net.labymod.api.configuration.loader.annotation.ConfigName;
import net.labymod.api.configuration.loader.property.ConfigProperty;
import net.labymod.api.configuration.settings.annotation.SettingSection;

@ConfigName("settings")
public class FlyTotemConfiguration extends AddonConfig {

  @SwitchSetting
  private final ConfigProperty<Boolean> enabled = new ConfigProperty<>(true);

  @SettingSection("warning")
  @DropdownSetting
  private final ConfigProperty<WarningMode> warningMode = new ConfigProperty<>(WarningMode.CHAT);

  @SliderSetting(min = 50.0F, max = 500.0F, steps = 50.0F)
  private final ConfigProperty<Integer> warningThreshold = new ConfigProperty<>(100);

  @DropdownSetting
  private final ConfigProperty<WarningSound> warningSound = new ConfigProperty<>(WarningSound.PLING);

  @SettingSection("controls")
  @KeyBindSetting
  private final ConfigProperty<Key> autofillHotkey = new ConfigProperty<>(Key.NONE);

  @SettingSection("server")
  @SwitchSetting
  private final ConfigProperty<Boolean> onlyOnHorstBlocks = new ConfigProperty<>(false);

  @Override
  public ConfigProperty<Boolean> enabled() {
    return this.enabled;
  }

  public ConfigProperty<WarningMode> warningMode() {
    return this.warningMode;
  }

  public ConfigProperty<Integer> warningThreshold() {
    return this.warningThreshold;
  }

  public ConfigProperty<WarningSound> warningSound() {
    return this.warningSound;
  }

  public ConfigProperty<Key> autofillHotkey() {
    return this.autofillHotkey;
  }

  public ConfigProperty<Boolean> onlyOnHorstBlocks() {
    return this.onlyOnHorstBlocks;
  }
}
