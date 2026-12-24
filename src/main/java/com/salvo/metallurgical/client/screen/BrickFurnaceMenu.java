package com.salvo.metallurgical.client.screen;

import com.salvo.metallurgical.common.block.blockentity.BrickFurnaceBlockEntity;
import com.salvo.metallurgical.common.registry.MetallurgicalBlocks;
import com.salvo.metallurgical.common.registry.MetallurgicalMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.SlotItemHandler;

public class BrickFurnaceMenu extends AbstractContainerMenu
{
    public final BrickFurnaceBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    //----- registration constructor -----
    public BrickFurnaceMenu(MenuType<?> type, int containerId, Inventory inv, FriendlyByteBuf extraData)
    {
        this(containerId, inv, inv.player.level().getBlockEntity(extraData.readBlockPos()), new SimpleContainerData(4));
    }

    //----- server-side constructor -----
    // used for block entity
    public BrickFurnaceMenu(int containerId, Inventory inv, BlockEntity blockEntity, ContainerData data)
    {
        super(MetallurgicalMenuTypes.BRICK_FURNACE_MENU.get(), containerId);
        this.blockEntity = ((BrickFurnaceBlockEntity) blockEntity);
        this.level = inv.player.level();
        this.data = data;

        addPlayerInventory(inv);
        addPlayerHotbar(inv);

        //----- slots 0-3 are brick furnace melting inputs -----
        this.addSlot(new SlotItemHandler(this.blockEntity.itemHandler, 0, 47,8));
        this.addSlot(new SlotItemHandler(this.blockEntity.itemHandler, 1, 65,8));
        this.addSlot(new SlotItemHandler(this.blockEntity.itemHandler, 2, 47,26));
        this.addSlot(new SlotItemHandler(this.blockEntity.itemHandler, 3, 65,26));

        //----- slot 4 is the fuel input -----
        this.addSlot(new SlotItemHandler(this.blockEntity.itemHandler, 4, 56,61));

        //----- slot 5 is the melting output -----
        this.addSlot(new SlotItemHandler(this.blockEntity.itemHandler, 5, 110,44));

        addDataSlots(data);
    }

    // -----------------------------
    // recipe progress helpers
    // -----------------------------
    public boolean isMelting() { return data.get(0) > 1; };

    public boolean isBurning() { return data.get(2) > 1; }

    public int getScaledArrowProgress()
    {
        int meltingProgress = this.data.get(0);
        int maxMeltingProgress = this.data.get(1);
        int arrowPixelWidth = 22;

        return maxMeltingProgress != 0 && meltingProgress != 0 ? meltingProgress * arrowPixelWidth / maxMeltingProgress : 0;
    }

    public int getScaledBurningProgress()
    {
        int fuelTime = this.data.get(2);
        int maxFuelTime = this.data.get(3);
        int firePixelHeight = 13;

        return maxFuelTime != 0 && fuelTime != 0 ? fuelTime * firePixelHeight / maxFuelTime : 0;
    }

    // -----------------------------
    // inventory
    // -----------------------------
    // CREDIT GOES TO: diesieben07 | https://github.com/diesieben07/SevenCommons
    private static final int HOTBAR_SLOT_COUNT = 9;
    private static final int PLAYER_INVENTORY_ROW_COUNT = 3;
    private static final int PLAYER_INVENTORY_COLUMN_COUNT = 9;
    private static final int PLAYER_INVENTORY_SLOT_COUNT = PLAYER_INVENTORY_COLUMN_COUNT * PLAYER_INVENTORY_ROW_COUNT;
    private static final int VANILLA_SLOT_COUNT = HOTBAR_SLOT_COUNT + PLAYER_INVENTORY_SLOT_COUNT;
    private static final int VANILLA_FIRST_SLOT_INDEX = 0;
    private static final int BE_INVENTORY_FIRST_SLOT_INDEX = VANILLA_FIRST_SLOT_INDEX + VANILLA_SLOT_COUNT;
    private static final int BE_INVENTORY_SLOT_COUNT = 6;

    @Override
    public ItemStack quickMoveStack(Player playerIn, int pIndex)
    {
        Slot sourceSlot = slots.get(pIndex);
        if (sourceSlot == null || !sourceSlot.hasItem()) { return ItemStack.EMPTY; }
        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copyOfSourceStack = sourceStack.copy();

        if (pIndex < VANILLA_FIRST_SLOT_INDEX + VANILLA_SLOT_COUNT)
        {
            if (!moveItemStackTo(sourceStack, BE_INVENTORY_FIRST_SLOT_INDEX, BE_INVENTORY_FIRST_SLOT_INDEX + BE_INVENTORY_SLOT_COUNT, false))
            {
                return ItemStack.EMPTY;  // EMPTY_ITEM
            }
        }
        else if (pIndex < BE_INVENTORY_FIRST_SLOT_INDEX + BE_INVENTORY_SLOT_COUNT)
        {
            if (!moveItemStackTo(sourceStack, VANILLA_FIRST_SLOT_INDEX, VANILLA_FIRST_SLOT_INDEX + VANILLA_SLOT_COUNT, false))
            {
                return ItemStack.EMPTY;
            }
        }
        else
        {
            System.out.println("Invalid slotIndex:" + pIndex);
            return ItemStack.EMPTY;
        }

        if (sourceStack.getCount() == 0)
        {
            sourceSlot.set(ItemStack.EMPTY);
        }
        else
        {
            sourceSlot.setChanged();
        }

        sourceSlot.onTake(playerIn, sourceStack);
        return copyOfSourceStack;
    }

    @Override
    public boolean stillValid(Player player)
    {
        return stillValid(ContainerLevelAccess.create(level, blockEntity.getBlockPos()), player, MetallurgicalBlocks.BRICK_FURNACE.get());
    }

    private void addPlayerInventory(Inventory playerInventory)
    {
        for (int i = 0; i < 3; ++i)
        {
            for (int l = 0; l < 9; ++l)
            {
                this.addSlot(new Slot(playerInventory, l + i * 9 + 9, 8 + l * 18, 84 + i * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory)
    {
        for (int i = 0; i < 9; ++i)
        {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
        }
    }
}
