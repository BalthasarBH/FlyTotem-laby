package de.horstblocks.flytotem.core;

import de.horstblocks.flytotem.core.listener.FlyTotemKeyListener;
import de.horstblocks.flytotem.core.listener.FlyTotemTickListener;
import net.labymod.api.addon.LabyAddon;
import net.labymod.api.models.addon.annotation.AddonMain;

@AddonMain
public class FlyTotemWarnAddon extends LabyAddon<FlyTotemConfiguration> {

  @Override
  protected void enable() {
    this.registerSettingCategory();
    this.registerListener(new FlyTotemTickListener(this));
    this.registerListener(new FlyTotemKeyListener(this));
  }

  @Override
  protected Class<FlyTotemConfiguration> configurationClass() {
    return FlyTotemConfiguration.class;
  }
}
