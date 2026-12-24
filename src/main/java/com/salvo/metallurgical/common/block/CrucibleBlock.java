package com.salvo.metallurgical.common.block;

import com.mojang.serialization.MapCodec;
import com.salvo.metallurgical.common.block.blockentity.CrucibleBlockEntity;
import com.salvo.metallurgical.common.registry.MetallurgicalBlockEntities;
import com.salvo.metallurgical.common.registry.MetallurgicalBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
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
        registerDefaultState(getStateDefinition().any().setValue(LIGHT, 0));
    }

    // -----------------------------
    // block state
    // -----------------------------
    public static final IntegerProperty LIGHT = IntegerProperty.create("light", 0, 15);

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(LIGHT);
    }

    // -----------------------------
    // rendering
    // -----------------------------
    public static final VoxelShape VOXEL_SHAPE = Block.box(4, 0, 4, 12, 8, 12);

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return VOXEL_SHAPE; }

    @Override
    protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    // -----------------------------
    // block entity logic
    // -----------------------------
    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) { return new CrucibleBlockEntity(MetallurgicalBlockEntities.CRUCIBLE_BLOCK_ENTITY.get(), blockPos, blockState); }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack)
    {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof CrucibleBlockEntity crucibleBE)
        {
            if (stack.is(MetallurgicalBlocks.CRUCIBLE.asItem()))
            {
                FluidHandlerItemStack itemFluidHandler = (FluidHandlerItemStack) stack.getCapability(Capabilities.FluidHandler.ITEM);
                FluidStack itemFluid = itemFluidHandler.getFluid().copy();
                if (!itemFluid.isEmpty())
                {
                    //----- setting fluid contents -----
                    crucibleBE.getFluidTank().setFluid(itemFluid);
                    crucibleBE.setChanged();

                    //----- setting light emission -----
                    int itemFluidLight = itemFluid.getFluidType().getLightLevel(itemFluid);
                    level.setBlock(pos, state.setValue(CrucibleBlock.LIGHT, itemFluidLight), 3);

                    level.sendBlockUpdated(pos, state, state, 3);
                }
            }
        }
        super.setPlacedBy(level, pos, state, placer, stack);
    }
}
