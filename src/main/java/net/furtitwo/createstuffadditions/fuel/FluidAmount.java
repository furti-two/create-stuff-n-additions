package net.furtitwo.createstuffadditions.fuel;

import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/**
 * A fluid and an amount in mB, used by the mod's own tank code.
 * PORT: replaces NeoForge's {@code FluidStack} inside the mod (same getters: getFluid, getAmount, isEmpty).
 * The Fabric Transfer API (droplets, {@code FluidVariant}) is only used at the boundary, see {@link #toDroplets(long)}.
 */
public record FluidAmount(Fluid fluid, int amount) {
	public static final FluidAmount EMPTY = new FluidAmount(Fluids.EMPTY, 0);
	/** Fabric droplets per mB (FluidConstants.BUCKET = 81000 droplets = 1000 mB). */
	public static final long DROPLETS_PER_MB = 81;

	public Fluid getFluid() {
		return fluid;
	}

	public int getAmount() {
		return amount;
	}

	public boolean isEmpty() {
		return amount <= 0 || fluid == Fluids.EMPTY;
	}

	/** Same fluid (amounts ignored), the equivalent of {@code FluidStack.isFluidEqual}. */
	public boolean isFluidEqual(FluidAmount other) {
		return fluid.isSame(other.fluid);
	}

	public FluidAmount withAmount(int newAmount) {
		return newAmount <= 0 ? EMPTY : new FluidAmount(fluid, newAmount);
	}

	public static long toDroplets(long mb) {
		return mb * DROPLETS_PER_MB;
	}

	/** Rounded down: fractions of a mB are never stored. */
	public static int toMb(long droplets) {
		return (int) Math.min(Integer.MAX_VALUE, droplets / DROPLETS_PER_MB);
	}
}
