package ru.netherdon.netheragriculture.client.screen;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import ru.netherdon.netheragriculture.NetherAgriculture;
import ru.netherdon.netheragriculture.blocks.entities.containers.BlackFurnaceMenu;

@OnlyIn(Dist.CLIENT)
public class BlackFurnaceScreen extends AbstractFurnaceScreen<BlackFurnaceMenu>
{
    private static final ResourceLocation LIT_PROGRESS_SPRITE = NetherAgriculture.location("textures/gui/sprites/container/black_furnace/lit_progress.png");
    private static final ResourceLocation BURN_PROGRESS_SPRITE = NetherAgriculture.location("textures/gui/sprites/container/black_furnace/burn_progress.png");
    private static final ResourceLocation TEXTURE = NetherAgriculture.location("textures/gui/container/black_furnace.png");

    public BlackFurnaceScreen(BlackFurnaceMenu menu, Inventory playerInventory, Component title)
    {
        super(menu, new NetherCookingRecipeBookComponent(), playerInventory, title, TEXTURE);
    }
    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY)
    {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        if (menu.isLit())
        {
            int remaining = menu.getLitProgress();
            graphics.blit(LIT_PROGRESS_SPRITE, leftPos + 56, topPos + 48 - remaining, 0, 12 - remaining, 14, remaining + 1, 14, 14);
        }
        graphics.blit(BURN_PROGRESS_SPRITE, leftPos + 79, topPos + 34, 0, 0, menu.getBurnProgress() + 1, 16, 24, 16);
    }
}
