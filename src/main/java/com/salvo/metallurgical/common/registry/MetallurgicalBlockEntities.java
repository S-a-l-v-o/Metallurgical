package com.salvo.metallurgical.common.registry;

import com.salvo.metallurgical.common.block.blockentity.BrickFurnaceBlockEntity;
import com.salvo.metallurgical.common.block.blockentity.CrucibleBlockEntity;
import com.tterrag.registrate.builders.BlockEntityBuilder;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.world.level.block.entity.BlockEntity;

import static com.salvo.metallurgical.Metallurgical.REGISTRATE;

public class MetallurgicalBlockEntities
{
    public static BlockEntityEntry<BrickFurnaceBlockEntity> BRICK_FURNACE_BLOCK_ENTITY = simpleBE("brick_furnace", MetallurgicalBlocks.BRICK_FURNACE, BrickFurnaceBlockEntity::new);
    public static BlockEntityEntry<CrucibleBlockEntity> CRUCIBLE_BLOCK_ENTITY = simpleBE("crucible", MetallurgicalBlocks.CRUCIBLE, CrucibleBlockEntity::new);

    public static <T extends BlockEntity> BlockEntityEntry<T> simpleBE(String name, BlockEntry<?> entry, BlockEntityBuilder.BlockEntityFactory<T> factory)
    {
        return REGISTRATE.blockEntity(name, factory).validBlock(entry).register();
    }

    public static void register() {}
}
