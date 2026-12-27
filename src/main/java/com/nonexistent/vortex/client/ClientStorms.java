package com.nonexistent.vortex.client;

import com.nonexistent.vortex.Vortex;
import com.nonexistent.vortex.storm.StormSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ClientStorms {
    private static List<StormSnapshot> snapshots = new ArrayList<>();

    public static void update(List<StormSnapshot> newSnapshots) {
        snapshots = newSnapshots;
        int stormCount = snapshots.size();
        Vortex.LOGGER.info("Client has  " + stormCount + " storms.");
    }

    public static List<StormSnapshot> getStorms() {
        return snapshots;
    }
}
