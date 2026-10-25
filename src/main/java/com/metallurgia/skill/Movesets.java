package com.metallurgia.skill;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.metallurgia.combat.api.CombatApi;
import com.metallurgia.combat.api.Moveset;
import com.metallurgia.combat.api.Moveset.Weight;
import com.metallurgia.combat.api.Strike;
import com.metallurgia.combat.api.Strike.Trail;
import com.metallurgia.forging.ForgedItem;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.registry.ModDataComponents;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * The move sets of forged weapons, fought with the Metallurgia Combat mod: each kind has its own
 * combo, dash attack, air strike and special move (the weapon skill of {@link WeaponSkills}, with its
 * element and the exclusive power of magic metals). Strike trails take the element's color.
 */
public final class Movesets {
    private static final Map<ForgedKind, Moveset> SETS = new EnumMap<>(ForgedKind.class);

    private Movesets() {}

    private static Identifier anim(String path) {
        return Identifier.fromNamespaceAndPath("metallurgia_combat", path);
    }

    /** A strike: animation, ticks, damage, reach, width (cosine), lunge (blocks), trail, trail tilt. */
    private static Strike s(String animation, int ticks, float damage, double reach, double width, double lunge, Trail trail, float tilt) {
        return Strike.of(anim(animation), ticks, damage, reach, width, lunge, trail, tilt);
    }

