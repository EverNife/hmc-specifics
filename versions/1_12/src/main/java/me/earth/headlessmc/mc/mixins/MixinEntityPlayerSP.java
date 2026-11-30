package me.earth.headlessmc.mc.mixins;

import me.earth.headlessmc.mc.player.ClientChatHooks;
import me.earth.headlessmc.mc.player.Player;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiGameOver;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(EntityPlayerSP.class)
public abstract class MixinEntityPlayerSP implements Player {
    @Shadow
    public abstract void sendChatMessage(String component);

    @Override
    public void sendMessage(String message) {
        // The same two hooks the chat GUI runs, in the same order, since this path never opens it:
        // without them a client-side command typed on the console reaches the server instead.
        String line = ClientChatHooks.onSend(message);
        if (line == null) {
            return;
        }

        if (ClientChatHooks.consumedAsCommand(this, line)) {
            return;
        }

        this.sendChatMessage(line);
    }

    @Override
    public void openMenu() {
        Minecraft.getMinecraft().displayGuiScreen(new GuiIngameMenu());
    }

    @Override
    public void openInventory() {
        if (Minecraft.getMinecraft().playerController.isRidingHorse()) {
            EntityPlayerSP.class.cast(this).sendHorseInventory();
        } else {
            Minecraft.getMinecraft().displayGuiScreen(new GuiInventory(EntityPlayerSP.class.cast(this)));
        }
    }

    @Override
    public void closeScreen() {
        GuiScreen screen = Minecraft.getMinecraft().currentScreen;
        if (screen instanceof GuiContainer) {
            // What Escape does on a container: tell the server the window closed, or it keeps it open.
            Minecraft.getMinecraft().player.closeScreen();
        } else if (screen != null) {
            Minecraft.getMinecraft().displayGuiScreen(null);
        }
    }

    @Override
    public boolean isDead() {
        return EntityPlayerSP.class.cast(this).getHealth() <= 0.0F;
    }

    @Override
    public void requestRespawn() {
        EntityPlayerSP.class.cast(this).respawnPlayer();
        if (Minecraft.getMinecraft().currentScreen instanceof GuiGameOver) {
            Minecraft.getMinecraft().displayGuiScreen(null);
        }
    }

}
