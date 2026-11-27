package com.salvo.metallurgical.registry;

import com.salvo.metallurgical.Metallurgical;
import com.salvo.metallurgical.item.CrucibleItem;
import com.salvo.metallurgical.item.component.MDataComponents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class MetallurgicalItems
{
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Metallurgical.MOD_ID);

    public static final DeferredItem<BlockItem> CRUCIBLE_ITEM =
            ITEMS.register(
                    "crucible",
                    () -> new CrucibleItem(
                            MetallurgicalBlocks.CRUCIBLE_BLOCK.get(),
                            new Item.Properties()
                                    .stacksTo(1)
                                    .component(
                                            MDataComponents.CRUCIBLE_FLUID_CONTENTS.get(),
                                            SimpleFluidContent.EMPTY
                                    )
                    )
            );

    public static void register(IEventBus eventBus)
    {
        ITEMS.register(eventBus);
    }
}
