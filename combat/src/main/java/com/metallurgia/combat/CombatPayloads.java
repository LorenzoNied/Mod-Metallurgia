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

    /** Client -> server: something the player did (see the constants) and a value. */
    public record Action(int kind, int value) implements CustomPacketPayload {
        public static final int STRIKE = 0, RELEASE = 1, DODGE = 2, GUARD = 3, STANCE = 4, CHARGE = 5;
        public static final Type<Action> TYPE = new Type<>(id("action"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Action> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Action::kind, ByteBufCodecs.VAR_INT, Action::value, Action::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /**
     * Server -> clients: a player plays an animation. layer 0 = an action (plays once, lasting ticks),
     * layer 1 = a looping pose (guard, charging; an empty animation clears it).
     */
    public record Animate(int entity, String animation, int ticks, int layer) implements CustomPacketPayload {
        public static final Type<Animate> TYPE = new Type<>(id("animate"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Animate> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Animate::entity, ByteBufCodecs.STRING_UTF8, Animate::animation,
                ByteBufCodecs.VAR_INT, Animate::ticks, ByteBufCodecs.VAR_INT, Animate::layer, Animate::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /**
     * Server -> the striker: feedback. kind 0 = a hit (value = hits in the combo), 1 = a heavy hit,
     * 2 = a parry, 3 = a perfect dodge, 4 = the stance is now value, 5 = dodge ready again in value ticks.
     */
    public record Feedback(int kind, int value) implements CustomPacketPayload {
        public static final int HIT = 0, HEAVY_HIT = 1, PARRY = 2, PERFECT_DODGE = 3, STANCE = 4, DODGE_COOLDOWN = 5;
        public static final Type<Feedback> TYPE = new Type<>(id("feedback"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Feedback> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Feedback::kind, ByteBufCodecs.VAR_INT, Feedback::value, Feedback::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
