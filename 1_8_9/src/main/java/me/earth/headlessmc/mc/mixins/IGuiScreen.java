package me.earth.headlessmc.mc.mixins;

import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GuiScreen.class)
public interface IGuiScreen {
    @Invoker("keyTyped")
    void invokeKeyTyped(char typedChar, int keyCode);

}
