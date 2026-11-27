package com.salvo.metallurgical.recipe;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

public record FurnaceMeltingInput(NonNullList<ItemStack> inputItems) implements RecipeInput
{
    @Override
    public ItemStack getItem(int inputSlot)
    {
        ItemStack inputItem;
        switch (inputSlot)
        {
            //there are only four inputs for a brick furnace melting recipe
            case 0 -> inputItem = this.inputItems.get(0);
            case 1 -> inputItem = this.inputItems.get(1);
            case 2 -> inputItem = this.inputItems.get(2);
            case 3 -> inputItem = this.inputItems.get(3);
            default -> throw new IllegalArgumentException("Crucible Furnace recipe does not contain input slot " + inputSlot);
        }
        return inputItem;
    }

    @Override
    public int size()
    {
        return inputItems.size();
    }

    @Override
    public boolean isEmpty()
    {
        return RecipeInput.super.isEmpty();
    }
}
