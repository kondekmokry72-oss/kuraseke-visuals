package pl.kuraseke;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import org.lwjgl.glfw.GLFW;

public class Kuraseke implements ClientModInitializer {
    public static KeyMapping zoom;
    private static boolean gaveVision;
    private static CloudStatus oldClouds;

    @Override
    public void onInitializeClient() {
        Mod.load();
        KeyMapping menu = key("Menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        zoom = key("Zoom", GLFW.GLFW_KEY_C);
        HudRenderCallback.EVENT.register((g, delta) -> Hud.render(g));
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide) hit(entity);
            return InteractionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) mc.setScreen(new Menu());
            tick(mc);
        });
    }

    private static KeyMapping key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping(name, InputConstants.Type.KEYSYM, code, "Kuraseke Visuals"));
    }

    private static void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null) { gaveVision = false; return; }
        if (Mod.FULLBRIGHT.on) {
            if (gaveVision || !mc.player.hasEffect(MobEffects.NIGHT_VISION)) {
                mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 600, 0, false, false, false));
                gaveVision = true;
            }
        } else if (gaveVision) {
            mc.player.removeEffect(MobEffects.NIGHT_VISION);
            gaveVision = false;
        }
        if (Mod.NOCLOUDS.on) {
            if (oldClouds == null) oldClouds = mc.options.cloudStatus().get();
            mc.options.cloudStatus().set(CloudStatus.OFF);
        } else if (oldClouds != null) {
            mc.options.cloudStatus().set(oldClouds);
            oldClouds = null;
        }
        if (Mod.TRAIL.on && mc.player.getDeltaMovement().horizontalDistanceSqr() > 0.005)
            mc.level.addParticle(ParticleTypes.END_ROD, mc.player.getX(), mc.player.getY() + 0.1, mc.player.getZ(), 0, 0.01, 0);
    }

    private static void hit(Entity e) {
        if (Mod.PARTICLES.on) burst(e, ParticleTypes.CRIT, (int) Mod.PARTICLES.value);
        if (Mod.HEARTS.on) burst(e, ParticleTypes.HEART, 4);
        if (Mod.HITSOUND.on) Minecraft.getInstance().player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, Mod.HITSOUND.value, 1.6f);
    }

    private static void burst(Entity e, SimpleParticleType type, int count) {
        for (int i = 0; i < count; i++)
            Minecraft.getInstance().level.addParticle(type, e.getRandomX(0.8), e.getRandomY(), e.getRandomZ(0.8),
                    (Math.random() - 0.5) * 0.4, Math.random() * 0.3, (Math.random() - 0.5) * 0.4);
    }
}
