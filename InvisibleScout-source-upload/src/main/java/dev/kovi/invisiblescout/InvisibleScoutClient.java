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

import java.util.ArrayList;
import java.util.List;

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

        List<String> invisiblePlayers = new ArrayList<>();
        for (PlayerEntity player : client.world.getPlayers()) {
            if (player != client.player && player.hasStatusEffect(StatusEffects.INVISIBILITY)) {
                invisiblePlayers.add(player.getName().getString());
            }
        }

        int visibleNames = Math.min(invisiblePlayers.size(), 3);
        boolean hasOverflow = invisiblePlayers.size() > visibleNames;
        int rows = Math.max(1, visibleNames + (hasOverflow ? 1 : 0));
        int panelX = 8;
        int panelY = 8;
        int panelWidth = 218;
        int panelHeight = 51 + rows * 13;

        // Layered translucent surfaces create a lightweight glass-panel effect.
        context.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xB80A111B);
        context.fill(panelX + 1, panelY + 1, panelX + panelWidth - 1, panelY + panelHeight - 1, 0x351E3040);
        context.fill(panelX, panelY, panelX + panelWidth, panelY + 1, 0x66FFFFFF);
        context.fill(panelX, panelY, panelX + 2, panelY + panelHeight, 0xFF000000 | config.highlightColor);
        context.fill(panelX + 2, panelY + 27, panelX + panelWidth - 7, panelY + 28, 0x35FFFFFF);
        context.fill(panelX + 2, panelY + panelHeight - 1, panelX + panelWidth, panelY + panelHeight, 0x22FFFFFF);

        int titleColor = 0xFFF0F5FA;
        int mutedColor = 0xFFA9B8C8;
        int accentColor = 0xFF75E6A2;
        String title = "INVISIBLE SCOUT";
        context.drawTextWithShadow(client.textRenderer, Text.literal(title), panelX + 10, panelY + 8, titleColor);

        String status = config.enabled ? "АКТИВЕН" : "ВЫКЛ";
        int statusWidth = client.textRenderer.getWidth(status);
        int badgeX = panelX + panelWidth - statusWidth - 20;
        int badgeColor = config.enabled ? 0x5537D987 : 0x55E06A6A;
        int statusTextColor = config.enabled ? 0xFF8BF0B0 : 0xFFFFA0A0;
        context.fill(badgeX - 5, panelY + 7, panelX + panelWidth - 9, panelY + 21, badgeColor);
        context.drawTextWithShadow(client.textRenderer, Text.literal(status), badgeX, panelY + 10, statusTextColor);

        String countLabel = "НЕВИДИМЫЕ ИГРОКИ";
        context.drawText(client.textRenderer, Text.literal(countLabel), panelX + 10, panelY + 33, mutedColor, false);
        String count = Integer.toString(invisiblePlayers.size());
        int countWidth = client.textRenderer.getWidth(count);
        context.drawTextWithShadow(client.textRenderer, Text.literal(count),
                panelX + panelWidth - countWidth - 11, panelY + 31, accentColor);

        int rowY = panelY + 51;
        if (invisiblePlayers.isEmpty()) {
            context.fill(panelX + 11, rowY + 4, panelX + 15, rowY + 8, 0xFF748494);
            context.drawText(client.textRenderer, Text.literal("Поблизости никого нет"),
                    panelX + 21, rowY + 1, mutedColor, false);
        } else {
            for (int i = 0; i < visibleNames; i++) {
                String name = invisiblePlayers.get(i);
                if (name.length() > 24) {
                    name = name.substring(0, 21) + "...";
                }
                int lineY = rowY + i * 13;
                context.fill(panelX + 11, lineY + 4, panelX + 15, lineY + 8, accentColor);
                context.drawText(client.textRenderer, Text.literal(name),
                        panelX + 21, lineY + 1, 0xFFE2EAF2, false);
            }
            if (hasOverflow) {
                int lineY = rowY + visibleNames * 13;
                String more = "+ " + (invisiblePlayers.size() - visibleNames) + " ещё";
                context.drawText(client.textRenderer, Text.literal(more),
                        panelX + 21, lineY + 1, mutedColor, false);
            }
        }
    }
}
