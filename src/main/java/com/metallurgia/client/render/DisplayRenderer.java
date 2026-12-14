package com.metallurgia.client.render;

import java.util.List;
import java.util.Set;

import com.metallurgia.client.mesh.DisplayCaseGeometry;
import com.metallurgia.client.mesh.ForgeDraw;
import com.metallurgia.client.mesh.HorizontalCaseGeometry;
import com.metallurgia.client.pose.DisplayItemPose;
import com.metallurgia.client.pose.KatanaRackContact;
import com.metallurgia.client.pose.OakArmoryPose;
import com.metallurgia.display.DisplayBlock;
import com.metallurgia.display.DisplayBlockEntity;
import com.metallurgia.display.DisplayType;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.item.ForgedBowItem;
import com.metallurgia.forging.item.ForgedCrossbowItem;
import com.metallurgia.forging.item.ForgedItem;
import com.metallurgia.registry.ModDisplay;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.*;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

/**
 * Draws the items on display blocks. Positions are worked out for a block facing north (front
 * towards -z) and then turned with the block. Authored weapons use their measured hand scale
 * and actual model bounds; other exhibits retain their original display poses.
 */
public class DisplayRenderer implements BlockEntityRenderer<DisplayBlockEntity, DisplayRenderer.State> {
    private final ItemModelResolver itemModelResolver;
    private final ItemStackRenderState heldReference=new ItemStackRenderState();

    public static class State extends BlockEntityRenderState {
        final ItemStackRenderState[] items = new ItemStackRenderState[DisplayBlockEntity.MAX_SLOTS];
        final boolean[] has = new boolean[DisplayBlockEntity.MAX_SLOTS];
        DisplayType type = DisplayType.WALL_MOUNT;
        Direction facing = Direction.NORTH;
        final DisplayItemPose.Profile[] profiles=new DisplayItemPose.Profile[DisplayBlockEntity.MAX_SLOTS];
        DisplayItemPose.Layout layout;
        List<DisplayCaseGeometry.Part> cabinet=List.of();
        Identifier wood=Identifier.withDefaultNamespace("textures/block/oak_planks.png");
        int rotation;
        int slots;
        boolean wideOak, horizontal;
        float time;

        State() {
            for (int i = 0; i < items.length; i++) items[i] = new ItemStackRenderState();
        }
    }

