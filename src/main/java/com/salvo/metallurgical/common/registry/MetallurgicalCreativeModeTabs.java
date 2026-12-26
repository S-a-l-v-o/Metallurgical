package com.salvo.metallurgical.common.registry;

import com.salvo.metallurgical.Metallurgical;
import com.tterrag.registrate.util.entry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.*;

import static com.salvo.metallurgical.Metallurgical.REGISTRATE;

public class MetallurgicalCreativeModeTabs
{
    public static final DeferredRegister<CreativeModeTab> REGISTER = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Metallurgical.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> METALLURGICAL_MAIN_TAB = REGISTER.register("metallurgical_tab", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + Metallurgical.MOD_ID + ".metallurgical_tab"))
                    .icon(() -> MetallurgicalBlocks.CRUCIBLE.get().asItem().getDefaultInstance())
                    .build());

    // public static void addCreative(BuildCreativeModeTabContentsEvent event)
    // {
    //     if (event.getTabKey().equals(METALLURGICAL_MAIN_TAB.getKey()))
    //     {
    //         for (RegistryEntry<Item, ?> item : REGISTRATE.getAll(Registries.ITEM))
    //         {
    //             //if (item.get() instanceof BucketItem) continue; // fluid buckets are already added to their tab during fluid registration
    //             if (blacklist().contains(item)) continue;
    //             event.accept(item.get());
    //         }
    //     }
    //     if (event.getTabKey().equals(METALLURGICAL_MOLTEN_FLUIDS_TAB.getKey()))
    //     {
    //         for (RegistryEntry<Item, ?> item : REGISTRATE.getAll(Registries.ITEM))
    //         {
    //             if (!(item.get() instanceof BucketItem)) continue;
    //             if (blacklist().contains(item)) continue;
    //             event.accept(item.get());
    //         }
    //     }
    // }
    //
    // public static List<RegistryEntry<Item, ? extends Item>> blacklist()
    // {
    //     List<RegistryEntry<Item, ? extends Item>> list = new ArrayList<>();
    //     // add items to exclude from displaying in creative tabs
    //     // eg. list.add(MetallurgicalItems.BLACKLISTED_ITEM.get());
    //     return list;
    // }

    public static void register(IEventBus eventBus)
    {
        REGISTRATE.addRawLang("itemGroup.metallurgical.metallurgical_tab", "Metallurgical");
        REGISTER.register(eventBus);
    }
}
