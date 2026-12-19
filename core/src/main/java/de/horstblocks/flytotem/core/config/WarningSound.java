package de.horstblocks.flytotem.core.config;

import net.labymod.api.client.resources.ResourceLocation;

/**
 * Selectable sound effects played when a low-charge warning is triggered.
 */
public enum WarningSound {
  NONE(null, 1.0F),
  PLING(ResourceLocation.create("minecraft", "block.note_block.pling"), 0.8F),
  BELL(ResourceLocation.create("minecraft", "block.bell.use"), 1.0F),
  ANVIL(ResourceLocation.create("minecraft", "block.anvil.land"), 1.0F),
  LEVEL_UP(ResourceLocation.create("minecraft", "entity.player.levelup"), 1.0F),
  EXPERIENCE_ORB(ResourceLocation.create("minecraft", "entity.experience_orb.pickup"), 1.0F);

  private final ResourceLocation location;
  private final float pitch;

  WarningSound(ResourceLocation location, float pitch) {
    this.location = location;
    this.pitch = pitch;
  }

  public ResourceLocation location() {
    return this.location;
  }

  public float pitch() {
    return this.pitch;
  }
}
