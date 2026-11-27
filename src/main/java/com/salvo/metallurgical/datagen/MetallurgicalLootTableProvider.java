package com.salvo.metallurgical.datagen;

import com.salvo.metallurgical.item.component.MDataComponents;
import com.salvo.metallurgical.registry.MetallurgicalBlocks;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

import java.util.Set;

public class MetallurgicalLootTableProvider extends BlockLootSubProvider
{
    protected MetallurgicalLootTableProvider(HolderLookup.Provider registries)
    {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate()
    {
        dropSelf(MetallurgicalBlocks.BRICK_FURNACE.get());
        dropSelf(MetallurgicalBlocks.FIRECLAY.get());
        add(MetallurgicalBlocks.CRUCIBLE_BLOCK.get(), createCrucibleDrop(MetallurgicalBlocks.CRUCIBLE_BLOCK.get()));
    }

    protected LootTable.Builder createCrucibleDrop(Block block)
    {
        return LootTable.lootTable().withPool(
                (LootPool.Builder)this
                        .applyExplosionCondition(
                                block,
                                LootPool
                                        .lootPool()
                                        .setRolls(ConstantValue.exactly(1.0F))
                                        .add(LootItem.lootTableItem(block).apply(
                                                CopyComponentsFunction
                                                        .copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
                                                        .include(MDataComponents.CRUCIBLE_FLUID_CONTENTS.get())
                                                )
                                        )
                        )
        );
    }

    @Override
    protected Iterable<Block> getKnownBlocks()
    {
        return MetallurgicalBlocks.BLOCKS.getEntries().stream().map(Holder::value)::iterator;
    }
}
