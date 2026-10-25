package com.metallurgia.combat;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** The messages of the combat mod. */
public final class CombatPayloads {
    private CombatPayloads() {}

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MetallurgiaCombat.MODID, path);
    }

    /** Client -> server: the attack button was let go after being held this many ticks (the special move). */
    public record Release(int held) implements CustomPacketPayload {
        public static final Type<Release> TYPE = new Type<>(id("release"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Release> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(Release::new, Release::held).cast();

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Server -> the striker: shake the screen. kind 0 = a hit, 1 = a heavy hit or a special move. */
    public record Feedback(int kind) implements CustomPacketPayload {
        public static final int HIT = 0, HEAVY_HIT = 1;
        public static final Type<Feedback> TYPE = new Type<>(id("feedback"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Feedback> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(Feedback::new, Feedback::kind).cast();

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
