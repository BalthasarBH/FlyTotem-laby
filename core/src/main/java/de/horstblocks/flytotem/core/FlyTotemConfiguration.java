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

@ConfigName("settings")
public class FlyTotemConfiguration extends AddonConfig {

  @SwitchSetting
  private final ConfigProperty<Boolean> enabled = new ConfigProperty<>(true);

  @DropdownSetting
  private final ConfigProperty<WarningMode> warningMode = new ConfigProperty<>(WarningMode.CHAT);

  @SliderSetting(min = 10.0F, max = 500.0F, steps = 10.0F)
  private final ConfigProperty<Integer> warningThreshold = new ConfigProperty<>(100);

  @DropdownSetting
  private final ConfigProperty<WarningSound> warningSound = new ConfigProperty<>(WarningSound.PLING);

  @SwitchSetting
  private final ConfigProperty<Boolean> hideServerFlightText = new ConfigProperty<>(true);

  @KeyBindSetting
  private final ConfigProperty<Key> autofillHotkey = new ConfigProperty<>(Key.NONE);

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

  public ConfigProperty<Boolean> hideServerFlightText() {
    return this.hideServerFlightText;
  }

  public ConfigProperty<Key> autofillHotkey() {
    return this.autofillHotkey;
  }
}
