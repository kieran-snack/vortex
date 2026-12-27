package com.nonexistent.vortex.network;

import com.nonexistent.vortex.Vortex;
import com.nonexistent.vortex.storm.StormSnapshot;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public record StormSyncPayload(List<StormSnapshot> snapshots) implements CustomPacketPayload {
    public static final Type<StormSyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Vortex.MODID, "storm_sync"));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
