package com.metallurgia.display;

import net.minecraft.util.StringRepresentable;

/** Local bay positions relative to the center of the oak rack. */
public enum DisplayPart implements StringRepresentable {
    CENTER("center", 0), LEFT("left", -1), RIGHT("right", 1);
    private final String name;
    final int offset;

    DisplayPart(String name, int offset) {
        this.name = name;
        this.offset = offset;
    }

    @Override
    public String getSerializedName() { return name; }
}
