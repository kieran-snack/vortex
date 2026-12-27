package com.nonexistent.vortex.storm;

import com.nonexistent.vortex.Vortex;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.saveddata.SavedData;

import java.lang.annotation.Native;
import java.util.ArrayList;

public class StormManager extends SavedData {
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
        setDirty();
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

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag stormList = new ListTag();
        for (Storm storm : storms) {
            stormList.add(storm.save());
        }
        tag.put("storms", stormList);
        return tag;
    }

    public static StormManager load(CompoundTag tag, HolderLookup.Provider registries) {
        StormManager manager = new StormManager();
        ListTag stormList = tag.getList("storms", ListTag.TAG_COMPOUND);
        for (int i = 0; i < stormList.size(); i++) {
            manager.addStorm(Storm.load(stormList.getCompound(i)));
        }
        return manager;
    }


}
