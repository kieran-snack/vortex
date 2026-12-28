package com.nonexistent.vortex.storm;

import com.nonexistent.vortex.Config;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

public class Shelter {
    public static boolean isSheltered(Level level, Entity entity) {
        double roofY = level.getHeight(Heightmap.Types.MOTION_BLOCKING, entity.getBlockX(), entity.getBlockZ());
        double eyeY = entity.getEyeY();

        if (roofY > eyeY) {
            return true;
        }

        double east = level.getHeight(Heightmap.Types.MOTION_BLOCKING, entity.getBlockX() + 6, entity.getBlockZ());
        double west = level.getHeight(Heightmap.Types.MOTION_BLOCKING, entity.getBlockX() - 6, entity.getBlockZ());
        double south = level.getHeight(Heightmap.Types.MOTION_BLOCKING, entity.getBlockX(), entity.getBlockZ() + 6);
        double north = level.getHeight(Heightmap.Types.MOTION_BLOCKING, entity.getBlockX(), entity.getBlockZ() - 6);

        double groundY = (east + west + south + north) / 4; // finding average
        double depth = groundY - eyeY;

        if (depth > Config.SAFE_DEPTH.get()) {
            return true;
        }
        return false;
    }
}
