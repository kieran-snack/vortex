package com.nonexistent.vortex.storm;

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

        return false;
    }
}
