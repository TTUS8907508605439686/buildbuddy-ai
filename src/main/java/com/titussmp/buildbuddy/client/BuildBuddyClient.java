package com.titussmp.buildbuddy.client;

import com.titussmp.buildbuddy.BuildBuddy;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = BuildBuddy.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class BuildBuddyClient {
    private static KeyMapping openMenu;

    private BuildBuddyClient() {}

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        openMenu = new KeyMapping(
            "key.buildbuddy.open_menu",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_B,
            "key.categories.buildbuddy"
        );
        event.register(openMenu);
    }

    @EventBusSubscriber(modid = BuildBuddy.MOD_ID, value = Dist.CLIENT)
    public static final class ClientEvents {
        private ClientEvents() {}

        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Post event) {
            if (openMenu != null && openMenu.consumeClick()) {
                Minecraft.getInstance().setScreen(new BuildBuddyScreen());
            }
        }
    }

    public static final class BuildBuddyScreen extends Screen {
        protected BuildBuddyScreen() {
            super(Component.literal("BuildBuddy AI"));
        }

        @Override
        public void render(net.minecraft.client.gui.GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            this.renderBackground(graphics, mouseX, mouseY, partialTick);
            int centerX = this.width / 2;
            int top = this.height / 2 - 90;
            graphics.drawCenteredString(this.font, this.title, centerX, top, 0x55FFFF);
            graphics.drawCenteredString(this.font, "Your AI building companion", centerX, top + 22, 0xFFFFFF);
            graphics.drawCenteredString(this.font, "Build plans, Create factories and trains", centerX, top + 48, 0xDDDDDD);
            graphics.drawCenteredString(this.font, "AI chat and construction controls are coming online.", centerX, top + 64, 0xAAAAAA);
            super.render(graphics, mouseX, mouseY, partialTick);
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }
    }
}
