package com.nonexistent.vortex.storm;

import net.minecraft.nbt.CompoundTag;

public class Storm {
    private double x; // X coordinate of storm
    private double z; // Z coordinate of storm
    private double velocityX; // Speed of storm in x
    private double velocityZ; // Speed of storm in z
    private double intensity; // How intense the storm is
    private int age; // How long storm has been alive (live long and prosper 🖖)
    private int lifespan; // How long storm goes on for (ticks)

    // Constructor & setting fields
    public Storm (double x, double z, double velocityX, double velocityZ, double intensity, int lifespan) {
        this.x = x;
        this.z = z;
        this.velocityX = velocityX;
        this.velocityZ = velocityZ;
        this.intensity = intensity;
        this.lifespan = lifespan;

    }

    public void tick() {
        x = x + velocityX;
        z = z + velocityZ;
        age = age + 1;
    }

    @Override
    public String toString() {
        double progress = getProgress();
        double currentIntensity = getCurrentIntensity();
        return "Storm at " + "(" + x + " ,  " + z +  "), " + age + " of " + lifespan + " ticks old, progress " + progress + "/1, " + currentIntensity + " intensity";
    }

    public int getAge() {
        return age;
    }

    public boolean isDead() {
        return age >= lifespan;
    }

    public double getProgress() {
        return (double) age / lifespan;
    }

    public double getCurrentIntensity () {
        return Math.sin(getProgress() * Math.PI) * intensity;
    }

    public StormSnapshot toSnapshot() {
        double currentIntensity = getCurrentIntensity();
        return new StormSnapshot(x, z, currentIntensity);
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putDouble("x", x);
        tag.putDouble("z", z);
        tag.putDouble("velocityX", velocityX);
        tag.putDouble("velocityZ", velocityZ);
        tag.putDouble("intensity", intensity);
        tag.putInt("age", age);
        tag.putInt("lifespan", lifespan);
        return tag;
    }


    public static Storm load(CompoundTag tag) {
        Storm storm = new Storm(
                tag.getDouble("x"),
                tag.getDouble("z"),
                tag.getDouble("velocityX"),
                tag.getDouble("velocityZ"),
                tag.getDouble("intensity"),
                tag.getInt("lifespan"));
        storm.age = tag.getInt("age");
        return storm;

    }

}