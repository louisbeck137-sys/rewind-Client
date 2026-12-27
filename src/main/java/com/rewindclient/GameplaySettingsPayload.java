package com.rewindclient;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record GameplaySettingsPayload(boolean fly, boolean noFall, boolean speed, boolean reach, boolean spider,
        double flySpeed, double speedMultiplier, double reachDistance) implements CustomPacketPayload {
    public static final Type<GameplaySettingsPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath("rewind-client", "gameplay_settings"));
    public static final StreamCodec<RegistryFriendlyByteBuf, GameplaySettingsPayload> CODEC =
            StreamCodec.of(
                    (RegistryFriendlyByteBuf buffer, GameplaySettingsPayload payload) -> {
                        buffer.writeBoolean(payload.fly());
                        buffer.writeBoolean(payload.noFall());
                        buffer.writeBoolean(payload.speed());
                        buffer.writeBoolean(payload.reach());
                        buffer.writeBoolean(payload.spider());
                        buffer.writeDouble(payload.flySpeed());
                        buffer.writeDouble(payload.speedMultiplier());
                        buffer.writeDouble(payload.reachDistance());
                    },
                    buffer -> new GameplaySettingsPayload(
                            buffer.readBoolean(), buffer.readBoolean(), buffer.readBoolean(),
                            buffer.readBoolean(), buffer.readBoolean(),
                            buffer.readDouble(), buffer.readDouble(), buffer.readDouble()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
