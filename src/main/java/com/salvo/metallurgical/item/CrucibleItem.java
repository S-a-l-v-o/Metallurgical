package com.salvo.metallurgical.item;

import com.salvo.metallurgical.item.component.MDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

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
        Component fluidName = stack.get(MDataComponents.CRUCIBLE_FLUID_CONTENTS.get()).copy().getHoverName();
        int fluidAmount = stack.get(MDataComponents.CRUCIBLE_FLUID_CONTENTS.get()).copy().getAmount();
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
