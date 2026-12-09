package dev.sfmwirelessextend.registry;

import com.mojang.serialization.Codec;
import dev.sfmwirelessextend.SfmWirelessExtend;
import dev.sfmwirelessextend.label.BatchRadius;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModDataComponents {
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, SfmWirelessExtend.MOD_ID);

    /** Wireless batch-label radius stored on an SFM label gun (absent = {@link BatchRadius#DEFAULT}). */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> BATCH_RADIUS =
            COMPONENTS.registerComponentType("batch_radius", builder -> builder
                    .persistent(Codec.intRange(0, BatchRadius.MAX))
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    private ModDataComponents() {
    }
}
