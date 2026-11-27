package com.salvo.metallurgical;

import com.salvo.metallurgical.item.component.MDataComponents;
import com.salvo.metallurgical.recipe.MetallurgicalRecipes;
import com.salvo.metallurgical.registry.*;
import com.salvo.metallurgical.screen.BrickFurnaceScreen;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(Metallurgical.MOD_ID)
public class Metallurgical
{
    public static final String MOD_ID = "metallurgical";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Metallurgical(IEventBus modEventBus, ModContainer modContainer)
    {
        modEventBus.addListener(this::commonSetup);
        NeoForge.EVENT_BUS.register(this);

        MetallurgicalCreativeModeTabs.register(modEventBus);
        MetallurgicalItems.register(modEventBus);
        MetallurgicalBlocks.register(modEventBus);
        MetallurgicalBlockEntities.register(modEventBus);
        MetallurgicalMenuTypes.register(modEventBus);
        MetallurgicalRecipes.register((modEventBus));
        MDataComponents.register(modEventBus);

        modEventBus.addListener(this::addCreative);
        modEventBus.addListener(this::registerCapabilities);

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event)
    {
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event)
    {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS)
        {
            event.accept(MetallurgicalBlocks.BRICK_FURNACE);
        }
    }

    public void registerCapabilities(RegisterCapabilitiesEvent event)
    {
        // -----------------------------
        // Crucible BlockEntity/Item
        // -----------------------------
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                MetallurgicalBlockEntities.CRUCIBLE_BLOCK_ENTITY.get(),
                (blockEntity, side) -> blockEntity.getFluidTank()
        );
        event.registerItem(
                Capabilities.FluidHandler.ITEM,
                (itemStack, context) -> new FluidHandlerItemStack(MDataComponents.CRUCIBLE_FLUID_CONTENTS, itemStack, 360),
                MetallurgicalItems.CRUCIBLE_ITEM.get()
        );
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event)
    {
        LOGGER.info("HELLO from server starting");
    }


    @EventBusSubscriber(modid = Metallurgical.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    static class ClientModEvents
    {
        @SubscribeEvent
        public static void registerScreens(RegisterMenuScreensEvent event)
        {
            event.register(MetallurgicalMenuTypes.BRICK_FURNACE_MENU.get(), BrickFurnaceScreen::new);
        }
    }
}
