package com.salvo.metallurgical.common.registry;

import com.salvo.metallurgical.Metallurgical;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;

import java.util.Locale;

import static com.salvo.metallurgical.common.registry.MetallurgicalTags.NameSpace.COMMON;
import static com.salvo.metallurgical.common.registry.MetallurgicalTags.NameSpace.METALLURGICAL;

public class MetallurgicalTags
{
    public enum NameSpace
    {
        METALLURGICAL(Metallurgical.MOD_ID),
        COMMON("c");

        public final String id;
        NameSpace(String namespace)
        {
            this.id = namespace;
        }
    }

    public enum Fluids
    {
        MOLTEN_METAL,

        MOLTEN_IRON(COMMON),
        MOLTEN_COPPER(COMMON),
        MOLTEN_GOLD(COMMON),
        MOLTEN_NETHERITE(COMMON);

        public final TagKey<Fluid> tag;

        Fluids() { this(METALLURGICAL); }
        Fluids(NameSpace namespace) { this(namespace, null); }
        Fluids(NameSpace namespace, String path)
        {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(namespace.id, path == null ? name().toLowerCase(Locale.ROOT) : path);
            this.tag = FluidTags.create(id);
        }
    }
}
