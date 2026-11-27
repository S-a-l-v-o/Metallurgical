package com.salvo.metallurgical.block.blockentity;

import com.salvo.metallurgical.block.CrucibleBlock;
import com.salvo.metallurgical.registry.MetallurgicalBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public class CrucibleBlockEntity extends BlockEntity
{
    private static final int CAPACITY = 360;
    private final FluidTank fluidTank = new FluidTank(CAPACITY)
    {
        @Override
        protected void onContentsChanged()
        {
            super.onContentsChanged();
            if (level != null && !level.isClientSide())
            {
                level.setBlock(getBlockPos(),getBlockState().setValue(CrucibleBlock.HOT, !getFluidTank().isEmpty()), 3);
                level.sendBlockUpdated(getBlockPos(), getBlockState(),getBlockState(),3);
            }
        }
    };

    public CrucibleBlockEntity(BlockPos pos, BlockState blockState)
    {
        super(MetallurgicalBlockEntities.CRUCIBLE_BLOCK_ENTITY.get(), pos, blockState);
    }

    public FluidTank getFluidTank()
    {
        return fluidTank;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries)
    {
        super.saveAdditional(tag, registries);
        tag.put("Fluid", fluidTank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries)
    {
        super.loadAdditional(tag, registries);
        if (tag.contains("Fluid"))
        {
            fluidTank.readFromNBT(registries, tag.getCompound("Fluid"));
        }
    }
}
