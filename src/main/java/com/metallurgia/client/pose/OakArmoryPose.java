package com.metallurgia.client.pose;

import java.util.List;

import org.joml.Matrix4f;

/** A full block per bay, with a real shelf under the item. */
public final class OakArmoryPose {
    private OakArmoryPose() {}

    public static DisplayItemPose.Layout arrange(DisplayItemPose.Profile[] profiles) {
        var items = new DisplayItemPose.Placement[profiles.length];
        float[] centers = {-.5f, .5f, 1.5f, .5f};
        for (int i = 0; i < centers.length; i++) {
            var p = profiles[i];
            if (p == null) continue;
            var rotation = new Matrix4f().rotationY((float)Math.PI).rotateZ((float)Math.toRadians(p.upright())).scale(p.scale());
            // A fourth item from an older save is visible on the forward lip until retrieved.
            if (i == 3) rotation.rotateZ((float)Math.toRadians(24));
            var b = DisplayItemPose.transform(p.bounds(), rotation);
            var matrix = new Matrix4f().translation(centers[i]-(float)b.getCenter().x,
                    3.08f/16-(float)b.minY, (i == 3 ? .505f : .736f)-(float)b.maxZ).mul(rotation);
            items[i] = new DisplayItemPose.Placement(matrix, DisplayItemPose.transform(p.bounds(), matrix));
        }
        return new DisplayItemPose.Layout(items, centers, List.of(), null);
    }
}
