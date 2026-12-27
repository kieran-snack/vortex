package com.nonexistent.vortex.storm;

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

    public double distanceTo(double otherX, double otherZ) {
        return Math.hypot(otherX - x, otherZ - z);
    }

    public double getWindAt(double otherX, double otherZ) {
        double distance = distanceTo(otherX, otherZ);
        double radius = 50;
        if (distance > radius) {
            return 0;
        }
        double wind = (1 - distance / radius) * getCurrentIntensity();
        return wind;
    }
}