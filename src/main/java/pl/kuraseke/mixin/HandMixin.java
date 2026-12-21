package pl.kuraseke.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.kuraseke.Mod;

@Mixin(ItemInHandRenderer.class)
public class HandMixin {
    @Inject(method = "renderArmWithItem", at = @At("HEAD"))
    private void kura$push(AbstractClientPlayer player, float pt, float pitch, InteractionHand hand, float swing,
                           ItemStack stack, float equip, PoseStack pose, MultiBufferSource buffers, int light, CallbackInfo ci) {
        pose.pushPose();
        if (Mod.HANDHEIGHT.on) pose.translate(0, Mod.HANDHEIGHT.value, 0);
        if (Mod.HANDSIZE.on) {
            float s = Mod.HANDSIZE.value;
            float side = hand == InteractionHand.MAIN_HAND ? 0.5f : -0.5f;
            pose.translate(side, -0.5f, -0.7f);
            pose.scale(s, s, s);
            pose.translate(-side, 0.5f, 0.7f);
        }
    }

    @Inject(method = "renderArmWithItem", at = @At("RETURN"))
    private void kura$pop(AbstractClientPlayer player, float pt, float pitch, InteractionHand hand, float swing,
                          ItemStack stack, float equip, PoseStack pose, MultiBufferSource buffers, int light, CallbackInfo ci) {
        pose.popPose();
    }
}
