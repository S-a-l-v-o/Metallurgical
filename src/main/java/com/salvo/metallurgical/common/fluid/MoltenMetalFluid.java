package com.salvo.metallurgical.common.fluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;

public abstract class MoltenMetalFluid extends BaseFlowingFluid
{
    public MoltenMetalFluid(Properties properties)
    {
        super(properties);
    }

    // -----------------------------
    // tick logic
    // -----------------------------
    @Override
    public void animateTick(Level level, BlockPos pos, FluidState state, RandomSource random)
    {
        super.animateTick(level, pos, state, random);

        //----- ambient sound & particles -----
        // checking if the block above fluid is empty before adding particles
        BlockPos blockpos = pos.above();
        if (level.getBlockState(blockpos).isAir() && !level.getBlockState(blockpos).isSolidRender(level, blockpos))
        {
            if (random.nextInt(100) == 0)
            {
                double d0 = (double) pos.getX() + random.nextDouble();
                double d1 = (double) pos.getY() + 1.0d;
                double d2 = (double) pos.getZ() + random.nextDouble();
                level.addParticle(ParticleTypes.SMOKE, d0, d1, d2, 0.0f, 0.0f, 0.0f);
                level.playLocalSound(d0, d1, d2, SoundEvents.LAVA_POP, SoundSource.BLOCKS, 0.2f + random.nextFloat() * 0.2f, 0.9f + random.nextFloat() * 0.15f, false);
            }
        }
        if (random.nextInt(200) == 0)
        {
            level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), SoundEvents.LAVA_AMBIENT, SoundSource.BLOCKS, 0.2F + random.nextFloat() * 0.2F, 0.9F + random.nextFloat() * 0.15F, false);
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void randomTick(Level level, BlockPos pos, FluidState state, RandomSource random)
    {
        //----- fire spreading logic -----
        if (level.getGameRules().getBoolean(GameRules.RULE_DOFIRETICK))
        {
            int i = random.nextInt(3);
            if (i > 0)
            {
                BlockPos blockPos = pos;
                for (int j = 0; j < i; ++j)
                {
                    blockPos = blockPos.offset(random.nextInt(3) - 1, 1, random.nextInt(3) - 1);
                    if (!level.isLoaded(blockPos)) { return; }

                    BlockState blockstate = level.getBlockState(blockPos);
                    if (blockstate.isAir())
                    {
                        if (this.hasFlammableNeighbours(level, blockPos))
                        {
                            level.setBlockAndUpdate(blockPos, EventHooks.fireFluidPlaceBlockEvent(level, blockPos, pos, Blocks.FIRE.defaultBlockState()));
                            return;
                        }
                    }
                    else if (blockstate.blocksMotion()) { return; }
                }
            }
            else
            {
                for (int k = 0; k < 3; ++k)
                {
                    BlockPos blockPos1 = pos.offset(random.nextInt(3) - 1, 0, random.nextInt(3) - 1);
                    if (!level.isLoaded(blockPos1)) { return; }

                    if (level.isEmptyBlock(blockPos1.above()) && this.isFlammable(level, blockPos1, Direction.UP))
                    {
                        level.setBlockAndUpdate(blockPos1.above(), EventHooks.fireFluidPlaceBlockEvent(level, blockPos1.above(), pos, Blocks.FIRE.defaultBlockState()));
                    }
                }
            }
        }
    }

    private boolean hasFlammableNeighbours(LevelReader level, BlockPos pos)
    {
        for (Direction direction : Direction.values())
        {
            if (this.isFlammable(level, pos.relative(direction), direction.getOpposite())) { return true; }
        }
        return false;
    }

    @SuppressWarnings("deprecation")
    private boolean isFlammable(LevelReader level, BlockPos pos, Direction face)
    {
        return (pos.getY() < level.getMinBuildHeight() || pos.getY() >= level.getMaxBuildHeight() || level.hasChunkAt(pos))
                && level.getBlockState(pos).isFlammable(level, pos, face)
                && level.getBlockState(pos).ignitedByLava();
    }

    @Override
    protected boolean isRandomlyTicking() { return true; }

    // -----------------------------
    // fluid behavior
    // -----------------------------
    //TODO: fluid spread is hardcoded for all molten metals, but it would make sense for it to be dependent on the density
    // and viscosity of each metal. might be too much of a pain in the ass to do though.
    @Override
    protected int getSlopeFindDistance(LevelReader level) { return level.dimensionType().ultraWarm() ? 4 : 2; }

    @Override
    public int getTickDelay(LevelReader level) { return level.dimensionType().ultraWarm() ? 8 : 25; }

    @Override
    protected int getDropOff(LevelReader level) { return level.dimensionType().ultraWarm() ? 1 : 2; }

    @Override
    protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) { this.fizz(level, pos); }

    private void fizz(LevelAccessor level, BlockPos pos) { level.levelEvent(1501, pos, 0); }

    // -----------------------------
    // flowing & source subclasses
    // -----------------------------
    public static class Flowing extends MoltenMetalFluid
    {
        public Flowing(Properties properties) { super(properties); }

        @Override
        protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder)
        {
            super.createFluidStateDefinition(builder);
            builder.add(LEVEL);
        }

        @Override
        public boolean isSource(FluidState fluidState) { return false; }

        @Override
        public int getAmount(FluidState fluidState) { return fluidState.getValue(LEVEL); }
    }

    public static class Source extends MoltenMetalFluid
    {
        public Source(Properties properties) { super(properties); }

        @Override
        public boolean isSource(FluidState fluidState) { return true; }

        @Override
        public int getAmount(FluidState fluidState) { return 8; }
    }
}
