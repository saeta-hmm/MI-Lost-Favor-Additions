package dev.saeta.milf.networking.data;

import net.minecraft.util.ByIdMap;

import java.util.function.IntFunction;

public enum GrecallConcoctionTier {
    T1(0),
    T2(1);

    private final int id;

    GrecallConcoctionTier(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public static final IntFunction<GrecallConcoctionTier> BY_ID = ByIdMap.continuous(
            GrecallConcoctionTier::getId,
            GrecallConcoctionTier.values(),
            ByIdMap.OutOfBoundsStrategy.ZERO
    );
}
