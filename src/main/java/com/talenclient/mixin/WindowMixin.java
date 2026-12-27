package com.talenclient.mixin;

import com.talenclient.TalenClient;
import com.talenclient.module.impl.BorderlessModule;
import net.minecraft.client.util.Icons;
import net.minecraft.client.util.Monitor;
import net.minecraft.client.util.Window;
import net.minecraft.resource.ResourcePack;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.glfw.GLFWVidMode;
import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;

@Mixin(Window.class)
public abstract class WindowMixin {
    @Shadow @Final private long handle;
    @Shadow private boolean fullscreen;
    @Shadow private int x;
    @Shadow private int y;
    @Shadow private int width;
    @Shadow private int height;
    @Shadow private int windowedX;
    @Shadow private int windowedY;
    @Shadow private int windowedWidth;
    @Shadow private int windowedHeight;

    @Shadow public abstract Monitor getMonitor();

    @Unique private boolean talenclient$wasBorderless = false;

    @Inject(method = "setIcon", at = @At("HEAD"), cancellable = true)
    private void talenclient$setCustomIcon(ResourcePack resourcePack, Icons icons, CallbackInfo ci) {
        try (InputStream is = TalenClient.class.getResourceAsStream("/assets/talenclient/icon.png")) {
            if (is == null) return;
            byte[] pngBytes = is.readAllBytes();
            ByteBuffer rawBuf = MemoryUtil.memAlloc(pngBytes.length);
            try {
                rawBuf.put(pngBytes).flip();
                try (MemoryStack stack = MemoryStack.stackPush()) {
                    IntBuffer w = stack.mallocInt(1);
                    IntBuffer h = stack.mallocInt(1);
                    IntBuffer comp = stack.mallocInt(1);
                    ByteBuffer pixels = STBImage.stbi_load_from_memory(rawBuf, w, h, comp, 4);
                    if (pixels != null) {
                        try {
                            GLFWImage.Buffer images = GLFWImage.malloc(1, stack);
                            images.position(0);
                            images.width(w.get(0));
                            images.height(h.get(0));
                            images.pixels(pixels);
                            GLFW.glfwSetWindowIcon(this.handle, images);
                            ci.cancel();
                        } finally {
                            STBImage.stbi_image_free(pixels);
                        }
                    }
                }
            } finally {
                MemoryUtil.memFree(rawBuf);
            }
        } catch (Exception e) {
            TalenClient.LOGGER.warn("Failed to set TalenClient window icon", e);
        }
    }

    @Inject(method = "updateWindowRegion", at = @At("HEAD"), cancellable = true)
    private void talenclient$borderlessFullscreen(CallbackInfo ci) {
        boolean borderlessEnabled = true;
        if (TalenClient.getInstance() != null && TalenClient.getInstance().getModuleManager() != null) {
            BorderlessModule mod = TalenClient.getInstance().getModuleManager().get(BorderlessModule.class);
            if (mod != null) {
                borderlessEnabled = mod.isEnabled();
            }
        }

        if (!borderlessEnabled) {
            if (talenclient$wasBorderless) {
                GLFW.glfwSetWindowAttrib(this.handle, GLFW.GLFW_DECORATED, GLFW.GLFW_TRUE);
                talenclient$wasBorderless = false;
            }
            return;
        }

        if (this.fullscreen) {
            if (!talenclient$wasBorderless) {
                this.windowedX = this.x;
                this.windowedY = this.y;
                this.windowedWidth = Math.max(854, this.width);
                this.windowedHeight = Math.max(480, this.height);
            }

            long monitorHandle = 0L;
            Monitor mon = this.getMonitor();
            if (mon != null) {
                monitorHandle = mon.getHandle();
            }
            if (monitorHandle == 0L) {
                monitorHandle = GLFW.glfwGetPrimaryMonitor();
            }
            if (monitorHandle == 0L) return;

            GLFWVidMode vid = GLFW.glfwGetVideoMode(monitorHandle);
            if (vid == null) return;

            int monX = 0;
            int monY = 0;
            try (MemoryStack stack = MemoryStack.stackPush()) {
                IntBuffer px = stack.mallocInt(1);
                IntBuffer py = stack.mallocInt(1);
                GLFW.glfwGetMonitorPos(monitorHandle, px, py);
                monX = px.get(0);
                monY = py.get(0);
            }

            int monW = vid.width();
            int monH = vid.height();

            GLFW.glfwSetWindowAttrib(this.handle, GLFW.GLFW_DECORATED, GLFW.GLFW_FALSE);
            GLFW.glfwSetWindowMonitor(this.handle, 0L, monX, monY, monW, monH, GLFW.GLFW_DONT_CARE);

            this.x = monX;
            this.y = monY;
            this.width = monW;
            this.height = monH;
            this.talenclient$wasBorderless = true;
            ci.cancel();
        } else if (talenclient$wasBorderless) {
            GLFW.glfwSetWindowAttrib(this.handle, GLFW.GLFW_DECORATED, GLFW.GLFW_TRUE);
            int wx = this.windowedX;
            int wy = this.windowedY;
            int ww = Math.max(854, this.windowedWidth);
            int wh = Math.max(480, this.windowedHeight);
            if (wy < 30) wy = 40;
            GLFW.glfwSetWindowMonitor(this.handle, 0L, wx, wy, ww, wh, GLFW.GLFW_DONT_CARE);
            this.x = wx;
            this.y = wy;
            this.width = ww;
            this.height = wh;
            this.talenclient$wasBorderless = false;
            ci.cancel();
        }
    }
}
