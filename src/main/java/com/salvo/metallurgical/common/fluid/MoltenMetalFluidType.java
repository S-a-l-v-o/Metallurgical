package com.salvo.metallurgical.common.fluid;

import com.salvo.metallurgical.common.registry.MetallurgicalFluids;
import com.tterrag.registrate.builders.FluidBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import org.joml.Vector3f;

import java.util.function.Supplier;

public class MoltenMetalFluidType extends MetallurgicalFluids.TintedFluidType
{
    private Vector3f fogColor;
    private Supplier<Float> fogDistance;
    public static final int ENTITY_IGNITE_TIME = 15;

    public static FluidBuilder.FluidTypeFactory create(int hexColor, Supplier<Float> fogDistance)
    {
        return (p, s, f) ->
        {
            MoltenMetalFluidType fluidType = new MoltenMetalFluidType(p, s, f);
            // Hex to RGB
            float r = ((hexColor >> 16) & 0xFF) / 255f;
            float g = ((hexColor >> 8) & 0xFF) / 255f;
            float b = (hexColor & 0xFF) / 255f;
            fluidType.fogColor = new Vector3f(r, g, b);
            fluidType.fogDistance = fogDistance;
            return fluidType;
        };
    }

    //SWITCHED TO PRIVATE
    private MoltenMetalFluidType(Properties properties, ResourceLocation stillTexture, ResourceLocation flowingTexture)
    {
        super(properties, stillTexture, flowingTexture);
    }

    @Override
    protected int getTintColor(FluidStack stack) { return NO_TINT; }

    @Override
    protected int getTintColor(FluidState state, BlockAndTintGetter getter, BlockPos pos) { return 0x00FFFFFF; }

    @Override
    protected Vector3f getCustomFogColor() { return fogColor; }

    @Override
    protected float getFogDistanceModifier() { return fogDistance.get(); }

    // -----------------------------
    // fluid type behavior
    // -----------------------------
    //TODO: maybe create a new damage source for molten metals so it can show up in the death message?
    // borrowing the damage source for lava works the same so its not really a priority.
    @Override
    public boolean move(FluidState state, LivingEntity entity, Vec3 movementVector, double gravity)
    {
        entity.setDeltaMovement(entity.getDeltaMovement().multiply(0.3f, 0.6f, 0.3f));
        if (!entity.fireImmune())
        {
            entity.igniteForSeconds(ENTITY_IGNITE_TIME);
            if (entity.hurt(entity.damageSources().lava(), 4.0f)) { entity.playSound(SoundEvents.GENERIC_BURN, 0.4f, 2.0f + entity.getRandom().nextFloat() * 0.4f); }
        }
        return false;
    }

    @Override
    public void setItemMovement(ItemEntity entity)
    {
        if (entity.fireImmune())
        {
            Vec3 vec3 = entity.getDeltaMovement();
            entity.setDeltaMovement(vec3.x * (double) 0.95f, vec3.y + (double) (vec3.y < (double) 0.06f ? 5.0E-4f : 0.0f), vec3.z * (double) 0.95f);
        }
        else
        {
            entity.setRemainingFireTicks(ENTITY_IGNITE_TIME);
            if (entity.hurt(entity.damageSources().lava(), 4.0f)) { entity.playSound(SoundEvents.GENERIC_BURN, 0.4f, 2.0f + entity.getRandom().nextFloat() * 0.4f); }
        }
    }

    @Override
    public boolean supportsBoating(Boat boat) { return false; }

    @Override
    public boolean canExtinguish(Entity entity) { return false; }
}
