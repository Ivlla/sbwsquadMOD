package tech.squadmc.squadmcor;

/** Включается на время travel() грузовика: миксин тогда оставляет оригинальные значения SBW. */
public final class StockWheelPhysics {
    public static final ThreadLocal<Boolean> ACTIVE = ThreadLocal.withInitial(() -> false);

    private StockWheelPhysics() {}
}