    public DisplayRenderer(BlockEntityRendererProvider.Context context) {
        this.itemModelResolver = context.itemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(DisplayBlockEntity display, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(display, state, partialTicks, cameraPosition, breakProgress);
        state.type = display.type();
        state.wideOak = display.getBlockState().getBlock() instanceof DisplayBlock block && block.wideOak();
        state.horizontal = state.type == DisplayType.HORIZONTAL_CASE;
        state.slots = state.wideOak ? (display.item(3).isEmpty() ? 3 : 4) : state.type.slots;
        boolean linked = !state.wideOak || display.getBlockState().getValue(DisplayBlock.LINKED);
        state.facing = display.getBlockState().hasProperty(DisplayBlock.FACING) ? display.getBlockState().getValue(DisplayBlock.FACING) : Direction.NORTH;
        state.rotation = display.rotation();
        state.time = display.getLevel() == null ? 0 : (display.getLevel().getGameTime() + partialTicks);
        for (int i = 0; i < DisplayBlockEntity.MAX_SLOTS; i++) {
            state.has[i] = i < state.slots && (linked || i == 1 || i == 3) && !display.item(i).isEmpty();
            state.profiles[i]=null;
            if (state.has[i]) {
                ItemStack stack=display.item(i);
                boolean fit=!state.type.stacking()&&(state.wideOak || state.horizontal || fitted(stack));
                itemModelResolver.updateForTopItem(state.items[i],stack,fit||state.type.stacking()?ItemDisplayContext.NONE:ItemDisplayContext.FIXED,display.getLevel(),null,i);
                if(fit) {
                    itemModelResolver.updateForTopItem(heldReference,stack,ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,display.getLevel(),null,i);
                    boolean authored=stack.getItem() instanceof ForgedItem||stack.getItem() instanceof ForgedBowItem||stack.getItem() instanceof ForgedCrossbowItem;
                    float upright=authored||stack.getItem() instanceof ShieldItem||stack.getItem() instanceof TridentItem?0:-45;
                    state.profiles[i]=DisplayItemPose.measure(state.items[i],heldReference,upright,pointDown(stack));
                    if(state.profiles[i]==null)itemModelResolver.updateForTopItem(state.items[i],stack,ItemDisplayContext.FIXED,display.getLevel(),null,i);
                }
            }
        }
        if (state.horizontal) {
            var fit=HorizontalCaseGeometry.fit(state.profiles[0]);
            var placements=new DisplayItemPose.Placement[DisplayBlockEntity.MAX_SLOTS];
            placements[0]=fit.item();
            state.layout=new DisplayItemPose.Layout(placements,new float[]{.5f},List.of(),null);
            state.cabinet=HorizontalCaseGeometry.build(fit);
        } else {
            state.layout=state.wideOak ? OakArmoryPose.arrange(state.profiles) : DisplayItemPose.arrange(state.type,state.profiles,state.rotation,state.time);
            if(state.type==DisplayType.KATANA_RACK)state.layout=KatanaRackContact.adjust(state.layout,state.profiles,display::item);
            state.cabinet=state.layout.enclosure()==null?List.of():DisplayCaseGeometry.build(state.layout.enclosure());
        }
        var wood=ModDisplay.MATERIALS.get(BuiltInRegistries.BLOCK.getKey(display.getBlockState().getBlock()).getPath());
        state.wood=wood!=null&&state.type==DisplayType.KATANA_RACK?Identifier.fromNamespaceAndPath("metallurgia","textures/block/display_v70/"+(wood.id().equals("spruce")?"iron":"brass")+".png"):
            wood!=null&&!state.type.stacking()?Identifier.fromNamespaceAndPath("metallurgia","textures/block/display_v70/"+wood.id()+"_planks.png"):
            Identifier.withDefaultNamespace("textures/block/"+(wood==null?"oak_planks":wood.planksTexture())+".png");
    }

    @Override
    public boolean shouldRenderOffScreen(){return true;}

    private static boolean fitted(ItemStack stack) {
        if(stack.getItem() instanceof ForgedItem forged)return forged.kind().category==ForgedKind.Category.WEAPON
            ||forged.kind().category==ForgedKind.Category.TOOL||forged.kind()==ForgedKind.SHIELD||forged.kind()==ForgedKind.SCEPTER;
        return stack.getItem() instanceof BowItem||stack.getItem() instanceof CrossbowItem||stack.getItem() instanceof ShieldItem
            ||stack.getItem() instanceof TridentItem||stack.has(DataComponents.KINETIC_WEAPON)||stack.is(ItemTags.SWORDS);
    }
    private static boolean pointDown(ItemStack stack) {
        if(stack.getItem() instanceof ForgedItem forged)return Set.of("longsword","katana","rapier","greatsword","dagger","stiletto","pike","glaive","cleaver","trident","lance","double_blade").contains(forged.kind().id);
        return stack.is(ItemTags.SWORDS)||stack.getItem() instanceof TridentItem||stack.has(DataComponents.KINETIC_WEAPON);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        pose.pushPose();
        pose.translate(.5,0,.5);pose.rotateDegrees(Axis.YP,180-state.facing.toYRot());pose.translate(-.5,0,-.5);
        if(state.layout!=null&&!state.layout.supports().isEmpty()) {
            var boxes=state.layout.supports();int light=state.lightCoords;
            collector.submitCustomGeometry(pose,RenderTypes.entitySolid(state.wood),(p,b)->{
                for(var box:boxes)support(p,b,box,light);
            });
        }
        if(!state.cabinet.isEmpty()) {
            var cabinet=state.cabinet;int light=state.lightCoords;
            for(String material:DisplayCaseGeometry.MATERIALS) {
                var texture=Identifier.fromNamespaceAndPath("metallurgia",state.horizontal&&material.equals("velvet") ? "textures/block/display_v71/velvet_wine.png" : "textures/block/display_v70/"+material+".png");
                collector.submitCustomGeometry(pose,material.equals("glass")?RenderTypes.entityTranslucent(texture):RenderTypes.entitySolid(texture),(p,b)->{
                    for(var part:cabinet)if(part.material().equals(material)) {
                        var box=part.box();
                        // A continuous glass pane has no internal tile faces or painted seams.
                        if(material.equals("glass"))ForgeDraw.box(p,b,box.x0(),box.y0(),box.z0(),box.x1(),box.y1(),box.z1(),0xFFFFFFFF,light,0);
                        else support(p,b,box,light);
                    }
                });
            }
        }
        pose.popPose();
        for (int i = 0; i < state.slots; i++) {
            if (!state.has[i]) continue;
            pose.pushPose();
            pose.translate(0.5, 0, 0.5);
            pose.rotateDegrees(Axis.YP, 180 - state.facing.toYRot()); // turn the north layout with the block
            pose.translate(-0.5, 0, -0.5);
            var fitted=state.layout==null?null:state.layout.items()[i];
            if(fitted!=null)pose.mulPose(fitted.matrix());
            else place(state,i,pose);
            state.items[i].submit(pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            pose.popPose();
        }
    }

    /** Tile long support rails in block-sized sections so the original wood keeps its pixel density. */
    private static void support(PoseStack.Pose pose,VertexConsumer vertices,DisplayItemPose.Box box,int light) {
        for(int x=(int)Math.floor(box.x0());x<Math.ceil(box.x1());x++)
            for(int y=(int)Math.floor(box.y0());y<Math.ceil(box.y1());y++)
                for(int z=(int)Math.floor(box.z0());z<Math.ceil(box.z1());z++) {
                    var section=pose.copy();section.translate(x,y,z);
                    ForgeDraw.box(section,vertices,Math.max(0,box.x0()-x),Math.max(0,box.y0()-y),Math.max(0,box.z0()-z),
                        Math.min(1,box.x1()-x),Math.min(1,box.y1()-y),Math.min(1,box.z1()-z),0xFFFFFFFF,light,0);
                }
    }

    /** Moves and turns the pose to where item number i sits on this kind of block. */
    private static void place(State state, int i, PoseStack pose) {
        switch (state.type) {
            case WALL_MOUNT -> { // flat against the plaque, blade pointing down, turned in 45° steps
                pose.translate(0.5, 0.5, 0.86);
                pose.rotateDegrees(Axis.ZP, 135 + 45 * state.rotation);
                pose.scale(0.75F, 0.75F, 0.75F);
            }
            case SHIELD_MOUNT -> { // a shield hanging flat on the wall plaque, a bit bigger
                pose.translate(0.5, 0.5, 0.82);
                pose.scale(1.1F, 1.1F, 1.1F);
            }
            case KATANA_RACK -> { // lying across the two posts, lower and upper
                pose.translate(0.5, i == 0 ? 0.38 : 0.66, 0.5);
                pose.rotateDegrees(Axis.ZP, 45);
                pose.scale(0.95F, 0.95F, 0.95F);
            }
            case DISPLAY_CASE -> { // floating in the middle, slowly turning and bobbing
                pose.translate(0.5, 0.55 + Math.sin(state.time / 20.0) * 0.03, 0.5);
                pose.rotateDegrees(Axis.YP, state.time * 1.5F);
                pose.scale(0.6F, 0.6F, 0.6F);
            }
            case HORIZONTAL_CASE -> {
                pose.translate(.5, .295, .5);
                pose.rotateDegrees(Axis.XP, 90);
                pose.rotateDegrees(Axis.ZP, 90);
                pose.rotateDegrees(Axis.YP, 180);
                pose.scale(.72f,.72f,.72f);
            }
            case PEDESTAL -> { // standing in the stone, point down
                pose.translate(0.5, 0.95, 0.5);
                pose.rotateDegrees(Axis.YP, 45 * state.rotation);
                pose.rotateDegrees(Axis.ZP, 135);
                pose.scale(0.9F, 0.9F, 0.9F);
            }
            case ARMORY_RACK -> { // four standing side by side against the back board
                pose.translate(state.layout==null?0.125+0.25*i:state.layout.centers()[i], 0.55, state.wideOak && i==3 ? .38 : .72);
                pose.rotateDegrees(Axis.ZP, -45);
                pose.scale(0.62F, 0.62F, 0.62F);
            }
            case INGOT_SHELF -> { // lying on the boards: 8 per board, 2 layers of 4 (2 across, 2 deep, back row first), a little askew
                int board = i / 8, layer = (i % 8) / 4, column = i % 2, row = (i % 4) / 2;
                pose.translate((column == 0 ? 4.75 : 11.25) / 16, (board * 8 + 1 + 1.25 + 2.5 * layer) / 16, (row == 0 ? 10.5 : 5.0) / 16); // back row first
                pose.rotateDegrees(Axis.YP, ((i * 7) % 5 - 2) * 2.0F);
                pose.scale(0.5F, 0.5F, 0.5F);
                pose.translate(0, 1.0 / 16, 0); // the item renderer centers the model on (8, 8, 8); the 3D ingot sits at y = 7
            }
        }
    }
}
