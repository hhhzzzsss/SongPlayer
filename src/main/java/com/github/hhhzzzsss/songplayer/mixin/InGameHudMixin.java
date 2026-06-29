package com.github.hhhzzzsss.songplayer.mixin;

import com.github.hhhzzzsss.songplayer.playing.ProgressDisplay;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class InGameHudMixin {
    @Shadow
    private int toolHighlightTimer;

    @Inject(at = @At("TAIL"), method = "extractSelectedItemName(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V")
    private void onRenderHeldItemTooltip(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        ProgressDisplay.getInstance().onRenderHUD(graphics, toolHighlightTimer);
    }
}
