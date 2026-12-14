package com.metallurgia.display;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The kinds of display blocks. Shapes are for a block facing north (front towards -z); the block
 * rotates them for the other directions.
 */
public enum DisplayType {
    /** On a wall, one weapon or tool hanging like a trophy. Sneak-click turns it. */
    WALL_MOUNT("wall_mount", 1, true, Block.box(2, 3, 14, 14, 13, 16)),
    /** On a wall, a round wooden plaque for a shield. */
    SHIELD_MOUNT("shield_mount", 1, false, Block.box(1, 1, 14, 15, 15, 16)),
    /** Low wooden stand with two weapons lying across, one above the other (like a katana stand). */
    KATANA_RACK("katana_rack", 2, false, Shapes.or(Block.box(1, 0, 4, 15, 2, 12), Block.box(2, 2, 6, 4, 12, 10), Block.box(12, 2, 6, 14, 12, 10))),
    /** Glass case on a stone base; the item floats inside, slowly turning. */
    DISPLAY_CASE("display_case", 1, false, Block.box(1, 0, 1, 15, 15, 15)),
    /** A sword standing in a stone, point down. Sneak-click turns it. */
    PEDESTAL("pedestal", 1, true, Block.box(2, 0, 2, 14, 8, 14)),
    /** A rack with four weapons standing side by side. */
    ARMORY_RACK("armory_rack", 4, false, Shapes.or(Block.box(0, 0, 4, 16, 2, 16), Block.box(0, 0, 13, 16, 16, 16))),
    /** A wooden shelf with two boards; ingots of any metal are stacked on them, 8 per board (2 layers of 4). */
    INGOT_SHELF("ingot_shelf", 16, false, Shapes.or(Block.box(0, 0, 0, 16, 1, 16), Block.box(0, 8, 0, 16, 9, 16), Block.box(0, 15, 0, 16, 16, 16),
            Block.box(0, 0, 0, 1, 16, 16), Block.box(15, 0, 0, 16, 16, 16), Block.box(0, 0, 15, 16, 16, 16))),
    /** A low glass showcase with the item resting face-up on a velvet cushion. */
    HORIZONTAL_CASE("horizontal_display_case", 1, false, Block.box(0, 0, 0, 16, 11.7, 16));

    public final String id;
    public final int slots;
    public final boolean rotatable;
    public final VoxelShape northShape;

    DisplayType(String id, int slots, boolean rotatable, VoxelShape northShape) {
        this.id = id;
        this.slots = slots;
        this.rotatable = rotatable;
        this.northShape = northShape;
    }

    /** Wooden kinds come in oak, spruce and dark oak; the case and the pedestal are stone. */
    public boolean wooden() {
        return this == WALL_MOUNT || this == SHIELD_MOUNT || this == KATANA_RACK || this == ARMORY_RACK || this == INGOT_SHELF;
    }

    /** The ingot shelf fills like a pile: the next ingot goes on top, and the empty hand takes the top one. */
    public boolean stacking() {
        return this == INGOT_SHELF;
    }

    /** Hung on the side of a block (wall mount, shield mount). */
    public boolean onWall() {
        return this == WALL_MOUNT || this == SHIELD_MOUNT;
    }

    /**
     * Which slot a click at this spot of the block means (x, y, z from 0 to 1, already turned so
     * the front is -z): katana rack lower/upper by height, armory rack by left-to-right position.
     */
    public int slotAt(double x, double y) {
        return switch (this) {
            case KATANA_RACK -> y < 0.45 ? 0 : 1;
            case ARMORY_RACK -> Math.max(0, Math.min(3, (int) (x * 4)));
            default -> 0;
        };
    }
}
