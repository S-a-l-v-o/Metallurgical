package com.salvo.metallurgical.block;

import com.mojang.serialization.MapCodec;
import com.salvo.metallurgical.block.blockentity.CrucibleBlockEntity;
import com.salvo.metallurgical.registry.MetallurgicalItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;
import org.jetbrains.annotations.Nullable;

public class CrucibleBlock extends BaseEntityBlock implements EntityBlock
{
    private static final MapCodec<CrucibleBlock> CODEC = simpleCodec(CrucibleBlock::new);

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec()
    {
        return CODEC;
    }

    public CrucibleBlock(Properties properties)
    {
        super(properties);
        registerDefaultState(getStateDefinition().any().setValue(HOT, false));
    }

    // -----------------------------
    // Block State
    // -----------------------------
    public static final BooleanProperty HOT = BlockStateProperties.LIT;

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(HOT);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context)
    {
        return super.getStateForPlacement(context).setValue(HOT, false);
    }

    // -----------------------------
    // Rendering
    // -----------------------------
    public static final VoxelShape VOXEL_SHAPE = Block.box(4, 0, 4, 12, 8, 12);

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return VOXEL_SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state)
    {
        return RenderShape.MODEL;
    }

    // -----------------------------
    // Block Entity Logic
    // -----------------------------
    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState)
    {
        return new CrucibleBlockEntity(blockPos, blockState);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack)
    {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof CrucibleBlockEntity crucibleBlockEntity)
        {
            if (stack.is(MetallurgicalItems.CRUCIBLE_ITEM.get()))
            {
                FluidStack crucibleItemFluid = ((FluidHandlerItemStack) stack.getCapability(Capabilities.FluidHandler.ITEM)).getFluid().copy();
                if (!crucibleItemFluid.isEmpty());
                {
                    crucibleBlockEntity.getFluidTank().setFluid(crucibleItemFluid);
                    crucibleBlockEntity.setChanged();
                    level.sendBlockUpdated(pos, state, state, 3);
                }
            }
        }
        super.setPlacedBy(level, pos, state, placer, stack);
    }
}
