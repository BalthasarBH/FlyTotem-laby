package de.horstblocks.flytotem.core.totem;

/**
 * Stores the current off-hand FlyTotem charge and capacity so both the warning
 * listener and the HUD widget can access them from a single source of truth.
 */
public final class FlyTotemTracker {

  private volatile int currentCharge;
  private volatile int maxCapacity;
  private volatile boolean holdingTotem;

  public void update(FlyTotemData data) {
    if (data == null) {
      this.clear();
      return;
    }

    this.currentCharge = data.charge();
    this.maxCapacity = data.capacity();
    this.holdingTotem = true;
  }

  public void clear() {
    this.currentCharge = 0;
    this.maxCapacity = 0;
    this.holdingTotem = false;
  }

  public int currentCharge() {
    return this.currentCharge;
  }

  public int maxCapacity() {
    return this.maxCapacity;
  }

  public boolean isHoldingTotem() {
    return this.holdingTotem;
  }
}