    public static void register() {
        for (ForgedKind kind : ForgedKind.values()) {
            if (kind.category == ForgedKind.Category.WEAPON) SETS.put(kind, build(kind));
        }
        CombatApi.registerMovesets(stack -> stack.getItem() instanceof ForgedItem forged ? SETS.get(forged.kind()) : null);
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

    public static @Nullable Moveset of(ForgedKind kind) {
        return SETS.get(kind);
    }

    /** Throwing weapons keep right-click for the throw, so they cannot guard. */
    private static boolean guards(ForgedKind kind) {
        return switch (kind) {
            case THROWING_KNIFE, CHAKRAM, FORGED_TRIDENT, ANCHOR, THUNDER_HAMMER, THROWING_AXE -> false;
            default -> true;
        };
    }

    private static Moveset build(ForgedKind kind) {
        Strike airSlam = s("air_slam", 14, 1.6F, 3.0, -1, 0, Trail.SLAM, 0);
        Strike dashSlash = s("dash_slash", 12, 1.3F, 3.8, 0.3, 2.6, Trail.SLASH, 0);
        Strike dashThrust = s("dash_thrust", 12, 1.5F, 4.6, 0.75, 3.0, Trail.THRUST, 0);
        Strike dashHeavy = s("dash_heavy", 16, 1.7F, 3.6, 0.4, 2.0, Trail.SLAM, 0);
        Strike spinFinish = s("sword_3", 14, 1.4F, 3.3, -1, 0.2, Trail.RING, 0);
        record Plan(List<Strike> combo, Strike dash, @Nullable Strike quickDraw, Weight weight, String special, String charged) {}
        Plan plan = switch (kind) {
            case LONGSWORD -> new Plan(List.of(
                    s("sword_1", 9, 1.0F, 3.2, 0.3, 0.4, Trail.SLASH, -20),
                    s("sword_2", 9, 1.1F, 3.2, 0.3, 0.4, Trail.SLASH, 20), spinFinish),
                    dashSlash, null, Weight.MEDIUM, "special_spin", "special_spin");
            case KATANA -> new Plan(List.of(
                    s("katana_1", 6, 0.9F, 3.4, 0.4, 0.3, Trail.SLASH, -15),
                    s("katana_2", 6, 0.9F, 3.4, 0.4, 0.3, Trail.SLASH, 15),
                    s("katana_3", 7, 1.0F, 3.4, 0.5, 0.3, Trail.SLASH, 80),
                    s("katana_4", 10, 1.4F, 4.2, 0.8, 1.0, Trail.THRUST, 0)),
                    dashSlash, s("katana_draw", 8, 1.4F, 4.5, 0.35, 1.6, Trail.SLASH, 0), Weight.LIGHT, "special_draw", "special_draw");
            case GREATSWORD -> new Plan(List.of(
                    s("greatsword_1", 14, 1.2F, 3.8, 0.1, 0.5, Trail.SLASH, -25),
                    s("greatsword_2", 14, 1.3F, 3.8, 0.1, 0.5, Trail.SLASH, 25),
                    s("greatsword_3", 18, 1.8F, 3.6, 0.5, 0.6, Trail.SLAM, 0)),
                    dashHeavy, null, Weight.HEAVY, "special_slash", "special_slam");
            case RAPIER -> new Plan(List.of(
                    s("rapier_1", 5, 0.8F, 4.0, 0.85, 0.3, Trail.THRUST, 0),
                    s("rapier_2", 5, 0.8F, 4.0, 0.85, 0.3, Trail.THRUST, 0),
                    s("rapier_3", 5, 0.9F, 4.0, 0.85, 0.3, Trail.THRUST, 0),
                    s("rapier_4", 8, 1.3F, 4.6, 0.9, 1.2, Trail.THRUST, 0)),
                    dashThrust, null, Weight.LIGHT, "special_thrust", "special_thrust");
            case DAGGER, STILETTO, THROWING_KNIFE -> new Plan(List.of(
                    s("dagger_1", 4, 0.7F, 2.6, 0.4, 0.2, Trail.SLASH, -10),
                    s("dagger_2", 4, 0.7F, 2.6, 0.4, 0.2, Trail.SLASH, 10),
                    s("dagger_3", 4, 0.8F, 2.8, 0.7, 0.3, Trail.THRUST, 0),
                    s("dagger_4", 7, 1.2F, 2.6, 0.4, 0.3, Trail.SLASH, -80)),
                    dashThrust, null, Weight.LIGHT, kind == ForgedKind.THROWING_KNIFE ? "special_slash" : "special_thrust", "special_thrust");
            case CLAWS -> new Plan(List.of(
                    s("claws_1", 4, 0.6F, 2.6, 0.4, 0.2, Trail.SLASH, 0),
                    s("claws_2", 4, 0.6F, 2.6, 0.4, 0.2, Trail.THRUST, 0),
                    s("claws_3", 4, 0.6F, 2.6, 0.4, 0.2, Trail.THRUST, 0),
                    s("claws_4", 4, 0.7F, 2.6, 0.4, 0.2, Trail.SLASH, 0),
                    s("claws_5", 8, 1.2F, 2.6, 0.4, 0.4, Trail.SLASH, -80)),
                    dashThrust, null, Weight.LIGHT, "special_spin", "special_spin");
            case PIKE, LANCE, FORGED_TRIDENT -> new Plan(List.of(
                    s("spear_1", 9, 1.0F, 5.0, 0.85, 0.4, Trail.THRUST, 0),
                    s("spear_2", 9, 1.1F, 5.0, 0.85, 0.4, Trail.THRUST, 0),
                    s("spear_3", 12, 1.3F, 4.5, 0.0, 0.4, Trail.SLASH, -10)),
                    dashThrust, null, Weight.MEDIUM, kind == ForgedKind.FORGED_TRIDENT ? "special_slam" : "special_thrust", "special_thrust");
            case HALBERD, GLAIVE, SCYTHE -> new Plan(List.of(
                    s("polearm_1", 11, 1.0F, 4.2, 0.0, 0.4, Trail.SLASH, -10),
                    s("polearm_2", 11, 1.1F, 4.2, 0.0, 0.4, Trail.SLASH, 10),
                    s("polearm_3", 14, 1.6F, 4.2, 0.5, 0.5, Trail.SLASH, 85)),
                    dashThrust, null, Weight.MEDIUM, kind == ForgedKind.SCYTHE ? "special_spin" : "special_slash", "special_slash");
            case WARHAMMER, ANCHOR, THUNDER_HAMMER -> new Plan(List.of(
                    s("heavy_1", 13, 1.1F, 3.2, 0.3, 0.4, Trail.SLASH, -20),
                    s("heavy_2", 14, 1.3F, 3.2, 0.4, 0.4, Trail.SLASH, 85),
                    s("heavy_3", 18, 1.8F, 3.4, -1, 0.5, Trail.SLAM, 0)),
                    dashHeavy, null, Weight.HEAVY, "special_slam", "special_slam");
            case FLANGED_MACE, WAR_AXE, THROWING_AXE -> new Plan(List.of(
                    s("axe_1", 11, 1.1F, 3.2, 0.3, 0.4, Trail.SLASH, -25),
                    s("axe_2", 11, 1.2F, 3.2, 0.3, 0.4, Trail.SLASH, 25),
                    s("axe_3", 14, 1.4F, 3.2, -1, 0.3, Trail.RING, 0)),
                    dashHeavy, null, Weight.HEAVY, kind == ForgedKind.FLANGED_MACE ? "special_slam" : "special_spin", "special_slam");
            case FLAIL -> new Plan(List.of(
                    s("axe_1", 12, 1.1F, 3.6, 0.0, 0.3, Trail.SLASH, -20),
                    s("heavy_2", 13, 1.3F, 3.6, 0.4, 0.3, Trail.SLASH, 85),
                    s("axe_3", 14, 1.4F, 3.6, -1, 0.2, Trail.RING, 0)),
                    dashHeavy, null, Weight.HEAVY, "special_spin", "special_spin");
            case DOUBLE_BLADE -> new Plan(List.of(
                    s("dual_1", 9, 0.9F, 3.0, -1, 0.3, Trail.RING, 0),
                    s("dual_2", 9, 0.9F, 3.0, -1, 0.3, Trail.RING, 0),
                    s("dual_3", 9, 1.1F, 3.2, 0.2, 0.4, Trail.SLASH, 0),
                    s("dual_4", 14, 1.4F, 3.4, -1, 0.3, Trail.RING, 0)),
                    dashSlash, null, Weight.MEDIUM, "special_spin", "special_spin");
            case CHAKRAM -> new Plan(List.of(
                    s("dagger_1", 7, 0.9F, 3.0, 0.3, 0.2, Trail.SLASH, -10),
                    s("dagger_2", 7, 0.9F, 3.0, 0.3, 0.2, Trail.SLASH, 10), spinFinish),
                    dashSlash, null, Weight.LIGHT, "special_slash", "special_slash");
            default -> new Plan(List.of(
                    s("sword_1", 9, 1.0F, 3.0, 0.3, 0.4, Trail.SLASH, -20),
                    s("sword_2", 9, 1.1F, 3.0, 0.3, 0.4, Trail.SLASH, 20), spinFinish),
                    dashSlash, null, Weight.MEDIUM, "special_slash", "special_slash");
        };
        boolean twoHanded = kind.twoHanded || kind == ForgedKind.KATANA || kind == ForgedKind.CLAWS || kind == ForgedKind.DOUBLE_BLADE;
        String pose = switch (kind) {
            case KATANA -> "katana";
            case GREATSWORD -> "greatsword";
            case DAGGER, STILETTO, THROWING_KNIFE, CHAKRAM -> "dagger";
            case CLAWS -> "claws";
            case PIKE, LANCE, FORGED_TRIDENT, HALBERD, GLAIVE, SCYTHE -> "spear";
            case WARHAMMER, ANCHOR, THUNDER_HAMMER -> "heavy";
            case FLANGED_MACE, WAR_AXE, THROWING_AXE, FLAIL -> "axe";
            case DOUBLE_BLADE -> "dual";
            default -> "sword";
        };
        return new Moveset(plan.combo(), plan.dash(), airSlam, plan.quickDraw(), plan.weight(), guards(kind), twoHanded, pose,
                anim(twoHanded ? "charge_two" : "charge_one"),
                (player, weapon, charged) -> WeaponSkills.use(player, charged ? WeaponSkills.CHARGED : WeaponSkills.HOLD),
                anim(plan.special()), anim(plan.charged()));
    }
}
