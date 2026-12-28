package com.titussmp.buildbuddy.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.titussmp.buildbuddy.BuildBuddy;
import com.titussmp.buildbuddy.network.BuildBuddyPayloads;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.commands.Commands;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = BuildBuddy.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class BuildBuddyClient {
    private static KeyMapping openMenu;
    private BuildBuddyClient() {}

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        openMenu = new KeyMapping("key.buildbuddy.open_menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, "key.categories.buildbuddy");
        event.register(openMenu);
    }

    @SubscribeEvent
    public static void registerClientPayloads(RegisterClientPayloadHandlersEvent event) {
        event.register(BuildBuddyPayloads.ChatReply.TYPE, (payload, context) ->
            Minecraft.getInstance().execute(() -> BuildBuddyChatState.add(payload.error() ? "Error" : "BuildBuddy", payload.message()))
        );
    }

    @EventBusSubscriber(modid = BuildBuddy.MOD_ID, value = Dist.CLIENT)
    public static final class ClientEvents {
        private ClientEvents() {}
        @SubscribeEvent
        public static void registerClientCommands(RegisterClientCommandsEvent event) {
            event.getDispatcher().register(Commands.literal("buildbuddy").executes(context -> {
                Minecraft.getInstance().setScreen(new BuildBuddyScreen());
                return 1;
            }));
        }
        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Post event) {
            if (openMenu != null && openMenu.consumeClick()) Minecraft.getInstance().setScreen(new BuildBuddyScreen());
        }
    }

    public static final class BuildBuddyScreen extends Screen {
        private static final String[] TABS = {"Chat", "Builds", "Trains", "Factories", "Materials", "Settings"};
        private int selectedTab = 0;
        private net.minecraft.client.gui.components.EditBox input;

        protected BuildBuddyScreen() { super(Component.literal("BuildBuddy AI")); }

        @Override
        protected void init() {
            int left = Math.max(12, (width - 440) / 2);
            int top = Math.max(12, (height - 270) / 2);
            int tabWidth = 440 / TABS.length;
            for (int i = 0; i < TABS.length; i++) {
                final int tab = i;
                addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal(TABS[i]), b -> {
                    selectedTab = tab;
                    rebuildWidgets();
                }).bounds(left + i * tabWidth, top, tabWidth - 2, 22).build());
            }
            if (selectedTab == 0) {
                input = new net.minecraft.client.gui.components.EditBox(font, left + 8, top + 232, 350, 20, Component.literal("Ask BuildBuddy..."));
                input.setMaxLength(1000);
                input.setHint(Component.literal("Ask about a build, train, factory, or materials..."));
                addRenderableWidget(input);
                addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal("Send"), b -> sendMessage())
                    .bounds(left + 364, top + 231, 68, 22).build());
            } else {
                addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal("Back to Chat"), b -> {
                    selectedTab = 0;
                    rebuildWidgets();
                }).bounds(left + 150, top + 230, 140, 22).build());
            }
        }

        private void sendMessage() {
            if (input == null || input.getValue().isBlank() || minecraft == null || minecraft.player == null) return;
            String message = input.getValue().trim();
            BuildBuddyChatState.add("You", message);
            input.setValue("");
            PacketDistributor.sendToServer(new BuildBuddyPayloads.ChatRequest(message));
        }

        @Override
        public void render(net.minecraft.client.gui.GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            renderBackground(graphics, mouseX, mouseY, partialTick);
            int left = Math.max(12, (width - 440) / 2);
            int top = Math.max(12, (height - 270) / 2);
            graphics.fill(left - 4, top - 8, left + 444, top + 266, 0xE9161B27);
            graphics.drawCenteredString(font, title, width / 2, top - 22, 0x55FFFF);
            if (selectedTab == 0) {
                graphics.drawString(font, "AI CHAT  •  Minecraft 1.21.1 / Create 6", left + 10, top + 32, 0x55FFFF);
                var lines = BuildBuddyChatState.lines();
                int start = Math.max(0, lines.size() - 10);
                int y = top + 54;
                for (int i = start; i < lines.size(); i++) {
                    graphics.drawString(font, font.plainSubstrByWidth(lines.get(i), 420), left + 10, y, 0xE5E7EB);
                    y += 16;
                }
                if (lines.isEmpty()) {
                    graphics.drawString(font, "Hi! I can help plan Minecraft builds, Create factories, and trains.", left + 10, y, 0xFFFFFF);
                    graphics.drawString(font, "Describe what you want to make. Plans are suggestions, not automatic world edits.", left + 10, y + 18, 0xAAB4C3);
                }
            } else {
                graphics.drawString(font, TABS[selectedTab].toUpperCase(), left + 12, top + 38, 0x55FFFF);
                String[] descriptions = {
                    "", "Build plans and approvals will appear here. Describe a project in Chat to get started.",
                    "Plan locomotives, carriages, stations, track routes, and signals in Chat.",
                    "Plan belts, crafters, deployers, arms, shafts, and factory layouts in Chat.",
                    "Material lists from AI plans will appear here in a future milestone.",
                    "The server owner configures the private AI connection with environment variables."
                };
                graphics.drawWordWrap(font, Component.literal(descriptions[selectedTab]), left + 12, top + 62, 410, 0xFFFFFF);
            }
            super.render(graphics, mouseX, mouseY, partialTick);
        }

        @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) { onClose(); return true; }
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
        @Override public boolean isPauseScreen() { return false; }
    }
}
