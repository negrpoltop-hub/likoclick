package ru.ytka.autoclicker;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.lwjgl.glfw.GLFW;

public class AutoClickerClient implements ClientModInitializer {
    public static boolean enabled = false;
    public static int cps = 10;

    private static KeyMapping openKey;
    private static boolean splashShown = false;
    private static double acc = 0;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category cat = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("autoclicker", "main"));
        openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.autoclicker.menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_P, // клавиша З на русской раскладке
                cat));
        ClientTickEvents.END_CLIENT_TICK.register(AutoClickerClient::tick);
    }

    private static void swing(LocalPlayer player) {
        player.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, true);
    }

    private static void tick(Minecraft mc) {
        if (!splashShown && mc.gui.screen() instanceof TitleScreen title) {
            splashShown = true;
            mc.gui.setScreen(new LikoSplashScreen(title));
            return;
        }

        while (openKey.consumeClick()) {
            mc.gui.setScreen(new ClickerScreen());
        }

        LocalPlayer player = mc.player;
        if (!enabled || player == null || mc.gameMode == null || mc.gui.screen() != null) {
            acc = 0;
            return;
        }

        boolean lmb = mc.options.keyAttack.isDown();
        boolean rmb = mc.options.keyUse.isDown();
        if (!lmb && !rmb) {
            acc = 0;
            return;
        }

        acc += cps / 20.0;
        int clicks = (int) acc;
        acc -= clicks;

        for (int i = 0; i < clicks; i++) {
            HitResult hit = mc.hitResult;
            if (hit == null) break;

            if (lmb) {
                if (hit instanceof BlockHitResult b && hit.getType() == HitResult.Type.BLOCK) {
                    mc.gameMode.startDestroyBlock(b.getBlockPos(), b.getDirection());
                    swing(player);
                } else if (hit instanceof EntityHitResult e) {
                    mc.gameMode.attack(player, e.getEntity());
                    swing(player);
                }
            }
            if (rmb && hit instanceof BlockHitResult b && hit.getType() == HitResult.Type.BLOCK) {
                if (mc.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, b).consumesAction()) {
                    swing(player);
                }
            }
        }
    }
}
