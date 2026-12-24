package com.salvo.metallurgical.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.salvo.metallurgical.common.block.blockentity.CrucibleBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

public class CrucibleBlockEntityRenderer implements BlockEntityRenderer<CrucibleBlockEntity>
{
    public CrucibleBlockEntityRenderer(BlockEntityRendererProvider.Context context) {}

    // -----------------------------
    // fluid contents rendering
    // -----------------------------
    @Override
    public void render(CrucibleBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay)
    {
        //----- fluid and fill amount -----
        FluidStack fluidStack = blockEntity.getFluidTank().getFluid();
        if (fluidStack.isEmpty()) return;
        float fluidLevel = Math.min(1.0f, (float) fluidStack.getAmount() / blockEntity.getFluidTank().getCapacity());
        if (fluidLevel <= 0.0f) return;

        //----- texture, tint, and light emission -----
        IClientFluidTypeExtensions extensions = IClientFluidTypeExtensions.of(fluidStack.getFluid());
        ResourceLocation stillTexture = extensions.getStillTexture(fluidStack);
        if (stillTexture == null) return;
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(stillTexture);
        int fluidTint = extensions.getTintColor(fluidStack);
        int fluidLight = fluidStack.getFluidType().getLightLevel(fluidStack);
        int blockLight = Math.max(LightTexture.block(packedLight), fluidLight);
        int light = LightTexture.pack(blockLight, LightTexture.sky(packedLight));

        //----- vertices and quad -----
        VertexConsumer consumer = bufferSource.getBuffer(ItemBlockRenderTypes.getRenderLayer(fluidStack.getFluid().defaultFluidState()));
        PoseStack.Pose pose = poseStack.last();

        float minXZ = 5f / 16f;
        float maxXZ = 11f / 16f;
        float fillY = Math.max(1.1f / 16f, 1.1f / 16f + (6f / 16f * fluidLevel));

        quadTop(consumer, pose, sprite, fluidTint, light, minXZ, maxXZ, fillY);
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z, float u, float v, int tint, int light, float nx, float ny, float nz)
    {
        consumer.addVertex(pose, x, y, z)
                .setColor(tint)
                .setUv(u, v)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
    }

    private static void quadTop(VertexConsumer consumer, PoseStack.Pose pose, TextureAtlasSprite sprite, int tint, int light, float min_xz, float max_xz, float y)
    {
        float u0 = sprite.getU(min_xz);
        float u1 = sprite.getU(max_xz);
        float v0 = sprite.getV(min_xz);
        float v1 = sprite.getV(max_xz);

        vertex(consumer, pose, min_xz, y, min_xz, u0, v0, tint, light, 0, 1, 0);
        vertex(consumer, pose, min_xz, y, max_xz, u0, v1, tint, light, 0, 1, 0);
        vertex(consumer, pose, max_xz, y, max_xz, u1, v1, tint, light, 0, 1, 0);
        vertex(consumer, pose, max_xz, y, min_xz, u1, v0, tint, light, 0, 1, 0);
    }
}
