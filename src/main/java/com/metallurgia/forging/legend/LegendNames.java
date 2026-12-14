package com.metallurgia.forging.legend;

import java.util.ArrayList;
import java.util.List;

import com.metallurgia.Metallurgia;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.legend.LegendWords.Altitude;
import com.metallurgia.forging.legend.LegendWords.Gender;
import com.metallurgia.forging.legend.LegendWords.Region;
import com.metallurgia.forging.legend.LegendWords.Use;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.Level;

/**
 * Masterwork names, put together from {@link LegendWords}: the item, a title of the place where it was forged (biome, height,
 * Nether, End) and a two-line story that speaks of that title and of what the item is for. All of it is language keys, so
 * the name follows the language of whoever reads it. The world remembers the names given, so that one does not come twice.
 */
public final class LegendNames {
    /** How many times a name is drawn again if this world already has it. */
    private static final int TRIES = 40;
    /** A Jade Rapier masterwork has this chance of being the Sun King's (only one per world). */
    public static final float SUN_KING_CHANCE = 0.001F;
    public static final int SUN_KING_LINES = 6;
    public static final String SUN_KING_NAME = "legend.metallurgia.sun_king.name", SUN_KING_LINE = "legend.metallurgia.sun_king.";

    /** The words of one name. */
    public record Picks(int noun, int adjective, int line, int use) {}

    /** Names a masterwork after the place where it is being made. */
    public static void name(ItemStack stack, ForgedKind kind, ServerLevel level, BlockPos where, RandomSource random) {
        Region region = regionAt(level, where);
        Altitude altitude = level.dimension() == Level.OVERWORLD ? Altitude.of(where.getY()) : Altitude.SURFACE;
        LegendLedger ledger = LegendLedger.get(level);
        Picks picks = pick(kind, region, altitude, random);
        for (int i = 0; i < TRIES && !ledger.claim((kind + "" + region + altitude + picks.noun() + "," + picks.adjective()).hashCode()); i++) {
            picks = pick(kind, region, altitude, random);
        }
        write(stack, kind, region, altitude, picks);
    }

    public static Region regionAt(ServerLevel level, BlockPos where) {
        String biome = level.getBiome(where).unwrapKey().map(key -> key.identifier().getPath()).orElse("plains");
        return Region.of(level.dimension() == Level.NETHER ? "nether" : level.dimension() == Level.END ? "end" : "overworld", biome);
    }

    private static Picks pick(ForgedKind kind, Region region, Altitude altitude, RandomSource random) {
        return new Picks(random.nextInt(region.nouns.length), random.nextInt(adjectives(region, altitude).length),
                random.nextInt(region.lines.length), random.nextInt(Use.of(kind).lines.length));
    }

    /** Away from the surface the height gives the adjective; on it, the place. */
    private static String[][] adjectives(Region region, Altitude altitude) {
        return altitude.adjectives.length > 0 ? altitude.adjectives : region.adjectives;
    }

    /** Writes the name and the story on the item. */
    public static void write(ItemStack stack, ForgedKind kind, Region region, Altitude altitude, Picks picks) {
        Gender noun = Gender.ofNoun(region.nouns[picks.noun()][0]);
        Gender item = LegendWords.name(kind).gender();
        String adjectiveKey = altitude.adjectives.length > 0 ? "adj." + altitude.key() : "adj." + region.key();
        Component epithet = Component.translatable("legend.metallurgia.epithet",
                Component.translatable("legend.metallurgia.noun." + region.key() + "." + picks.noun()),
                Component.translatable("legend.metallurgia." + adjectiveKey + "." + picks.adjective(), Component.literal(noun.ending), Component.literal(noun.plural)));
        stack.set(DataComponents.CUSTOM_NAME, Component.translatable("legend.metallurgia.name", Component.translatable(LegendWords.kindKey(kind)), epithet)
                .withStyle(style -> style.withColor(ChatFormatting.GOLD).withItalic(false)));
        stack.set(DataComponents.LORE, new ItemLore(List.of(
                line(LegendWords.storyKey("line." + region.key(), region.lines, picks.line()), item, epithet),
                line(LegendWords.storyKey("use." + Use.of(kind).key(), Use.of(kind).lines, picks.use()), item, epithet))));
    }

    private static Component line(String key, Gender item, Component epithet) {
        return Component.translatable(key, Component.literal(item.ending), Component.literal(item.plural), epithet, Component.literal(item.isPlural() ? "them" : "it"), Component.literal(item.pronoun))
                .withStyle(style -> style.withColor(ChatFormatting.DARK_PURPLE).withItalic(true));
    }

    // ---- the Sun King's Rapier ----

    /** With this roll (0..1) a Jade Rapier masterwork may become the Sun King's, if this world has not had it yet. */
    public static boolean sunKing(ItemStack stack, ForgedKind kind, ServerLevel level, float roll) {
        if (kind != ForgedKind.RAPIER || stack.get(ModDataComponents.CAST_METAL.get()) != Metal.JADE || roll >= SUN_KING_CHANCE) return false;
        LegendLedger ledger = LegendLedger.get(level);
        if (ledger.sunKingMade()) return false;
        ledger.setSunKingMade(true);
        makeSunKing(stack);
        return true;
    }

    /** The name, the verses and the look of the Sun King's Rapier. */
    public static void makeSunKing(ItemStack stack) {
        stack.set(ModDataComponents.SUN_KING.get(), true);
        stack.set(DataComponents.CUSTOM_NAME, Component.translatable(SUN_KING_NAME).withStyle(style -> style.withColor(ChatFormatting.GOLD).withItalic(false)));
        List<Component> verses = new ArrayList<>();
        for (int i = 0; i < SUN_KING_LINES; i++) verses.add(Component.translatable(SUN_KING_LINE + i).withStyle(style -> style.withColor(ChatFormatting.GOLD).withItalic(true)));
        stack.set(DataComponents.LORE, new ItemLore(verses));
        stack.set(DataComponents.TOOLTIP_STYLE, Identifier.fromNamespaceAndPath(Metallurgia.MODID, "sun_king"));
    }

    private LegendNames() {}
}
