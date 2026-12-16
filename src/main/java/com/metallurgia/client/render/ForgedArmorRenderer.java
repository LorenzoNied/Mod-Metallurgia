package com.metallurgia.client.render;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.metallurgia.Metallurgia;
import com.metallurgia.accessory.Accessories;
import com.metallurgia.client.mesh.ArmorSkinCoverage;
import com.metallurgia.client.mesh.HairTipMesh;
import com.metallurgia.client.mesh.PixelUvMapper;
import com.metallurgia.client.mesh.WingPanelMesh;
import com.metallurgia.client.pose.CosmeticFitPose;
import com.metallurgia.client.pose.FlexibleWingPose;
import com.metallurgia.client.pose.FusionWingPose;
import com.metallurgia.client.pose.MotionAnimator;
import com.metallurgia.client.pose.VoidRearSkirtPose;
import com.metallurgia.client.property.ForgedVisualCycle;
import com.metallurgia.forging.ForgedKind;
import com.metallurgia.forging.item.ForgedItem;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModDataComponents;
import com.metallurgia.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;

import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.Rotations;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Client appearance only: layered voxel armor, mail and fantasy equipment with animated highlights. */
public final class ForgedArmorRenderer implements ArmorRenderer {
    private record Motion(String axis, float amplitude, float speed, float phase) { }
    private record Plate(String slot, String part, String name, float[] from, float[] to,
                         String material, float[] origin, float[] rotation, int u, int v, Motion motion, float inflate, boolean mirror, boolean uvFloor, float uvDensity, float[][] uvFaces, boolean tapered, boolean taperMin,int[] glowUv,float[][] glowFaces,int wingSide,int wingSegment,float[][] panel) { }
    private record Design(List<Plate> plates, Map<String, List<Plate>> variants,
                          int width, int height, float uvScale, int frames, int ticksPerFrame, boolean uvAbsolute,int glowWidth,int glowHeight,boolean compactGlow,String texture,String framePrefix,String cosmeticCategory,Set<String> dyeMaterials,Map<Integer,float[][]> wingJoints,String sourceMetal) { }
    private final EquipmentLayerRenderer equipment;
    /*
     * Fabric makes one renderer per armor item (15 of them), so the designs are kept here, shared by all, and each
     * one is read only the first time its metal is drawn (a design is ~1 MB of JSON; reading all 56 for each of the
     * 15 renderers froze the game for seconds on every resource reload). Emptied on resource reload.
     */
    private static final Map<Metal, Optional<Design>> designs = new EnumMap<>(Metal.class);
    private static final Map<Metal, Identifier[]> frames = new EnumMap<>(Metal.class);
    private static final Map<Metal,Map<String,String[]>> keys=new EnumMap<>(Metal.class);
    private static final Map<String,CachedLayers> layers=new HashMap<>();


    public ForgedArmorRenderer(EntityRendererProvider.Context context) {
        equipment = context.getEquipmentRenderer();
        ArmorSkinCoverage.ensureLoaded(context.getResourceManager());
        CosmeticFitPose.ensureLoaded(context.getResourceManager());
        // Fabric rebuilds the renderers on resource reload: the designs are read again, when first drawn.
        clearDesigns();
    }

    private static void clearDesigns() {
        designs.clear();
        frames.clear();
        keys.clear();
        layers.clear();
    }

    /** A metal's armor design, read the first time it is needed (null: none, the default equipment model is drawn). */
    private static Design design(Metal metal) {
        var known = designs.get(metal);
        if (known != null) return known.orElse(null);
        Design design = null;
        if (metal.hasFluid() || metal.isGem()) {
            try {
                design = read(Minecraft.getInstance().getResourceManager(), metal);
                keys.put(metal, new HashMap<>());
                Identifier[] images = new Identifier[design.frames()];
                for (int i = 0; i < images.length; i++) images[i] = id("textures/entity/armor_fx_v4/" + metal.id() + "/" + i + ".png");
                frames.put(metal, images);
            } catch (IOException | RuntimeException error) {
                Metallurgia.LOGGER.warn("Could not load armor appearance for {}; using its default equipment model", metal.id(), error);
            }
        }
        designs.put(metal, Optional.ofNullable(design)); // a missing design is not looked for again until the next reload
        return design;
    }

