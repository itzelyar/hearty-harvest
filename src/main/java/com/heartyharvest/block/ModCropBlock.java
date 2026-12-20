package com.heartyharvest.block;

import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;

import java.util.function.Supplier;

/** A normal 8-stage crop (like wheat) that knows which item plants it. */
public class ModCropBlock extends CropBlock {
    private final Supplier<? extends ItemLike> seed;

    public ModCropBlock(Properties properties, Supplier<? extends ItemLike> seed) {
        super(properties);
        this.seed = seed;
    }

    // Vanilla uses this for "pick block" (middle click) on the crop.
    protected ItemLike getBaseSeedId() {
        return seed.get();
    }
}
