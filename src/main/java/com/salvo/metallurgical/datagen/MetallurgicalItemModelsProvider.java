package com.salvo.metallurgical.datagen;

import com.salvo.metallurgical.Metallurgical;
import com.salvo.metallurgical.registry.MetallurgicalItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class MetallurgicalItemModelsProvider extends ItemModelProvider
{
    public MetallurgicalItemModelsProvider(PackOutput output, ExistingFileHelper existingFileHelper)
    {
        super(output, Metallurgical.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels()
    {
        
    }
}
