package com.nonexistent.vortex.storm;

import com.nonexistent.vortex.Config;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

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

    public Vec3 getPushAt(double otherX, double otherZ) {
        double windStrengthFactor = Config.WIND_STRENGTH.get();
        double wind = getWindAt(otherX, otherZ) * windStrengthFactor;
        double distance = distanceTo(otherX, otherZ);
        double directionX = (x - otherX) / distance;
        double directionZ = (z - otherZ) / distance;
        double spinX = -directionZ;
        double spinZ = directionX;
        double lift = wind * Config.LIFT_FACTOR.get();

        if (type() == StormType.SUPERCELL) {
            if (distance >= 1) {
                return new Vec3((wind * (directionX + spinX)), lift, (wind * (directionZ + spinZ)));
            }
        } else {
            return new Vec3((wind * 0.3), 0, (wind * 0.3));
        }

        return Vec3.ZERO;
    }

    public boolean isTooHigh (Level level, Entity entity) {
        double groundY = level.getHeight(Heightmap.Types.MOTION_BLOCKING,  (int) x, (int) z);
        double cloudY = groundY + Config.FUNNEL_HEIGHT.get();
        return entity.getY() > cloudY + 8;
    }

}











