package com.nonexistent.vortex.storm;

import com.nonexistent.vortex.Vortex;

import java.util.ArrayList;

public class StormManager {
    private ArrayList<Storm> storms = new ArrayList<>();

    public void addStorm(Storm storm) {
        storms.add(storm);
    }

    public void tick() {
        for (Storm storm : storms) {
            storm.tick();
            if (storm.getAge() % 20 == 0) {
                Vortex.LOGGER.info(storm.toString());
            }
        }
        if (storms.removeIf(Storm::isDead)) {
            Vortex.LOGGER.info("Storm fizzled out :(");
        }
    }

    public void clearStorms() {
        storms.clear();
        Vortex.LOGGER.info("Cleared all storms.");
    }

    public int getStormCount() {
        return storms.size();
    }

    public ArrayList<StormSnapshot> getSnapshots() {
        ArrayList<StormSnapshot> snapshots = new ArrayList<>();
        for (Storm storm : storms) {
            StormSnapshot snapshot = storm.toSnapshot();
            snapshots.add(snapshot);
        }
        return snapshots;
    }
}
