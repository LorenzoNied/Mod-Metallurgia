package com.metallurgia.skill;

import java.util.EnumMap;
import java.util.Map;

import com.metallurgia.combat.api.CombatApi;
import com.metallurgia.combat.api.Moveset;
import com.metallurgia.combat.api.Moveset.Trail;
import com.metallurgia.combat.api.Moveset.Weight;
import com.metallurgia.forging.ForgedBowItem;
import com.metallurgia.forging.ForgedCrossbowItem;
import com.metallurgia.forging.ForgedItem;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.registry.ModDataComponents;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Forged weapons in the Metallurgia Combat mod: attacks are Minecraft's own; holding the attack
 * button and letting go uses the weapon skill of {@link WeaponSkills} (with its element and the
 * exclusive power of magic metals). Hits leave a trail in the element's color. The bow charges by
 * drawing it (the same bar shows its charged shot).
 */
public final class Movesets {
    private static final Map<ForgedKind, Moveset> SETS = new EnumMap<>(ForgedKind.class);
    /** The crossbow: its skill is an exploding bolt of its element. */
    private static final Moveset CROSSBOW = new Moveset(Weight.MEDIUM, Trail.NONE, Movesets::skill);

    private Movesets() {}

    public static void register() {
        for (ForgedKind kind : ForgedKind.values()) {
            if (WeaponSkills.hasSkill(kind)) SETS.put(kind, new Moveset(weight(kind), trail(kind), Movesets::skill));
        }
        CombatApi.registerMovesets(stack -> stack.getItem() instanceof ForgedItem forged ? SETS.get(forged.kind())
                : stack.getItem() instanceof ForgedCrossbowItem ? CROSSBOW : null);
        CombatApi.registerChargedUse(stack -> stack.getItem() instanceof ForgedBowItem ? ForgedBowItem.CHARGE_TICKS : 0);
        CombatApi.registerHooks(new CombatApi.Hooks() {
            @Override
            public int trailColor(ItemStack weapon) {
                Element element = Element.of(weapon.get(ModDataComponents.CAST_METAL.get()));
                return element == Element.NONE ? 0xF0F0F0 : element.color;
            }

            @Override
            public @Nullable ParticleOptions hitParticle(ItemStack weapon) {
                Element element = Element.of(weapon.get(ModDataComponents.CAST_METAL.get()));
                return element == Element.NONE ? null : ElementEffects.particle(element);
            }
        });
    }

    private static boolean skill(net.minecraft.server.level.ServerPlayer player, ItemStack weapon, boolean charged) {
        return WeaponSkills.use(player, charged ? WeaponSkills.CHARGED : WeaponSkills.HOLD);
    }

    public static @Nullable Moveset of(ForgedKind kind) {
        return SETS.get(kind);
    }

    /** How hard a hit shakes the screen. */
    private static Weight weight(ForgedKind kind) {
        return switch (kind) {
            case GREATSWORD, WARHAMMER, ANCHOR, THUNDER_HAMMER, FLANGED_MACE, WAR_AXE, THROWING_AXE, FLAIL -> Weight.HEAVY;
            case KATANA, RAPIER, DAGGER, STILETTO, THROWING_KNIFE, CLAWS, CHAKRAM -> Weight.LIGHT;
            default -> Weight.MEDIUM;
        };
    }

    /** The trail a hit leaves: a slash for blades, a line for thrusting weapons, a shockwave for hammers. */
    private static Trail trail(ForgedKind kind) {
        return switch (kind) {
            case RAPIER, PIKE, LANCE, FORGED_TRIDENT -> Trail.THRUST;
            case WARHAMMER, ANCHOR, THUNDER_HAMMER, FLANGED_MACE -> Trail.SLAM;
            case DOUBLE_BLADE -> Trail.RING;
            case SHIELD -> Trail.NONE;
            default -> Trail.SLASH;
        };
    }
}
