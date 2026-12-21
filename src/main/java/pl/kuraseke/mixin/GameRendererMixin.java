package pl.kuraseke.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.kuraseke.Kuraseke;
import pl.kuraseke.Mod;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void kura$zoom(Camera camera, float pt, boolean useSetting, CallbackInfoReturnable<Float> cir) {
        if (Mod.ZOOM.on && Kuraseke.zoom.isDown()) cir.setReturnValue(cir.getReturnValueF() / Mod.ZOOM.value);
    }

    @Inject(method = "getProjectionMatrix", at = @At("RETURN"))
    private void kura$aspect(float fov, CallbackInfoReturnable<Matrix4f> cir) {
        if (Mod.ASPECT.on) cir.getReturnValue().scale(Mod.ASPECT.value, 1, 1);
    }

    @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
    private void kura$hurt(PoseStack pose, float pt, CallbackInfo ci) {
        if (Mod.NOHURT.on) ci.cancel();
    }
}
