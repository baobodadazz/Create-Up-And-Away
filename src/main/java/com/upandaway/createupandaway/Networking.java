package com.upandaway.createupandaway;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class Networking {
    public record FlightTogglePacket(boolean toggle) implements CustomPacketPayload {
        public static final Type<FlightTogglePacket> TYPE =
                new Type<>(ModRegistry.id("flight_toggle"));
        public static final StreamCodec<RegistryFriendlyByteBuf, FlightTogglePacket> CODEC =
                StreamCodec.composite(ByteBufCodecs.BOOL,
                        FlightTogglePacket::toggle, FlightTogglePacket::new);

        @Override
        public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(
                FlightTogglePacket.TYPE, FlightTogglePacket.CODEC,
                (packet, context) -> {
                    if (context.player() instanceof ServerPlayer serverPlayer && packet.toggle()) {
                        FlightSystem.toggle(serverPlayer);
                    }
                });
    }
    private Networking() {}
}
