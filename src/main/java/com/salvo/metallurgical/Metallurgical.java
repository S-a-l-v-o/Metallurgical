package com.salvo.metallurgical;

import com.salvo.metallurgical.common.block.renderer.CrucibleBlockEntityRenderer;
import com.salvo.metallurgical.common.item.component.MetallurgicalDataComponents;
import com.salvo.metallurgical.common.recipe.MetallurgicalRecipes;
import com.salvo.metallurgical.common.registry.*;
import com.salvo.metallurgical.client.screen.BrickFurnaceScreen;
import com.tterrag.registrate.Registrate;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

@Mod(Metallurgical.MOD_ID)
public class Metallurgical
{
    public static final String MOD_ID = "metallurgical";
    public static final Registrate REGISTRATE = Registrate.create(MOD_ID).defaultCreativeTab(MetallurgicalCreativeModeTabs.METALLURGICAL_MAIN_TAB.getKey());
    public static final Logger LOGGER = LogUtils.getLogger();

    public Metallurgical(IEventBus modEventBus, ModContainer modContainer)
    {
        NeoForge.EVENT_BUS.register(this);

        MetallurgicalFluids.register();
        MetallurgicalFluids.register();
        MetallurgicalBlocks.register();
        MetallurgicalBlockEntities.register();

        MetallurgicalCreativeModeTabs.register(modEventBus);
        MetallurgicalMenuTypes.register(modEventBus);
        MetallurgicalRecipes.register((modEventBus));
        MetallurgicalDataComponents.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerCapabilities);
        //modEventBus.addListener(MetallurgicalCreativeModeTabs::addCreative);

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    // -----------------------------
    // mod event bus subscribers
    // -----------------------------
    private void commonSetup(FMLCommonSetupEvent event) {}

    public void registerCapabilities(RegisterCapabilitiesEvent event)
    {
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                MetallurgicalBlockEntities.CRUCIBLE_BLOCK_ENTITY.get(),
                (blockEntity, side) -> blockEntity.getFluidTank()
        );
        event.registerItem(
                Capabilities.FluidHandler.ITEM,
                (itemStack, context) -> new FluidHandlerItemStack(MetallurgicalDataComponents.CRUCIBLE_FLUID_CONTENTS, itemStack, 360),
                MetallurgicalBlocks.CRUCIBLE.asItem()
        );
    }

    // -----------------------------
    // unused stuff
    // -----------------------------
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

        @SubscribeEvent
        public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event)
        {
            event.registerBlockEntityRenderer(
                    MetallurgicalBlockEntities.CRUCIBLE_BLOCK_ENTITY.get(),
                    CrucibleBlockEntityRenderer::new
            );
        }
    }
}
