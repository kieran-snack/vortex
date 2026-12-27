package com.nonexistent.vortex.network;

import com.nonexistent.vortex.Vortex;
import com.nonexistent.vortex.storm.StormSnapshot;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public record StormSyncPayload(List<StormSnapshot> snapshots) implements CustomPacketPayload {
    public static final Type<StormSyncPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Vortex.MODID, "storm_sync"));

    public static final StreamCodec<ByteBuf, StormSyncPayload> STREAM_CODEC = StreamCodec.composite(
            StormSnapshot.STREAM_CODEC.apply(ByteBufCodecs.list()), StormSyncPayload::snapshots,
            StormSyncPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
