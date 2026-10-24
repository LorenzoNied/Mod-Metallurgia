package com.metallurgia.platform;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.metallurgia.Metallurgia;

import net.fabricmc.loader.api.FabricLoader;

/**
 * A small config system with the same API the mod used on NeoForge (Builder, comment, defineInRange,
 * define, defineList, get()). The values live in a JSON file in the config folder; each value has a
 * "_comment" next to it explaining it. Missing or invalid values are reset to the default and the file
 * is rewritten, so a new version of the mod adds its new options automatically.
 */
public final class ModConfigSpec {
    private final List<ConfigValue<?>> values;

    private ModConfigSpec(List<ConfigValue<?>> values) {
        this.values = values;
    }

    /** Reads config/&lt;fileName&gt; (creating it with the defaults the first time). */
    public void load(String fileName) {
        Path path = FabricLoader.getInstance().getConfigDir().resolve(fileName);
        JsonObject json = new JsonObject();
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path)) {
                json = JsonParser.parseReader(reader).getAsJsonObject();
            } catch (Exception e) {
                Metallurgia.LOGGER.warn("Could not read {}, using the defaults", path, e);
            }
        }
        JsonObject out = new JsonObject();
        for (ConfigValue<?> value : values) {
            value.read(json.get(value.name));
            if (!value.comment.isEmpty()) out.addProperty(value.name + "_comment", value.comment);
            out.add(value.name, value.write());
        }
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (Writer writer = Files.newBufferedWriter(path)) {
            gson.toJson(out, writer);
        } catch (Exception e) {
            Metallurgia.LOGGER.warn("Could not write {}", path, e);
        }
    }

    public static class Builder {
        private final List<ConfigValue<?>> values = new ArrayList<>();
        private String comment = "";

        public Builder comment(String... lines) {
            comment = String.join(" ", lines);
            return this;
        }

        private <V extends ConfigValue<?>> V add(V value) {
            values.add(value);
            comment = "";
            return value;
        }

        public IntValue defineInRange(String name, int def, int min, int max) {
            return add(new IntValue(name, comment, def, min, max));
        }

        public DoubleValue defineInRange(String name, double def, double min, double max) {
            return add(new DoubleValue(name, comment, def, min, max));
        }

        public BooleanValue define(String name, boolean def) {
            return add(new BooleanValue(name, comment, def));
        }

        public <T> ConfigValue<List<? extends T>> defineList(String name, List<? extends T> def, Supplier<T> newElement,
                                                           Predicate<Object> validator) {
            return add(new ListValue<>(name, comment, def, validator));
        }

        public ModConfigSpec build() {
            return new ModConfigSpec(List.copyOf(values));
        }
    }

    public abstract static class ConfigValue<T> implements Supplier<T> {
        final String name;
        final String comment;
        protected T value;

        ConfigValue(String name, String comment, T def) {
            this.name = name;
            this.comment = comment;
            this.value = def;
        }

        @Override
        public T get() {
            return value;
        }

        public void set(T value) {
            this.value = value;
        }

        abstract void read(JsonElement json);

        abstract JsonElement write();
    }

    public static class IntValue extends ConfigValue<Integer> {
        private final int min, max;

        IntValue(String name, String comment, int def, int min, int max) {
            super(name, comment, def);
            this.min = min;
            this.max = max;
        }

        public int getAsInt() {
            return value;
        }

        @Override
        void read(JsonElement json) {
            if (json != null && json.isJsonPrimitive() && json.getAsJsonPrimitive().isNumber()) {
                value = Math.max(min, Math.min(max, json.getAsInt()));
            }
        }

        @Override
        JsonElement write() {
            return new JsonPrimitive(value);
        }
    }

    public static class DoubleValue extends ConfigValue<Double> {
        private final double min, max;

        DoubleValue(String name, String comment, double def, double min, double max) {
            super(name, comment, def);
            this.min = min;
            this.max = max;
        }

        public double getAsDouble() {
            return value;
        }

        @Override
        void read(JsonElement json) {
            if (json != null && json.isJsonPrimitive() && json.getAsJsonPrimitive().isNumber()) {
                value = Math.max(min, Math.min(max, json.getAsDouble()));
            }
        }

        @Override
        JsonElement write() {
            return new JsonPrimitive(value);
        }
    }

    public static class BooleanValue extends ConfigValue<Boolean> {
        BooleanValue(String name, String comment, boolean def) {
            super(name, comment, def);
        }

        public boolean getAsBoolean() {
            return value;
        }

        @Override
        void read(JsonElement json) {
            if (json != null && json.isJsonPrimitive() && json.getAsJsonPrimitive().isBoolean()) value = json.getAsBoolean();
        }

        @Override
        JsonElement write() {
            return new JsonPrimitive(value);
        }
    }

    private static class ListValue<T> extends ConfigValue<List<? extends T>> {
        private final List<? extends T> def;
        private final Predicate<Object> validator;

        ListValue(String name, String comment, List<? extends T> def, Predicate<Object> validator) {
            super(name, comment, def);
            this.def = def;
            this.validator = validator;
        }

        @Override
        @SuppressWarnings("unchecked")
        void read(JsonElement json) {
            if (json == null || !json.isJsonArray() || json.getAsJsonArray().size() != def.size()) return;
            List<T> list = new ArrayList<>();
            boolean integers = !def.isEmpty() && def.getFirst() instanceof Integer;
            for (JsonElement e : json.getAsJsonArray()) {
                if (!e.isJsonPrimitive() || !e.getAsJsonPrimitive().isNumber()) return;
                Object v = integers ? (Object) e.getAsInt() : (Object) e.getAsDouble();
                if (!validator.test(v)) return;
                list.add((T) v);
            }
            value = List.copyOf(list);
        }

        @Override
        JsonElement write() {
            JsonArray array = new JsonArray();
            for (T v : value) array.add(new JsonPrimitive((Number) v));
            return array;
        }
    }

    /** Unused marker kept for source compatibility. */
    static final Map<String, Object> NONE = new LinkedHashMap<>();
}
