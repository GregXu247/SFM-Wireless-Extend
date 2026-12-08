package dev.sfmwirelessextend.antenna;

import dev.sfmwirelessextend.ServerConfig;
import net.minecraft.util.StringRepresentable;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Antenna reach tiers. Stored as the {@code tier} block state property. */
public enum AntennaTier implements StringRepresentable {
    BASIC("basic"),
    ADVANCED("advanced"),
    DIMENSIONAL("dimensional");

    private final String serializedName;

    AntennaTier(String serializedName) {
        this.serializedName = serializedName;
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }

    /** Whether this tier reaches every loaded position in the antenna's dimension. */
    public boolean coversDimension() {
        return this == DIMENSIONAL;
    }

    /**
     * Reach along each axis; only meaningful when {@link #coversDimension()} is false. Before the
     * server config is loaded (client tooltips in menus, JEI, creative search) the default is shown.
     */
    public int range() {
        ModConfigSpec.IntValue value = switch (this) {
            case BASIC -> ServerConfig.BASIC_RANGE;
            case ADVANCED -> ServerConfig.ADVANCED_RANGE;
            case DIMENSIONAL -> null;
        };
        if (value == null) {
            return Integer.MAX_VALUE;
        }
        return ServerConfig.SPEC.isLoaded() ? value.getAsInt() : value.getDefault();
    }
}
