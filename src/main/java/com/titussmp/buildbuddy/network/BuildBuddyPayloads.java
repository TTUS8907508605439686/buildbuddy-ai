package com.titussmp.buildbuddy.network;

import com.titussmp.buildbuddy.BuildBuddy;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public final class BuildBuddyPayloads {
    private BuildBuddyPayloads() {}

    public record ChatRequest(String message) implements CustomPacketPayload {
        public static final Type<ChatRequest> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(BuildBuddy.MOD_ID, "chat_request"));
        public static final StreamCodec<FriendlyByteBuf, ChatRequest> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.STRING_UTF8, ChatRequest::message, ChatRequest::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public record ChatReply(String message, boolean error) implements CustomPacketPayload {
        public static final Type<ChatReply> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(BuildBuddy.MOD_ID, "chat_reply"));
        public static final StreamCodec<FriendlyByteBuf, ChatReply> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ChatReply::message,
            ByteBufCodecs.BOOL, ChatReply::error,
            ChatReply::new
        );
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }
}
