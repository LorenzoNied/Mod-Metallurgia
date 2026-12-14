package com.metallurgia.datagen;

import java.util.ArrayList;
import java.util.Optional;
import com.metallurgia.client.property.ForgedCrossbowAmmo;
import com.metallurgia.forging.item.ArrowAppearance;
import com.metallurgia.metal.Metal;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.renderer.item.*;
import net.minecraft.resources.Identifier;

/** Same persistent ammunition overlay as the authored JSON selector. */
final class CrossbowAmmunitionModels {
    static ItemModel.Unbaked loaded(Metal material) {
        var entries=new ArrayList<RangeSelectItemModel.Entry>();
        for(int code=1;code<=3;code++) {
            String name=code==1?"vanilla":code==2?"tipped":"spectral";
            entries.add(ItemModelUtils.override(ItemModelUtils.plainModel(Identifier.fromNamespaceAndPath("metallurgia","item/ammunition/crossbow_"+name)),code));
        }
        for(Metal metal:Metal.values()) if(ArrowAppearance.hasModel(metal)) {
            entries.add(ItemModelUtils.override(ItemModelUtils.plainModel(Identifier.fromNamespaceAndPath("metallurgia","item/weapons/"+metal.id()+"/arrow_crossbow")),ArrowAppearance.materialCode(metal)));
        }
        var ammunition=new RangeSelectItemModel.Unbaked(Optional.empty(),new ForgedCrossbowAmmo(),1F,entries,Optional.of(new EmptyModel.Unbaked()));
        return ItemModelUtils.composite(ItemModelUtils.plainModel(Identifier.fromNamespaceAndPath("metallurgia","item/weapons/"+material.id()+"/crossbow_arrow")),ammunition);
    }
    private CrossbowAmmunitionModels() {}
}
