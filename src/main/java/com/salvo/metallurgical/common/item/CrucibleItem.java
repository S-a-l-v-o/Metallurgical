package com.salvo.metallurgical.common.item;

import com.salvo.metallurgical.common.item.component.MetallurgicalDataComponents;
import com.salvo.metallurgical.common.registry.MetallurgicalFluids;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

public class CrucibleItem extends BlockItem
{
    public CrucibleItem(Block block, Properties properties)
    {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag)
    {
        FluidStack fluidStack = stack.get(MetallurgicalDataComponents.CRUCIBLE_FLUID_CONTENTS.get()).copy();
        Component fluidName = fluidStack.getHoverName();
        int fluidAmount = fluidStack.getAmount();
        tooltipComponents.add(
                Component.literal("Fluid: ")
                .append(fluidName)
                .append(" ")
                .append(String.valueOf(fluidAmount))
                .append("/360mB")
        );
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}
