package com.nonexistent.vortex;

import com.nonexistent.vortex.client.ClientStorms;
import com.nonexistent.vortex.storm.StormSnapshot;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

import java.util.ArrayList;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = Vortex.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = Vortex.MODID, value = Dist.CLIENT)
public class VortexClient {
    public VortexClient(ModContainer container) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Some client setup code
        Vortex.LOGGER.info("HELLO FROM CLIENT SETUP");
        Vortex.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Level level = Minecraft.getInstance().level;
        if (level == null || Minecraft.getInstance().isPaused()) {
            return;
        }
        for (StormSnapshot  snapshot : ClientStorms.getStorms()) {
            double width = snapshot.intensity() * 200;

            Player player = Minecraft.getInstance().player;
            double windStrengthFactor = Config.WIND_STRENGTH.get();

            double wind = snapshot.getWindAt(player.getX(), player.getZ()) * windStrengthFactor;
            double distance = snapshot.distanceTo(player.getX(), player.getZ());
            double directionX = (snapshot.x() - player.getX()) / distance;
            double directionZ = (snapshot.z() - player.getZ()) / distance;
            if (distance >= 1) {
                player.push(wind * directionX, 0, wind * directionZ);
            }
            for (int i = 0; i < 10; i++) {
                double offsetX = Math.random() * width - width / 2;
                double offsetZ = Math.random() * width - width / 2;
                level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, offsetX + snapshot.x(), 135, offsetZ + snapshot.z(), 0, 0, 0);
            }
        }
    }

}
