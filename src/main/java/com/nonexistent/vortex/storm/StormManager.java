package com.nonexistent.vortex.storm;

import java.util.ArrayList;

public class StormManager {
    private ArrayList<Storm> storms = new ArrayList<>();

    public void addStorm(Storm storm) {
        storms.add(storm);
    }

    public void tick() {
        for (Storm storm : storms) {
            storm.tick();
        }
    }
}