    public static void register() {
        Metallurgia.LOGGER.info("ARMOR_VISUAL_REVISION prints-oni-wing-waist-v2");
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(id("armor_profiles"),new SimplePreparableReloadListener<Boolean>() {
            @Override protected Boolean prepare(ResourceManager resources,ProfilerFiller profiler){return true;}
            @Override protected void apply(Boolean prepared,ResourceManager resources,ProfilerFiller profiler){ArmorSkinCoverage.reload(resources);CosmeticFitPose.reload(resources);clearDesigns();}
        });
        ForgedVisualCycle.register();
        Item[] items = Arrays.stream(ForgedKind.values())
                .filter(kind -> kind.category == ForgedKind.Category.ARMOR)
                .map(kind -> ModItems.FORGED.get(kind).get()).toArray(Item[]::new);
        ArmorRenderer.register(ForgedArmorRenderer::new, items);
    }

    @Override
    public void render(PoseStack poses, SubmitNodeCollector collector, ItemStack stack,
                       HumanoidRenderState state, EquipmentSlot slot, int light,
                       HumanoidModel<HumanoidRenderState> contextModel) {
        var equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null || equippable.slot() != slot || equippable.assetId().isEmpty()) return;
        Metal metal = stack.get(ModDataComponents.CAST_METAL.get());
        if (metal == null) metal = Metal.IRON;
        boolean baby = state.isBaby && state.entityType != EntityTypes.ARMOR_STAND;
        var type = baby ? EquipmentClientInfo.LayerType.HUMANOID_BABY
                : slot == EquipmentSlot.LEGS ? EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS : EquipmentClientInfo.LayerType.HUMANOID;
        Design design = design(metal);
        if (design == null || !(stack.getItem() instanceof ForgedItem forged)) {
            equipment.renderLayers(type, equippable.assetId().orElseThrow(), contextModel, state,
                    stack, poses, collector, light, state.outlineColor);
            return;
        }
        ForgedKind kind = forged.kind();
        String variant = kind.isSamurai() ? kind.id : kind.isMail() ? "mail" : kind.isFantasy() ? kind.id : "plate";
        List<Plate> plates = design.variants().getOrDefault(variant, design.plates());
        var keyMap=keys.get(metal);String[] pair=keyMap.get(variant);
        if(pair==null){pair=new String[]{metal.id()+"/"+variant+"/false",metal.id()+"/"+variant+"/true"};keyMap.put(variant,pair);}
        String key=pair[baby?1:0];var cached=layers.get(key);
        if(cached==null){cached=new CachedLayers(design,plates,metal.id(),variant,baby);layers.put(key,cached);}
        equipment.renderLayers(type,cached.asset,cached.solid.get(slot),state,stack,poses,collector,light,state.outlineColor);
        cached.overlay(poses,collector,state,slot,light,frames.get(metal));
    }
    private static final class CachedLayers {
        final ArmorModelSet<HumanoidModel<HumanoidRenderState>> solid,shade,glow,dye;
        final int ticksPerFrame;final ResourceKey<EquipmentAsset> asset;final Identifier baseTexture;final RenderType shadeType,shadeLegs;
        final EnumSet<EquipmentSlot> solidSlots=EnumSet.noneOf(EquipmentSlot.class),dyeSlots=EnumSet.noneOf(EquipmentSlot.class);
        final EnumSet<EquipmentSlot> shadeSlots=EnumSet.noneOf(EquipmentSlot.class),glowSlots=EnumSet.noneOf(EquipmentSlot.class);
        CachedLayers(Design d,List<Plate> plates,String metal,String variant,boolean baby){
            ticksPerFrame=d.ticksPerFrame();
            var opaque=plates.stream().filter(p->!p.material().equals("visor_fade")&&!p.material().equals("crystal_glass")).toList();
            var translucent=plates.stream().filter(p->p.material().equals("visor_fade")||p.material().equals("crystal_glass")).toList();
            var emission=d.compactGlow()?opaque.stream().filter(p->p.material().equals("accent")).map(ForgedArmorRenderer::glowPlate).toList():opaque;
            var tinted=opaque.stream().filter(p->d.dyeMaterials().contains(p.material())).toList();
            var untinted=opaque.stream().filter(p->!d.dyeMaterials().contains(p.material())).toList();
            solid=bake(d,untinted,baby);dye=tinted.isEmpty()?null:bake(d,tinted,baby);
            for(var p:untinted)solidSlots.add(EquipmentSlot.valueOf(p.slot().toUpperCase(Locale.ROOT)));
            for(var p:tinted)dyeSlots.add(EquipmentSlot.valueOf(p.slot().toUpperCase(Locale.ROOT)));
            shade=translucent.isEmpty()?null:bake(d,translucent,baby);glow=emission.isEmpty()?null:d.compactGlow()?bake(glowDesign(d),emission,baby):solid;
            for(var p:translucent)shadeSlots.add(EquipmentSlot.valueOf(p.slot().toUpperCase(Locale.ROOT)));
            for(var p:emission)glowSlots.add(EquipmentSlot.valueOf(p.slot().toUpperCase(Locale.ROOT)));
            String material=variant.equals("mail")?"mail":"plate",layer=baby?"humanoid_baby":"humanoid";
            asset=ResourceKey.create(EquipmentAssets.ROOT_ID,id("armor_v4/"+metal+"/"+material));
            baseTexture=d.texture()==null?id("textures/entity/equipment/"+layer+"/armor_v4/"+metal+"/"+material+".png"):Identifier.parse(d.texture());
            shadeType=RenderTypes.entityTranslucent(baseTexture);shadeLegs=d.texture()==null?RenderTypes.entityTranslucent(id("textures/entity/equipment/humanoid_leggings/armor_v4/"+metal+"/"+material+".png")):shadeType;
        }
        void overlay(PoseStack pose,SubmitNodeCollector collector,HumanoidRenderState state,EquipmentSlot slot,int light,Identifier[] frames){
            overlay(pose,collector,state,slot,light,frames,0xFFFFFF);
        }
        void overlay(PoseStack pose,SubmitNodeCollector collector,HumanoidRenderState state,EquipmentSlot slot,int light,Identifier[] frames,int tint){
            if(dye!=null&&dyeSlots.contains(slot))collector.order(1).submitModel(dye.get(slot),state,pose,RenderTypes.armorCutoutNoCull(baseTexture),light,OverlayTexture.NO_OVERLAY,0xFF000000|tint,null,state.outlineColor);
            if(shade!=null&&shadeSlots.contains(slot))collector.order(3).submitModel(shade.get(slot),state,pose,slot==EquipmentSlot.LEGS?shadeLegs:shadeType,light,OverlayTexture.NO_OVERLAY,-1,null,state.outlineColor);
            if(glow!=null&&glowSlots.contains(slot)){int frame=Math.floorMod((int)Math.floor(state.ageInTicks/ticksPerFrame),frames.length);collector.order(5).submitModel(glow.get(slot),state,pose,RenderTypes.entityTranslucentEmissive(frames[frame]),15728880,OverlayTexture.NO_OVERLAY,-1,null,state.outlineColor);}
        }
    }
    private static Plate glowPlate(Plate p){return new Plate(p.slot(),p.part(),p.name(),p.from(),p.to(),p.material(),p.origin(),p.rotation(),p.glowUv()[0],p.glowUv()[1],p.motion(),p.inflate(),p.mirror(),p.uvFloor(),p.uvDensity(),p.glowFaces(),p.tapered(),p.taperMin(),p.glowUv(),p.glowFaces(),p.wingSide(),p.wingSegment(),p.panel());}
    private static Design glowDesign(Design d){return new Design(d.plates(),d.variants(),d.glowWidth(),d.glowHeight(),d.uvScale(),d.frames(),d.ticksPerFrame(),d.uvAbsolute(),d.glowWidth(),d.glowHeight(),true,d.texture(),d.framePrefix(),d.cosmeticCategory(),d.dyeMaterials(),d.wingJoints(),d.sourceMetal());}
    private static float[][] glowFaces(JsonObject p){if(!p.has("emissive_uv_faces"))return null;var holder=new JsonObject();holder.add("uv_faces",p.get("emissive_uv_faces"));return PixelUvMapper.read(holder);}
    private static int[] glowUv(JsonObject p){return p.has("emissive_uv")?new int[]{p.getAsJsonArray("emissive_uv").get(0).getAsInt(),p.getAsJsonArray("emissive_uv").get(1).getAsInt()}:null;}

    /** Independently crafted ornaments retain the armor's exact mesh, palette, pivots and glow. */
    public static final class Adornments {
        private record Loaded(CachedLayers layers,Identifier[] frames,Set<EquipmentSlot> slots) { }
        private final Map<String,Loaded[]> cache=new HashMap<>();
        private final Set<String> failed=new HashSet<>();
        public void draw(String name,PoseStack pose,SubmitNodeCollector collector,HumanoidRenderState state,int light,int tint){
            if(failed.contains(name))return;
            boolean baby=state.isBaby&&state.entityType!=EntityTypes.ARMOR_STAND;
            Loaded[] pair=cache.get(name);
            if(pair==null){pair=new Loaded[2];cache.put(name,pair);}
            Loaded loaded=pair[baby?1:0];
            if(loaded==null)try{
                var resources=Minecraft.getInstance().getResourceManager();
                var resource=resources.getResource(id("armor_adornments/"+name+".json")).orElseThrow();
                JsonObject root;try(var reader=resource.openAsReader()){root=JsonParser.parseReader(reader).getAsJsonObject();}
                Design d=parseDesign(root);String metal=root.get("source_metal").getAsString();
                Identifier[] images=new Identifier[d.frames()];for(int i=0;i<images.length;i++)images[i]=d.framePrefix()==null?id("textures/entity/armor_fx_v4/"+metal+"/"+i+".png"):Identifier.parse(d.framePrefix()+i+".png");
                var slots=EnumSet.noneOf(EquipmentSlot.class);for(var p:d.plates())slots.add(EquipmentSlot.valueOf(p.slot().toUpperCase(Locale.ROOT)));
                loaded=new Loaded(new CachedLayers(d,d.plates(),metal,"plate",baby),images,Set.copyOf(slots));pair[baby?1:0]=loaded;
            }catch(IOException|RuntimeException error){failed.add(name);Metallurgia.LOGGER.warn("Could not load crafted armor ornament {}",name,error);return;}
            pose.pushPose();
            // AccessoryVisuals works in upright world coordinates; these authored meshes use humanoid model coordinates.
            pose.scale(-1,-1,1);pose.translate(0,-1.501,0);
            var layers=loaded.layers();
            for(var slot:loaded.slots()){
                if(layers.solidSlots.contains(slot))collector.submitModel(layers.solid.get(slot),state,pose,RenderTypes.armorCutoutNoCull(layers.baseTexture),light,OverlayTexture.NO_OVERLAY,-1,null,state.outlineColor);
                layers.overlay(pose,collector,state,slot,light,loaded.frames(),tint);
            }
            pose.popPose();
        }
    }

    private static Identifier id(String path) { return Identifier.fromNamespaceAndPath(Metallurgia.MODID, path); }
    private static float[] vector(JsonObject object, String name) {
        if (!object.has(name)) return new float[]{0, 0, 0};
        JsonArray values = object.getAsJsonArray(name);
        if (values.size() != 3) throw new IllegalArgumentException("Expected a 3D vector: " + name);
        return new float[]{values.get(0).getAsFloat(), values.get(1).getAsFloat(), values.get(2).getAsFloat()};
    }
    private static List<Plate> plates(JsonArray array) {
        List<Plate> result = new ArrayList<>();
        for (var element : array) {
            JsonObject p = element.getAsJsonObject();
            float[] from = vector(p, "from"), to = vector(p, "to");
            for (int axis = 0; axis < 3; axis++) if (to[axis] < from[axis])
                throw new IllegalArgumentException("Armor plate has invalid bounds: " + p.get("name"));
            Motion motion = null;
            if (p.has("motion")) {
                var m = p.getAsJsonObject("motion");
                motion = new Motion(m.get("axis").getAsString(), m.get("amplitude").getAsFloat(),
                        m.get("speed").getAsFloat(), m.get("phase").getAsFloat());
            }
            result.add(new Plate(p.get("slot").getAsString(), p.get("part").getAsString(), p.get("name").getAsString(),
                    from, to, p.get("material").getAsString(), vector(p, "origin"), vector(p, "rotation"),
                    p.getAsJsonArray("uv").get(0).getAsInt(), p.getAsJsonArray("uv").get(1).getAsInt(), motion,
                    p.has("inflate") ? p.get("inflate").getAsFloat() : 0F,
                    p.has("mirror") && p.get("mirror").getAsBoolean(), p.has("uv_floor") && p.get("uv_floor").getAsBoolean(), p.has("uv_density") ? p.get("uv_density").getAsFloat() : 1F, PixelUvMapper.read(p),p.has("shape") && p.get("shape").getAsString().equals("hair_taper"),p.has("taper_min") && p.get("taper_min").getAsBoolean(),glowUv(p),glowFaces(p),p.has("wing_side")?p.get("wing_side").getAsInt():0,p.has("wing_segment")?p.get("wing_segment").getAsInt():-1,WingPanelMesh.read(p)));
        }
        return List.copyOf(result);
    }
    private static Design read(ResourceManager resources, Metal metal) throws IOException {
        var resource = resources.getResource(id("armor_designs/" + metal.id() + ".json")).orElseThrow(
                () -> new IOException("Missing armor design: " + metal.id()));
        try (var reader = resource.openAsReader()) {
            return parseDesign(JsonParser.parseReader(reader).getAsJsonObject());
        }
    }
    private static Set<String> readStrings(JsonObject root,String field){
        var result=new HashSet<String>();if(root.has(field))for(var value:root.getAsJsonArray(field))result.add(value.getAsString());return Set.copyOf(result);
    }
    private static Map<Integer,float[][]> readWingJoints(JsonObject root){
        if(!root.has("wing_joints"))return Map.of();var result=new HashMap<Integer,float[][]>();
        for(int side:new int[]{-1,1}){
            var list=root.getAsJsonObject("wing_joints").getAsJsonArray(side<0?"left":"right");float[][] points=new float[3][3];
            for(int i=0;i<3;i++)for(int axis=0;axis<3;axis++)points[i][axis]=list.get(i).getAsJsonArray().get(axis).getAsFloat();result.put(side,points);
        }return Map.copyOf(result);
    }
    private static String wingJointName(int side,int segment){return "flex_wing_"+(side<0?"left_":"right_")+segment;}
    private static Design parseDesign(JsonObject root){
            Map<String, List<Plate>> variants = new HashMap<>();
            for (var e : root.getAsJsonObject("variants").entrySet()) variants.put(e.getKey(), plates(e.getValue().getAsJsonArray()));
            var size = root.getAsJsonArray("texture_size"); var animation = root.getAsJsonObject("animation");
            return new Design(plates(root.getAsJsonArray("cubes")), Map.copyOf(variants), size.get(0).getAsInt(),
                    size.get(1).getAsInt(), root.get("uv_scale").getAsFloat(), Math.max(1, animation.get("frames").getAsInt()),
                    Math.max(1, animation.get("ticks_per_frame").getAsInt()), root.has("uv_absolute") && root.get("uv_absolute").getAsBoolean(),root.has("emissive_texture_size")?root.getAsJsonArray("emissive_texture_size").get(0).getAsInt():size.get(0).getAsInt(),root.has("emissive_texture_size")?root.getAsJsonArray("emissive_texture_size").get(1).getAsInt():size.get(1).getAsInt(),root.has("emissive_texture_size"),root.has("texture")?root.get("texture").getAsString():null,root.has("emissive_texture_prefix")?root.get("emissive_texture_prefix").getAsString():null,root.has("cosmetic_category")?root.get("cosmetic_category").getAsString():null,readStrings(root,"dye_materials"),readWingJoints(root),root.has("source_metal")?root.get("source_metal").getAsString():root.get("id").getAsString());
    }
    private static ArmorModelSet<HumanoidModel<HumanoidRenderState>> bake(Design design, List<Plate> plates, boolean baby) {
        var meshes = HumanoidModel.createArmorMeshSet(new CubeDeformation(0.5F), new CubeDeformation(1F));
        addPlates(meshes.head(), "head", design, plates); addPlates(meshes.chest(), "chest", design, plates);
        addPlates(meshes.legs(), "legs", design, plates); addPlates(meshes.feet(), "feet", design, plates);
        return meshes.map(mesh -> {
            var layer = LayerDefinition.create(mesh, design.width(), design.height());
            if (baby) layer = layer.apply(net.minecraft.client.model.geom.builders.MeshTransformer.scaling(0.5F)); // 26.4 removed BABY_TRANSFORMER
            return new AnimatedArmorModel(layer.bakeRoot(), plates, design);
        });
    }
    private static void addPlates(MeshDefinition mesh, String slot, Design design, List<Plate> plates) {
        var root = mesh.getRoot();
        root.addOrReplaceChild("waist", CubeListBuilder.create(), PartPose.ZERO);
        for (String part : new String[]{"head", "body", "right_arm", "left_arm", "right_leg", "left_leg"}) root.clearChild(part).clearRecursively();
        for(var entry:design.wingJoints().entrySet()){
            int side=entry.getKey();if(plates.stream().noneMatch(p->p.slot().equals(slot)&&p.wingSide()==side))continue;
            var parent=root.getChild("body");var points=entry.getValue();float[] previous={0,0,0};
            for(int k=0;k<3;k++){
                var a=points[k];parent=parent.addOrReplaceChild(wingJointName(side,k),CubeListBuilder.create(),PartPose.offset(a[0]-previous[0],a[1]-previous[1],a[2]-previous[2]));previous=a;
            }
        }
        for (Plate p : plates) if (p.slot().equals(slot)) {
            int u = switch (p.material()) { case "trim", "accent" -> design.width()/2; default -> 0; };
            int v = switch (p.material()) { case "cloth", "accent" -> design.height()/2; default -> 0; };
            if (design.uvAbsolute()) { u = 0; v = 0; }
            float[] f = p.from(), t = p.to(), o = p.origin(), r = p.rotation();
            var cubes = CubeListBuilder.create().mirror(p.mirror()).texOffs(Math.round((u+p.u())*design.uvScale()), Math.round((v+p.v())*design.uvScale()))
                    .addBox(f[0]-o[0], f[1]-o[1], f[2]-o[2], t[0]-f[0], t[1]-f[1], t[2]-f[2], new CubeDeformation(p.inflate()), design.uvScale(), design.uvScale());
            float rad = (float)Math.PI/180F;
            var parent=root.getChild(p.part());float ox=o[0],oy=o[1],oz=o[2];
            if(p.wingSegment()>=0&&design.wingJoints().containsKey(p.wingSide())){
                for(int k=0;k<=p.wingSegment();k++)parent=parent.getChild(wingJointName(p.wingSide(),k));
                var anchor=design.wingJoints().get(p.wingSide())[p.wingSegment()];ox-=anchor[0];oy-=anchor[1];oz-=anchor[2];
            }
            parent.addOrReplaceChild(p.name(),cubes,PartPose.offsetAndRotation(ox,oy,oz,r[0]*rad,r[1]*rad,r[2]*rad));
        }
    }
    private static final class AnimatedArmorModel extends HumanoidModel<HumanoidRenderState> {
        private final MotionAnimator animator=new MotionAnimator();
        private final List<FlexibleWingPose.Joint> wingJoints=new ArrayList<>();
        private final List<WingPanelMesh.FlexCube> wingPanels=new ArrayList<>();
        private final List<ModelPart> voidRearSkirt=new ArrayList<>();
        private final List<ModelPart> coveredBackNodes=new ArrayList<>();
        private final List<ModelPart> integratedWingNodes=new ArrayList<>();
        private final List<CosmeticFitPose.Node> fitNodes=new ArrayList<>();
        private final List<ModelPart> bannerNodes=new ArrayList<>();
        private final String cosmeticCategory,sourceMetal;
        private final float capeMinZ;
        private final ModelPart waist;
        // Source box UVs use integer dimensions even when the geometry has fractional units.
        private static float snapUv(float pixel, float[] original, float[] snapped) {
            int nearest = 0;
            for (int i = 1; i < original.length; i++) if (Math.abs(pixel-original[i]) < Math.abs(pixel-original[nearest])) nearest = i;
            return snapped[nearest];
        }
        private static float authoredSize(float size,float density,boolean floor) {
            float value=size*density;
            if (!floor) return value;
            float result=(float)Math.floor(value+0.00001F);
            return size>0.00001F ? Math.max(1F,result) : result;
        }
        private static void restoreSourceUv(ModelPart child, Plate p, Design design) {
            float w = p.to()[0]-p.from()[0], h = p.to()[1]-p.from()[1], d = p.to()[2]-p.from()[2];
            float density=p.uvDensity();
            float fw=authoredSize(w,density,p.uvFloor()), fh=authoredSize(h,density,p.uvFloor()), fd=authoredSize(d,density,p.uvFloor());
            float u=p.u(), v=p.v();
            float[] oldU={u,u+d,u+d+w,u+2*d+w,u+2*d+2*w,u+d+2*w}, newU={u,u+fd,u+fd+fw,u+2*fd+fw,u+2*fd+2*fw,u+fd+2*fw};
            float[] oldV={v,v+d,v+d+h}, newV={v,v+fd,v+fd+fh};
            child.visit(new PoseStack(), (pose, path, index, cube) -> {
                for (int i=0; i<cube.polygons.length; i++) {
                    var polygon=cube.polygons[i];
                    var vertices=polygon.vertices().clone();
                    for (int j=0; j<vertices.length; j++) {
                        var vertex=vertices[j];
                        vertices[j]=vertex.remap(snapUv(vertex.u()*design.width(),oldU,newU)/design.width(),snapUv(vertex.v()*design.height(),oldV,newV)/design.height());
                    }
                    cube.polygons[i]=new ModelPart.Polygon(vertices,polygon.normal());
                }
            });
        }
        AnimatedArmorModel(ModelPart root, List<Plate> plates, Design design) {
            super(root);
            waist=root.getChild("waist");cosmeticCategory=design.cosmeticCategory();sourceMetal=design.sourceMetal();
            float min=Float.POSITIVE_INFINITY;
            // All render passes of a fusion mantle share the same rear reference.
            // Computing it per subset buries embroidery/glow inside the dyed cloth.
            var capeReference="cape".equals(cosmeticCategory)&&design.plates().stream().anyMatch(p->p.name().startsWith("cape60_"))?design.plates():plates;
            if("cape".equals(cosmeticCategory))for(var p:capeReference){
                if(p.name().contains("fixed_")||p.name().contains("adaptive_link")||p.name().contains("clasp")||p.name().contains("mount")||p.name().contains("bridge")||p.name().contains("hinge")||p.name().contains("fur"))continue;
                var rot=new Quaternionf().rotationZYX((float)Math.toRadians(p.rotation()[2]),(float)Math.toRadians(p.rotation()[1]),(float)Math.toRadians(p.rotation()[0]));var point=new Vector3f();
                for(int mask=0;mask<8;mask++){
                    point.set((mask&1)==0?p.from()[0]:p.to()[0],(mask&2)==0?p.from()[1]:p.to()[1],(mask&4)==0?p.from()[2]:p.to()[2]).sub(p.origin()[0],p.origin()[1],p.origin()[2]);rot.transform(point);min=Math.min(min,point.z+p.origin()[2]);
                }
            }
            capeMinZ=Float.isFinite(min)?min:4.5F;
            for(int side:design.wingJoints().keySet()){
                var parent=root.getChild("body");for(int k=0;k<3;k++){
                    if(!parent.hasChild(wingJointName(side,k)))break;parent=parent.getChild(wingJointName(side,k));wingJoints.add(new FlexibleWingPose.Joint(parent,side,k));
                }
            }
            for (Plate p : plates) {
                var parent = root.getChild(p.part());
                if(p.wingSegment()>=0&&design.wingJoints().containsKey(p.wingSide())){
                    boolean found=true;for(int k=0;k<=p.wingSegment();k++){
                        if(!parent.hasChild(wingJointName(p.wingSide(),k))){found=false;break;}parent=parent.getChild(wingJointName(p.wingSide(),k));
                    }if(!found)continue;
                }
                if (!parent.hasChild(p.name())) continue;
                var child=parent.getChild(p.name());
                if(p.name().contains("sashimono"))bannerNodes.add(child);
                if(p.name().contains("wing55_"))integratedWingNodes.add(child);
                if(p.part().equals("waist")&&(p.name().contains("void_U_rear_skirt")||p.name().contains("void_rear_skirt_")||p.name().contains("void_U_corner_join")||p.name().contains("void_U_hem")))voidRearSkirt.add(child);
                if(cosmeticCategory==null&&p.part().equals("body")&&(p.name().contains("dorsal_spur")||p.name().contains("dorsal_spine")||p.name().contains("back_spike")||p.name().contains("spinal_blade")))coveredBackNodes.add(child);
                if(cosmeticCategory!=null){
                    var center=new Vector3f((p.from()[0]+p.to()[0])*.5F-p.origin()[0],(p.from()[1]+p.to()[1])*.5F-p.origin()[1],(p.from()[2]+p.to()[2])*.5F-p.origin()[2]);
                    new Quaternionf().rotationZYX((float)Math.toRadians(p.rotation()[2]),(float)Math.toRadians(p.rotation()[1]),(float)Math.toRadians(p.rotation()[0])).transform(center);center.add(p.origin()[0],p.origin()[1],p.origin()[2]);
                    int linkIndex=-1,linkSide=0;
                    if(p.name().contains("cape_adaptive_link")){
                        var tokens=p.name().split("_");int n=tokens.length;linkIndex=Integer.parseInt(tokens[n-2]);linkSide=Integer.parseInt(tokens[n-3]);
                    }
                    fitNodes.add(new CosmeticFitPose.Node(child,p.part(),p.name(),center.y,center.z,linkSide,linkIndex));
                }
                if (p.uvFaces()!=null) PixelUvMapper.apply(child,p.from(),p.to(),p.u(),p.v(),p.uvDensity(),p.uvFaces(),design.width(),design.height());
                else if (p.uvFloor() || p.uvDensity()!=1F) restoreSourceUv(child,p,design);
                if(p.tapered())HairTipMesh.apply(child,design.width(),design.height(),p.taperMin());
                if(p.panel()!=null)WingPanelMesh.apply(child,p.panel(),p.from(),p.to(),p.origin(),p.u(),p.v(),design.width(),design.height(),p.name().startsWith("wing67_")&&p.wingSegment()>=0);
                HairTipMesh.retainAuthoredMesh(child);
                WingPanelMesh.collect(child,wingPanels);
                if(p.motion()!=null&&!(p.wingSegment()>=0&&p.motion().axis().equals("wing"))){var m=p.motion();animator.add(child,m.axis(),m.amplitude(),m.speed(),m.phase());}
            }
        }
        private static void standPose(ModelPart part, Rotations angles) {
            float radians=(float)Math.PI/180F;
            part.setRotation(angles.x()*radians, angles.y()*radians, angles.z()*radians);
        }
        @Override public void setupAnim(HumanoidRenderState state) {
            super.setupAnim(state);
            if (state instanceof ArmorStandRenderState stand) {
                standPose(head, stand.headPose); standPose(body, stand.bodyPose);
                standPose(rightArm, stand.rightArmPose); standPose(leftArm, stand.leftArmPose);
                standPose(rightLeg, stand.rightLegPose); standPose(leftLeg, stand.leftLegPose);
            }
            // A pelvis anchor follows the legs' position, independently of the crouching torso.
            waist.x=(leftLeg.x+rightLeg.x)*.5F;
            waist.y=(leftLeg.y+rightLeg.y)*.5F;
            waist.z=(leftLeg.z+rightLeg.z)*.5F;
            waist.setRotation(0,0,0);
            animator.apply(state.ageInTicks);
            if("wings".equals(cosmeticCategory)&&!wingPanels.isEmpty()){
                float flight=FusionWingPose.apply(wingJoints,state);
                WingPanelMesh.flex(wingPanels,state.ageInTicks,flight);
            }else if("wings".equals(cosmeticCategory)&&fitNodes.stream().anyMatch(n->n.name().startsWith("wing66_")))FusionWingPose.apply(wingJoints,state);
            else FlexibleWingPose.apply(wingJoints,state);
            VoidRearSkirtPose.apply(voidRearSkirt,rightLeg,leftLeg);
            CosmeticFitPose.apply(this,waist,state,cosmeticCategory,sourceMetal,fitNodes,capeMinZ);
            if(!coveredBackNodes.isEmpty()){boolean show=!CosmeticFitPose.cosmeticEquipped(state,Accessories.CAPE_SLOT);for(var part:coveredBackNodes)part.visible=show;}
            if(!integratedWingNodes.isEmpty()){boolean show=!CosmeticFitPose.wingEquipped(state);for(var part:integratedWingNodes)part.visible=show;}
            if(!bannerNodes.isEmpty()){boolean show=!CosmeticFitPose.hairEquipped(state)&&!CosmeticFitPose.cosmeticEquipped(state,Accessories.CAPE_SLOT);for(var part:bannerNodes)part.visible=show;}
        }
    }
}
