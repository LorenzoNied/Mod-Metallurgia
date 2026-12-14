package com.metallurgia.forging.legend;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.metallurgia.Metallurgia;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** What the world remembers of its masterworks: the names already given, and whether the one Sun King's Rapier was made. */
public final class LegendLedger extends SavedData {
    private static final Codec<LegendLedger> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.optionalFieldOf("sun_king", false).forGetter(ledger -> ledger.sunKing),
            Codec.INT.listOf().optionalFieldOf("names", List.of()).forGetter(ledger -> List.copyOf(ledger.names))
    ).apply(instance, LegendLedger::new));

    private static final SavedDataType<LegendLedger> TYPE = new SavedDataType<>(Identifier.fromNamespaceAndPath(Metallurgia.MODID, "legends"),
            LegendLedger::new, CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    private boolean sunKing;
    private final Set<Integer> names = new HashSet<>();

    private LegendLedger() {}

    private LegendLedger(boolean sunKing, List<Integer> names) {
        this.sunKing = sunKing;
        this.names.addAll(names);
    }

    public static LegendLedger get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    /** Takes a name for this world; false if one like it was already given. */
    public boolean claim(int name) {
        if (!names.add(name)) return false;
        setDirty();
        return true;
    }

    public boolean sunKingMade() {
        return sunKing;
    }

    public void setSunKingMade(boolean made) {
        sunKing = made;
        setDirty();
    }
}
