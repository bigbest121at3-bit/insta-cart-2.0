package dev.instacart;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class InstaCartClient implements ClientModInitializer {
    public static KeyMapping cartKey;
    public static KeyMapping menuKey;

    @Override
    public void onInitializeClient() {
        Config.load();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("instacart", "main"));

        cartKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.instacart.cart", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, category));
        menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.instacart.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                if (client.screen == null) client.setScreen(new ConfigScreen());
            }
            while (cartKey.consumeClick()) {
                if (Config.enabled && client.screen == null) CartMacro.start(client);
            }
            CartMacro.tick(client);
        });
    }
}
