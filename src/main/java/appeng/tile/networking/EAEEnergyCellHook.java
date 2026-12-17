package appeng.tile.networking;

/**
 * TileEnergyCell#setInternalMaxPower is package-private (AE2's own TileDenseEnergyCell calls it
 * from inside this package) and getInternalMaxPower is private, so there is no public way to give
 * an energy cell a different capacity. This shim lives in AE2's package purely to reach that
 * setter — same trick AE2 uses itself, no reflection, no coremod.
 */
public final class EAEEnergyCellHook {

    private EAEEnergyCellHook() {
    }

    public static void setMaxPower(TileEnergyCell cell, double maxPower) {
        cell.setInternalMaxPower(maxPower);
    }
}
