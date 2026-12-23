package com.salvo.metallurgical.common.block.blockentity;

import com.salvo.metallurgical.common.block.CrucibleBlock;
import com.salvo.metallurgical.common.registry.MetallurgicalBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

public class CrucibleBlockEntity extends BlockEntity
{
    public CrucibleBlockEntity(BlockPos pos, BlockState blockState)
    {
        this(MetallurgicalBlockEntities.CRUCIBLE_BLOCK_ENTITY.get(), pos, blockState);
    }

    public CrucibleBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState)
    {
        super(type, pos, blockState);
    }

    // -----------------------------
    // fluid handling
    // -----------------------------
    private static final int CAPACITY = 360;
    private final FluidTank fluidTank = new FluidTank(CAPACITY)
    {
        @Override
        protected void onContentsChanged()
        {
            setChanged();
            if (level != null && !level.isClientSide())
            {
                updateLightLevel();
                level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), CrucibleBlock.UPDATE_ALL);
            }
        }
    };

    public FluidTank getFluidTank()
    {
        return fluidTank;
    }

    private void updateLightLevel()
    {
        FluidStack fluidStack = fluidTank.getFluid();
        int fluidLight = fluidStack.isEmpty() ? 0 : fluidStack.getFluidType().getLightLevel(fluidStack);

        if (getBlockState().getValue(CrucibleBlock.LIGHT) != fluidLight)
        {
            level.setBlock(worldPosition, getBlockState().setValue(CrucibleBlock.LIGHT, fluidLight), 3);
        }
    }

    // -----------------------------
    // data storage and syncing
    // -----------------------------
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

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries)
    {
        return saveWithoutMetadata(registries);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket()
    {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
