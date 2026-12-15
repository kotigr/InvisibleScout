package dev.kovi.invisiblescout;

import dev.kovi.invisiblescout.config.ModConfig;
import dev.kovi.invisiblescout.screen.SettingsScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class InvisibleScoutClient implements ClientModInitializer {
    public static final String MOD_ID = "invisiblescout";

    private static KeyBinding toggleKey;
    private static KeyBinding settingsKey;

    @Override
    public void onInitializeClient() {
        ModConfig.load();

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.invisiblescout.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                KeyBinding.Category.MISC
        ));
        settingsKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.invisiblescout.settings",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_J,
                KeyBinding.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                ModConfig.INSTANCE.enabled = !ModConfig.INSTANCE.enabled;
                ModConfig.save();
                if (client.player != null) {
                    client.player.sendMessage(Text.literal("[Invisible Scout] " + (ModConfig.INSTANCE.enabled ? "Включён" : "Выключен")), true);
                }
            }
            while (settingsKey.wasPressed()) {
                client.setScreen(new SettingsScreen());
            }
        });

        HudElementRegistry.addLast(Identifier.of(MOD_ID, "hud"), (context, tickCounter) -> renderHud(context));
    }

    private static void renderHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        ModConfig config = ModConfig.INSTANCE;
        if (!config.showHud || client.player == null || client.world == null) {
            return;
        }

        int invisibleCount = 0;
        for (PlayerEntity player : client.world.getPlayers()) {
            if (player != client.player && player.hasStatusEffect(StatusEffects.INVISIBILITY)) {
                invisibleCount++;
            }
        }

        String status = config.enabled ? "ВКЛ" : "ВЫКЛ";
        String line = "Invisible Scout  |  " + status + "  |  невидимых: " + invisibleCount;
        int textColor = config.enabled ? 0xFFE9FFF0 : 0xFFFFD6D6;
        int width = client.textRenderer.getWidth(line);

        context.fill(6, 6, 14 + width, 24, 0x990B1018);
        context.fill(6, 6, 8, 24, 0xFF000000 | config.highlightColor);
        context.drawTextWithShadow(client.textRenderer, Text.literal(line), 11, 11, textColor);
    }
}
