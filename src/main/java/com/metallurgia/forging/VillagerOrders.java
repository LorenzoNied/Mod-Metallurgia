package com.metallurgia.forging;

import java.util.Arrays;
import java.util.List;

import com.metallurgia.Metallurgia;
import com.metallurgia.forging.item.ForgedItem;
import com.metallurgia.registry.ModDataComponents;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Smith orders: weaponsmiths, armorers and toolsmiths ask for a forged item of a minimum quality
 * and pay emeralds for it. Sneak + right-click the villager: with an empty hand (or any other item)
 * it says what it wants; holding a matching item it buys it. Each villager keeps one order
 * (saved on it) until it is delivered, then thinks of a new one.
 */
public final class VillagerOrders {
    /** One order: what item, the lowest quality accepted, and the emeralds paid. */
    public record Order(ForgedKind kind, Quality quality, int reward) {
        public static final Codec<Order> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.STRING.xmap(ForgedKind::valueOf, ForgedKind::name).fieldOf("kind").forGetter(Order::kind),
                Codec.STRING.xmap(Quality::valueOf, Quality::name).fieldOf("quality").forGetter(Order::quality),
                Codec.intRange(1, 64).fieldOf("reward").forGetter(Order::reward)
        ).apply(i, Order::new));
    }

    public static final AttachmentType<Order> ORDER = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(Metallurgia.MODID, "smith_order"), builder -> builder.persistent(Order.CODEC));

    public static void register() {
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (!(entity instanceof Villager villager) || !player.isShiftKeyDown() || villager.isBaby() || kinds(villager).isEmpty()) {
                return InteractionResult.PASS;
            }
            if (level instanceof ServerLevel serverLevel) talk(serverLevel, player, villager, player.getItemInHand(hand));
            return InteractionResult.SUCCESS;
        });
    }

    private static void talk(ServerLevel level, Player player, Villager villager, ItemStack held) {
        Order order = villager.getAttached(ORDER);
        if (order == null) {
            order = newOrder(kinds(villager), villager.getRandom());
            villager.setAttached(ORDER, order);
        }
        if (fulfills(order, held)) {
            held.shrink(1);
            player.getInventory().placeItemBackInInventory(new ItemStack(Items.EMERALD, order.reward()), Prediction.SERVER_ONLY);
            villager.removeAttached(ORDER);
            villager.playSound(SoundEvents.VILLAGER_YES, 1.0F, 1.0F);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, villager.getX(), villager.getY(1.0), villager.getZ(), 10, 0.4, 0.4, 0.4, 0.1);
            player.sendSystemMessage(Component.translatable("metallurgia.order.delivered", order.reward()).withStyle(ChatFormatting.GREEN));
            return;
        }
        boolean rightKind = held.getItem() instanceof ForgedItem forged && forged.kind() == order.kind();
        villager.playSound(rightKind ? SoundEvents.VILLAGER_NO : SoundEvents.VILLAGER_AMBIENT, 1.0F, 1.0F);
        Component item = Component.translatable("item.metallurgia." + order.kind().itemId());
        player.sendSystemMessage(Component.translatable(rightKind ? "metallurgia.order.low_quality" : "metallurgia.order.wants",
                item, order.quality().displayName(), order.reward()).withStyle(ChatFormatting.GOLD));
    }

    /** The item is the ordered kind and at least the ordered quality. */
    public static boolean fulfills(Order order, ItemStack stack) {
        if (!(stack.getItem() instanceof ForgedItem forged) || forged.kind() != order.kind()) return false;
        int purity = stack.getOrDefault(ModDataComponents.PURITY.get(), 0);
        return Quality.of(purity).ordinal() >= order.quality().ordinal();
    }

    /** What a villager orders, by profession: weapons, armor (and shields) or tools. Empty for other villagers. */
    public static List<ForgedKind> kinds(Villager villager) {
        Holder<VillagerProfession> profession = villager.getVillagerData().profession();
        ForgedKind.Category category;
        if (profession.is(VillagerProfession.WEAPONSMITH)) category = ForgedKind.Category.WEAPON;
        else if (profession.is(VillagerProfession.ARMORER)) category = ForgedKind.Category.ARMOR;
        else if (profession.is(VillagerProfession.TOOLSMITH)) category = ForgedKind.Category.TOOL;
        else return List.of();
        return Arrays.stream(ForgedKind.values())
                .filter(k -> k.category == category || (category == ForgedKind.Category.ARMOR && k == ForgedKind.SHIELD))
                .filter(k -> k != ForgedKind.TONGS && k != ForgedKind.HAMMER)
                .toList();
    }

    /** Good (60%), excellent (30%) or masterwork (10%); better quality pays more. */
    public static Order newOrder(List<ForgedKind> kinds, RandomSource random) {
        ForgedKind kind = kinds.get(random.nextInt(kinds.size()));
        float roll = random.nextFloat();
        Quality quality = roll < 0.6F ? Quality.GOOD : roll < 0.9F ? Quality.EXCELLENT : Quality.MASTERWORK;
        int base = switch (quality) {
            case GOOD -> 8;
            case EXCELLENT -> 16;
            default -> 32;
        };
        return new Order(kind, quality, base + random.nextInt(5));
    }

    private VillagerOrders() {}
}
