package com.nonexistent.vortex.storm;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record StormSnapshot(double x, double z, double intensity, StormType type) {
    public static final StreamCodec<ByteBuf, StormSnapshot> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, StormSnapshot::x,
            ByteBufCodecs.DOUBLE, StormSnapshot::z,
            ByteBufCodecs.DOUBLE, StormSnapshot::intensity,
            ByteBufCodecs.STRING_UTF8.map(StormType::valueOf, StormType::name), StormSnapshot::type,
            StormSnapshot::new
    );

    public double distanceTo(double otherX, double otherZ) {
        return Math.hypot(otherX - x, otherZ - z);
    }

    public double getWindAt(double otherX, double otherZ) {
        double distance = distanceTo(otherX, otherZ);
        double radius = 50;
        if (distance > radius) {
            return 0;
        }
        double wind = (1 - distance / radius) * intensity;
        return wind;
    }

}
