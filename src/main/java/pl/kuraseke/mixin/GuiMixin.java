package pl.kuraseke.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.kuraseke.Mod;

@Mixin(Gui.class)
public class GuiMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void kura$crosshair(GuiGraphics g, DeltaTracker delta, CallbackInfo ci) {
        if (!Mod.CROSSHAIR.on) return;
        int x = g.guiWidth() / 2, y = g.guiHeight() / 2, s = (int) Mod.CROSSHAIR.value, c = Mod.accent();
        g.fill(x - s - 2, y, x - 2, y + 1, c);
        g.fill(x + 3, y, x + s + 3, y + 1, c);
        g.fill(x, y - s - 2, x + 1, y - 2, c);
        g.fill(x, y + 3, x + 1, y + s + 3, c);
        ci.cancel();
    }
}
