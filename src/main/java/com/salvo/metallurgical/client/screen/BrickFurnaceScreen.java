package com.salvo.metallurgical.client.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import com.salvo.metallurgical.Metallurgical;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class BrickFurnaceScreen extends AbstractContainerScreen<BrickFurnaceMenu>
{
    public static final ResourceLocation GUI_TEXTURE = ResourceLocation.fromNamespaceAndPath(Metallurgical.MOD_ID, "textures/gui/brick_furnace/brick_furnace_menu.png");

    public BrickFurnaceScreen(BrickFurnaceMenu menu, Inventory playerInventory, Component title)
    {
        super(menu, playerInventory, title);
    }

    // -----------------------------
    // rendering
    // -----------------------------
    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY)
    {
        // ----------------------------------------------------
        // left empty to prevent "inventory" text from rendering
        // ----------------------------------------------------
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mousePosX, int mousePosY)
    {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, GUI_TEXTURE);

        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;

        guiGraphics.blit(GUI_TEXTURE, x, y, 0, 0, imageWidth, imageHeight);
        renderArrowProgress(guiGraphics,x + 77,y + 45);
        renderFuelBurning(guiGraphics, x + 56, y + 44);
    }

    private void renderArrowProgress(GuiGraphics guiGraphics, int x, int y)
    {
        if (menu.isMelting())
        {
            guiGraphics.blit(GUI_TEXTURE, x, y, 176, 13, menu.getScaledArrowProgress(),16, 256, 256);
        }
    }

    private void renderFuelBurning(GuiGraphics guiGraphics, int x, int y)
    {
        if (menu.isBurning())
        {
            int offset = 13 - menu.getScaledBurningProgress();
            guiGraphics.blit(GUI_TEXTURE, x, y + offset, 176, offset, 13,menu.getScaledBurningProgress(), 256, 256);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mousePosX, int mousePosY, float partialTick)
    {
        super.render(guiGraphics, mousePosX, mousePosY, partialTick);
        this.renderTooltip(guiGraphics, mousePosX, mousePosY);
    }
}
