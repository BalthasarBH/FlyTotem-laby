package de.horstblocks.flytotem.core.totem;

/**
 * Stores the current off-hand FlyTotem charge and capacity so both the warning
 * listener and the HUD widget can access them from a single source of truth.
 */
public final class FlyTotemTracker {

  public static final int DEFAULT_MAX_THRESHOLD = 500;
  public static final int MIN_THRESHOLD = 10;

  private volatile int currentCharge;
  private volatile int maxCapacity;
  private volatile boolean holdingTotem;

  /**
   * Computes the maximum allowed warning threshold (half of the totem capacity,
   * rounded down to a multiple of 10, minimum 10).
   */
  public static int maxAllowedThreshold(int capacity) {
    return capacity >= 20
        ? Math.max(MIN_THRESHOLD, ((capacity / 2) / 10) * 10)
        : DEFAULT_MAX_THRESHOLD;
  }

  /**
   * Clamps {@code configuredThreshold} against {@link #maxAllowedThreshold(int)}
   * when a valid capacity is known.
   */
  public static int effectiveThreshold(int configuredThreshold, int capacity) {
    if (capacity < 20) {
      return configuredThreshold;
    }
    return Math.min(configuredThreshold, maxAllowedThreshold(capacity));
  }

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
