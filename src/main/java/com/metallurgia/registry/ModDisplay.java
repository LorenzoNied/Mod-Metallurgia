package com.metallurgia.registry;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.metallurgia.display.DisplayBlock;
import com.metallurgia.display.DisplayType;
import com.metallurgia.platform.DeferredBlock;
import com.metallurgia.platform.DeferredItem;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

/**
 * Display blocks: wall mounts and katana racks in oak, spruce and dark oak, armory racks in oak; a glass
 * display case and a stone pedestal. All share one block entity (DisplayBlockEntity).
 */
public final class ModDisplay {
    /** A material: name, planks and log (for recipes and model textures). */
    public record Material(String id, String portuguese, String english, Item planks, Item log, String planksTexture, String logTexture) {}

    public static final List<Material> WOODS = List.of(
            new Material("oak", "Carvalho", "Oak", Items.OAK_PLANKS, Items.OAK_LOG, "oak_planks", "oak_log"),
            new Material("spruce", "Abeto", "Spruce", Items.SPRUCE_PLANKS, Items.SPRUCE_LOG, "spruce_planks", "spruce_log"),
            new Material("dark_oak", "Carvalho Escuro", "Dark Oak", Items.DARK_OAK_PLANKS, Items.DARK_OAK_LOG, "dark_oak_planks", "dark_oak_log"));

    /** Every display block, keyed by registry name ("oak_wall_mount", "display_case"...). */
    public static final Map<String, DeferredBlock<DisplayBlock>> BLOCKS = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<BlockItem>> ITEMS = new LinkedHashMap<>();
    /** Which type and wood (null for stone) each block is. */
    public static final Map<String, DisplayType> TYPES = new LinkedHashMap<>();
    public static final Map<String, Material> MATERIALS = new LinkedHashMap<>();

    static void registerBlocks() {
        for (DisplayType type : DisplayType.values()) {
            if (type.wooden()) {
                for (Material wood : WOODS) {
                    if (type != DisplayType.ARMORY_RACK || wood.id().equals("oak")) add(wood.id() + "_" + type.id, type, wood); // the armory rack is oak only
                }
            } else {
                add(type == DisplayType.PEDESTAL ? "stone_pedestal" : type.id, type, null);
            }
        }
    }

    private static void add(String name, DisplayType type, Material wood) {
        BLOCKS.put(name, ModBlocks.BLOCKS.registerBlock(name, p -> new DisplayBlock(p, type, name.equals("oak_armory_rack")), () -> {
            BlockBehaviour.Properties p = BlockBehaviour.Properties.of().noOcclusion();
            if (wood != null) return p.mapColor(MapColor.WOOD).strength(2.0F).sound(BlockSoundSets.WOOD).ignitedByLava();
            if (type == DisplayType.DISPLAY_CASE || type == DisplayType.HORIZONTAL_CASE) return p.mapColor(MapColor.STONE).strength(1.5F).sound(BlockSoundSets.GLASS);
            return p.mapColor(MapColor.STONE).strength(2.0F, 6.0F).sound(BlockSoundSets.STONE).requiresCorrectToolForDrops();
        }));
        TYPES.put(name, type);
        if (wood != null) MATERIALS.put(name, wood);
    }

    static void registerItems() {
        BLOCKS.forEach((name, block) -> ITEMS.put(name, ModItems.ITEMS.registerSimpleBlockItem(block)));
    }

    public static Block[] allBlocks() {
        List<Block> blocks = new ArrayList<>();
        BLOCKS.values().forEach(b -> blocks.add(b.get()));
        return blocks.toArray(new Block[0]);
    }

    private ModDisplay() {}
}
