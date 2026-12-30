package com.nonexistent.vortex;

import com.nonexistent.vortex.client.ClientStorms;
import com.nonexistent.vortex.network.StormSyncPayload;
import com.nonexistent.vortex.storm.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(Vortex.MODID)
public class Vortex {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "vortex";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();
    // Create StormManager
    private StormManager manager;
    // Create a Deferred Register to hold Blocks which will all be registered under the "vortex" namespace
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    // Create a Deferred Register to hold Items which will all be registered under the "vortex" namespace
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    // Create a Deferred Register to hold CreativeModeTabs which will all be registered under the "vortex" namespace
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    // Creates a new Block with the id "vortex:example_block", combining the namespace and path
    public static final DeferredBlock<Block> EXAMPLE_BLOCK = BLOCKS.registerSimpleBlock("example_block", BlockBehaviour.Properties.of().mapColor(MapColor.STONE));
    // Creates a new BlockItem with the id "vortex:example_block", combining the namespace and path
    public static final DeferredItem<BlockItem> EXAMPLE_BLOCK_ITEM = ITEMS.registerSimpleBlockItem("example_block", EXAMPLE_BLOCK);

    // Creates a new food item with the id "vortex:example_id", nutrition 1 and saturation 2
    public static final DeferredItem<Item> EXAMPLE_ITEM = ITEMS.registerSimpleItem("example_item", new Item.Properties().food(new FoodProperties.Builder()
            .alwaysEdible().nutrition(1).saturationModifier(2f).build()));

    // Creates a creative tab with the id "vortex:example_tab" for the example item, that is placed after the combat tab
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> EXAMPLE_TAB = CREATIVE_MODE_TABS.register("example_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.vortex")) //The language key for the title of your CreativeModeTab
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> EXAMPLE_ITEM.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(EXAMPLE_ITEM.get());// Add the example item to the tab. For your own tabs, this method is preferred over the event
            }).build());

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public Vortex(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        modEventBus.addListener(this::registerPayloads);

        // Register the Deferred Register to the mod event bus so blocks get registered
        BLOCKS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so items get registered
        ITEMS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so tabs get registered
        CREATIVE_MODE_TABS.register(modEventBus);

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (Vortex) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        NeoForge.EVENT_BUS.register(this);

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // Some common setup code
        LOGGER.info("HELLO FROM COMMON SETUP");

        if (Config.LOG_DIRT_BLOCK.getAsBoolean()) {
            LOGGER.info("DIRT BLOCK >> {}", BuiltInRegistries.BLOCK.getKey(Blocks.DIRT));
        }

        LOGGER.info("{}{}", Config.MAGIC_NUMBER_INTRODUCTION.get(), Config.MAGIC_NUMBER.getAsInt());

        Config.ITEM_STRINGS.get().forEach((item) -> LOGGER.info("ITEM >> {}", item));
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(
                StormSyncPayload.TYPE,
                StormSyncPayload.STREAM_CODEC,
                (payload, context) -> ClientStorms.update(payload.snapshots())
        );
    }

    // Add the example block item to the building blocks tab
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(EXAMPLE_BLOCK_ITEM);
        }
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        // Do something when the server starts
        LOGGER.info("HELLO from server starting");
        manager = event.getServer().overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(StormManager::new, StormManager::load),
                "vortex_storms"
        );
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        manager.tick();
        pushEntities(event.getServer().overworld());
        rollForStorm(event.getServer().overworld());
        PacketDistributor.sendToAllPlayers(new StormSyncPayload(manager.getSnapshots()));
    }
    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("vortex").then(
                        Commands.literal("spawn").then(
                            Commands.literal("supercell").executes(context -> {
                                spawnStorm(context.getSource(), StormType.SUPERCELL);
                                return 1;
                            })
                        ).then(
                                Commands.literal("thunderstorm").executes(context -> {
                                    spawnStorm(context.getSource(), StormType.THUNDERSTORM);
                                    return 1;
                                })
                        )
                ).then(
                        Commands.literal("clear").executes(context -> {
                            manager.clearStorms();
                            context.getSource().sendSuccess(() -> Component.literal("Successfully cleared storms :D"), true);
                            return 1;
                        })
                ).then(
                        Commands.literal("status").executes(context -> {
                            int stormCount = manager.getStormCount();
                            context.getSource().sendSuccess(() -> Component.literal("Storm count: " + stormCount + " storms"), false);
                            return 1;
                        })
                )
        );
    }

    private int spawnStorm(CommandSourceStack source, StormType type) {
        Vec3 playerPos = source.getPosition();
        Storm storm = new Storm(playerPos.x, playerPos.z, 0.05, 0.05, Config.STORM_INTENSITY.get(), Config.STORM_LIFESPAN.get(), type);
        manager.addStorm(storm);
        source.sendSuccess(() -> Component.literal("Successfully spawned " + type.name() + " :D"), true);
        return 1;
    }

    private void pushEntities(Level level) {
        for (StormSnapshot snapshot : manager.getSnapshots()){
            AABB box = new AABB((snapshot.x() - 50), -64, (snapshot.z() - 50), (snapshot.x() + 50), 320, (snapshot.z() + 50));

            for (Entity entity : level.getEntitiesOfClass(Entity.class, box)) {
                if (entity instanceof Player) {
                    continue;
                }

                if (!Shelter.isSheltered(level, entity) && (!snapshot.isTooHigh(level, entity))) {
                    Vec3 push = snapshot.getPushAt(entity.getX(), entity.getZ());
                    entity.push(push.x, push.y, push.z);
                }
            }
        }

    }

    private void rollForStorm(Level level) {
        if (manager.getStormCount() >= 3) {
            return;
        }

        if (Math.random() < 1.0 / (Config.STORM_MINUTES.get() * 1200)) {
            Vortex.LOGGER.info("A storm is forming :O");

            List<? extends Player> players = level.players();
            if (players.isEmpty()) {
                return;
            }
            Player player = players.get((int) (Math.random() * players.size()));

            double stormX = player.getX() + Math.random() * 300 - 150;
            double stormZ = player.getZ() + Math.random() * 300 - 150;

            StormType type = StormType.THUNDERSTORM;
            if (Math.random() < 0.25) {
                type = StormType.SUPERCELL;
            }

            Storm storm = new Storm(stormX, stormZ, 0.05, 0.05, Config.STORM_INTENSITY.get(), Config.STORM_LIFESPAN.get(), type);
            manager.addStorm(storm);
            Vortex.LOGGER.info(storm.toString());
        }
    }
}
