package com.salvo.metallurgical.common.registry;

import com.salvo.metallurgical.Metallurgical;
import com.salvo.metallurgical.common.block.BrickFurnaceBlock;
import com.salvo.metallurgical.common.block.CrucibleBlock;
import com.salvo.metallurgical.common.item.CrucibleItem;
import com.salvo.metallurgical.common.item.component.MetallurgicalDataComponents;
import com.tterrag.registrate.providers.loot.RegistrateBlockLootTables;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

import static com.salvo.metallurgical.Metallurgical.REGISTRATE;

public class MetallurgicalBlocks
{
    public static final BlockEntry<Block> FIRECLAY = REGISTRATE
            .block("fireclay", Block::new)
                .lang("Fireclay")
                .initialProperties(() -> Blocks.CLAY)
                .properties(p -> p
                        .mapColor(MapColor.COLOR_PINK)
                        .sound(SoundType.MUD))
                .tag(BlockTags.MINEABLE_WITH_SHOVEL)
                .loot(RegistrateBlockLootTables::dropSelf)
            .simpleItem()
            .register();

    public static final BlockEntry<BrickFurnaceBlock> BRICK_FURNACE = REGISTRATE
            .block("brick_furnace", BrickFurnaceBlock::new)
                .lang("Brick Furnace")
                .properties(p -> p
                        .sound(SoundType.STONE)
                        .strength(2.0F,6.0F)
                        .mapColor(MapColor.COLOR_RED)
                        .requiresCorrectToolForDrops()
                        .noOcclusion()
                        .lightLevel(state -> state.getValue(BrickFurnaceBlock.LIT) ? 13 : 0)
                        .requiresCorrectToolForDrops())
                .blockstate((ctx, prov) ->
                {
                    ResourceLocation offRL = ResourceLocation.fromNamespaceAndPath(Metallurgical.MOD_ID, "block/brick_furnace");
                    ResourceLocation onRL = ResourceLocation.fromNamespaceAndPath(Metallurgical.MOD_ID, "block/brick_furnace_on");
                    ModelFile offModel = prov.models().getExistingFile(offRL);
                    ModelFile onModel = prov.models().getExistingFile(onRL);

                    prov.horizontalBlock(ctx.get(), state -> state.getValue(BlockStateProperties.LIT) ? onModel : offModel);
                })
                .loot(RegistrateBlockLootTables::dropSelf)
                .tag(BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_STONE_TOOL)
            .item()
                .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), ResourceLocation.fromNamespaceAndPath(Metallurgical.MOD_ID, "block/brick_furnace")))
                .build()
            .register();

    public static final BlockEntry<CrucibleBlock> CRUCIBLE = REGISTRATE
            .block("crucible", CrucibleBlock::new)
                .lang("Crucible")
                .properties(p -> p
                        .sound(SoundType.DECORATED_POT)
                        .strength(1.0F, 3.0F)
                        .mapColor(MapColor.COLOR_PINK)
                        .lightLevel(state -> state.getValue(CrucibleBlock.LIGHT)))
                .blockstate((ctx, prov) ->
                        prov.simpleBlock(ctx.get(), prov.models().getExistingFile(prov.modLoc("block/crucible"))))
                .loot((table, block) -> table.add(block, LootTable.lootTable().withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0f))
                        .add(LootItem.lootTableItem(block).apply(CopyComponentsFunction
                                .copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY)
                                .include(MetallurgicalDataComponents.CRUCIBLE_FLUID_CONTENTS.get()))))))
            .item(CrucibleItem::new)
                .properties(p -> p
                        .stacksTo(1)
                        .component(MetallurgicalDataComponents.CRUCIBLE_FLUID_CONTENTS.get(), SimpleFluidContent.EMPTY))
                .model((ctx, prov) ->
                        prov.withExistingParent(ctx.getName(), prov.modLoc("block/crucible")))
                .build()
            .register();

    public static void register() {}
}
