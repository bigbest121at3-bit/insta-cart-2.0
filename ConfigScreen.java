package dev.instacart;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class ConfigScreen extends Screen {
    private KeyMapping listening;

    public ConfigScreen() {
        super(Component.literal("InstaCart Settings"));
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = height / 2 - 70;

        int titleWidth = font.width(title);
        addRenderableWidget(new StringWidget((width - titleWidth) / 2, y, titleWidth, 10, title, font));

        add(x, y + 20, "InstaCart: " + (Config.enabled ? "ON" : "OFF"), () -> Config.enabled = !Config.enabled);
        add(x, y + 44, keyLabel("Cart key", InstaCartClient.cartKey), () -> listening = InstaCartClient.cartKey);
        add(x, y + 68, keyLabel("Menu key", InstaCartClient.menuKey), () -> listening = InstaCartClient.menuKey);
        add(x, y + 92, "Bow charge: " + Config.chargeTicks + " ticks", () ->
                Config.chargeTicks = Config.chargeTicks >= 20 ? 3 : Config.chargeTicks + 1);
        add(x, y + 122, "Done", this::onClose);
    }

    private void add(int x, int y, String label, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), button -> {
            action.run();
            Config.save();
            if (minecraft.screen == this) rebuildWidgets();
        }).bounds(x, y, 200, 20).build());
    }

    private String keyLabel(String name, KeyMapping key) {
        return name + ": " + (listening == key ? "> press a key <" : key.getTranslatedKeyMessage().getString());
    }

    private void bind(InputConstants.Key key) {
        listening.setKey(key);
        listening = null;
        KeyMapping.resetMapping();
        minecraft.options.save();
        rebuildWidgets();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (listening != null) {
            // Escape unbinds
            bind(event.key() == GLFW.GLFW_KEY_ESCAPE
                    ? InputConstants.UNKNOWN
                    : InputConstants.Type.KEYSYM.getOrCreate(event.key()));
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (listening != null) {
            bind(InputConstants.Type.MOUSE.getOrCreate(event.button()));
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
