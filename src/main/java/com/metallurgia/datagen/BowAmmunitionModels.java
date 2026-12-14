package com.metallurgia.datagen;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Optional;

import com.google.gson.JsonParser;
import com.metallurgia.client.property.ForgedBowAmmo;
import com.metallurgia.forging.item.ArrowAppearance;
import com.metallurgia.metal.Metal;
import com.mojang.math.Transformation;

import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.renderer.item.EmptyModel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.RangeSelectItemModel;
import net.minecraft.resources.Identifier;

import org.joml.Vector3f;

/** Generates composited bow bodies and independently selected ammunition. */
final class BowAmmunitionModels {
    static ItemModel.Unbaked loaded(Metal bow, int stage) {
        String path="item/weapons/"+bow.id()+"/bow_pulling_"+stage;
        float dx;
        // The authored body model is the source of truth for its moving nock.
        try (var stream=BowAmmunitionModels.class.getResourceAsStream("/assets/metallurgia/models/"+path+".json")) {
            if (stream==null) throw new IllegalStateException("Missing bow model "+path);
            var model=JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject();
            dx=(model.getAsJsonArray("metallurgia:bow_nock_anchor").get(0).getAsFloat()-8)/16F;
        } catch (IOException e) { throw new IllegalStateException("Reading bow nock "+path,e); }
        var entries=new ArrayList<RangeSelectItemModel.Entry>();
        for (int code=1;code<=3;code++) {
            String name=code==1 ? "vanilla" : code==2 ? "tipped" : "spectral";
            entries.add(ItemModelUtils.override(ItemModelUtils.plainModel(Identifier.fromNamespaceAndPath("metallurgia","item/ammunition/"+name)),code));
        }
        for (Metal metal:Metal.values()) if (ArrowAppearance.hasModel(metal)) {
            entries.add(ItemModelUtils.override(ItemModelUtils.plainModel(Identifier.fromNamespaceAndPath("metallurgia","item/weapons/"+metal.id()+"/arrow_nocked")),ArrowAppearance.materialCode(metal)));
        }
        var shift=new Transformation(new Vector3f(dx,0,0),null,null,null);
        var ammunition=new RangeSelectItemModel.Unbaked(Optional.of(shift),new ForgedBowAmmo(),1F,entries,Optional.of(new EmptyModel.Unbaked()));
        return ItemModelUtils.composite(ItemModelUtils.plainModel(Identifier.fromNamespaceAndPath("metallurgia",path)),ammunition);
    }
    private BowAmmunitionModels() {}
}
