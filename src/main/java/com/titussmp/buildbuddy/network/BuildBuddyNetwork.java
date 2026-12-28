package com.titussmp.buildbuddy.network;

import com.titussmp.buildbuddy.BuildBuddy;
import com.titussmp.buildbuddy.server.BuildBuddyAiService;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@EventBusSubscriber(modid = BuildBuddy.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class BuildBuddyNetwork {
    private BuildBuddyNetwork() {}

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(BuildBuddyPayloads.ChatRequest.TYPE, BuildBuddyPayloads.ChatRequest.STREAM_CODEC,
            (payload, context) -> {
                if (!(context.player() instanceof ServerPlayer player)) return;
                String message = payload.message() == null ? "" : payload.message().trim();
                if (message.isEmpty() || message.length() > 1000) return;
                BuildBuddyAiService.ask(player, message).thenAccept(reply ->
                    PacketDistributor.sendToPlayer(player, new BuildBuddyPayloads.ChatReply(reply, reply.startsWith("BuildBuddy connection error:")))
                );
            });
    }
}
