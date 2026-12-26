package com.salvo.metallurgical.common.registry;

import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import com.salvo.metallurgical.Metallurgical;
import com.salvo.metallurgical.common.fluid.MoltenMetalFluid;
import com.salvo.metallurgical.common.fluid.MoltenMetalFluidType;
import com.tterrag.registrate.util.entry.FluidEntry;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathType;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;

import java.util.function.Consumer;

import static com.salvo.metallurgical.Metallurgical.REGISTRATE;

public class MetallurgicalFluids
{
    //----- vanilla molten metals -----
    public static final FluidEntry<MoltenMetalFluid.Flowing> MOLTEN_IRON = moltenMetalFluid("Iron", 2000, 2000, 1400, 10, 0xB51F04, MetallurgicalTags.Fluids.MOLTEN_IRON.tag);
    public static final FluidEntry<MoltenMetalFluid.Flowing> MOLTEN_GOLD = moltenMetalFluid("Gold", 2000, 2000, 1400, 10, 0xF5C146, MetallurgicalTags.Fluids.MOLTEN_GOLD.tag);
    public static final FluidEntry<MoltenMetalFluid.Flowing> MOLTEN_COPPER = moltenMetalFluid("Copper", 2000, 2000, 1400, 10, 0xFE7A13, MetallurgicalTags.Fluids.MOLTEN_COPPER.tag);
    public static final FluidEntry<MoltenMetalFluid.Flowing> MOLTEN_NETHERITE = moltenMetalFluid("Netherite", 2000, 2000, 1400, 10, 0x780E01, MetallurgicalTags.Fluids.MOLTEN_NETHERITE.tag);

    private static FluidEntry<MoltenMetalFluid.Flowing> moltenMetalFluid(String metal, int temperature, int viscosity, int density, int lightLevel, int color, TagKey<Fluid> tag)
    {
        String name = "Molten " + metal;
        String id = name.toLowerCase().replace(' ', '_');

        ResourceLocation stillTexture = ResourceLocation.fromNamespaceAndPath(Metallurgical.MOD_ID, "fluid/" + id + "_still");
        ResourceLocation flowingTexture = ResourceLocation.fromNamespaceAndPath(Metallurgical.MOD_ID, "fluid/" + id + "_flow");

        FluidEntry<MoltenMetalFluid.Flowing> fluidEntry = REGISTRATE
                .fluid(id, stillTexture, flowingTexture, MoltenMetalFluidType.create(color, () -> 1f / 32f), MoltenMetalFluid.Flowing::new)
                .lang(name)
                .properties(p -> p
                        .temperature(temperature)
                        .viscosity(viscosity)
                        .density(density)
                        .lightLevel(lightLevel)
                        .pathType(PathType.LAVA)
                        .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA)
                        .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL_LAVA)
                        .canHydrate(false).canDrown(false).canSwim(false)
                        .canConvertToSource(false)
                )
                .fluidProperties(p -> p
                        .explosionResistance(100.0f)
                )
                .tag(FluidTags.LAVA, MetallurgicalTags.Fluids.MOLTEN_METAL.tag, tag)
                .source(MoltenMetalFluid.Source::new)
                .bucket().build()
                .block().build()
                .register();

        return fluidEntry;
    }

    // an abstract class for a tintable fluid type, taken from Create's source.
    // this class is inherited by all the other fluid types in Metallurgical.
    // this is to make adding custom fog and tints to fluids easier.
    public static abstract class TintedFluidType extends FluidType
    {
        protected static final int NO_TINT = 0xffffffff;
        private final ResourceLocation stillTexture;
        private final ResourceLocation flowingTexture;

        public TintedFluidType(Properties properties, ResourceLocation stillTexture, ResourceLocation flowingTexture)
        {
            super(properties);
            this.stillTexture = stillTexture;
            this.flowingTexture = flowingTexture;
        }

        @Override
        @SuppressWarnings("removal")
        public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer)
        {
            consumer.accept(new IClientFluidTypeExtensions()
            {
                @Override
                public ResourceLocation getStillTexture()
                {
                    return stillTexture;
                }

                @Override
                public ResourceLocation getFlowingTexture()
                {
                    return flowingTexture;
                }

                @Override
                public int getTintColor(FluidStack stack)
                {
                    return TintedFluidType.this.getTintColor(stack);
                }

                @Override
                public int getTintColor(FluidState state, BlockAndTintGetter getter, BlockPos pos) { return TintedFluidType.this.getTintColor(state, getter, pos); }

                @Override
                public @NotNull Vector3f modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector3f fluidFogColor)
                {
                    Vector3f customFogColor = TintedFluidType.this.getCustomFogColor();
                    return customFogColor == null ? fluidFogColor : customFogColor;
                }

                @Override
                public void modifyFogRender(Camera camera, FogRenderer.FogMode mode, float renderDistance, float partialTick, float nearDistance, float farDistance, FogShape shape)
                {
                    float modifier = TintedFluidType.this.getFogDistanceModifier();
                    float baseWaterFog = 96.0f;
                    if (modifier != 1f)
                    {
                        RenderSystem.setShaderFogShape(FogShape.CYLINDER);
                        RenderSystem.setShaderFogStart(-8);
                        RenderSystem.setShaderFogEnd(baseWaterFog * modifier);
                    }
                }

            });
        }

        protected abstract int getTintColor(FluidStack stack);

        protected abstract int getTintColor(FluidState state, BlockAndTintGetter getter, BlockPos pos);

        protected Vector3f getCustomFogColor() { return null; }

        protected float getFogDistanceModifier() { return 1f; }
    }

    // this is here so this class actually loads
    public static void register() {}
}
