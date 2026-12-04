package com.alterealidades.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class ClientKeys {
    public static final KeyMapping CYCLE = new KeyMapping("key.alterealidades.cycle",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, "key.categories.alterealidades");
    public static final KeyMapping USE = new KeyMapping("key.alterealidades.use",
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.alterealidades");

    private ClientKeys() {}
}
