package com.metallurgia.gametest;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import com.google.gson.Gson;
import com.metallurgia.forging.*;
import com.metallurgia.metal.Metal;
import com.metallurgia.registry.ModItems;
import com.metallurgia.registry.ModDataComponents;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;

/** Opt-in visual integration test. Creates the distributable, fully populated armory world. */
public final class WeaponGalleryClientTest implements FabricClientGameTest {
    private static final int Y = 64;
    private static final Gson JSON = new Gson();
    private static com.google.gson.JsonObject galleryBounds() {
        try (var stream=WeaponGalleryClientTest.class.getResourceAsStream("/assets/metallurgia/weapon_gallery_bounds.json")) {
            if(stream==null)throw new IllegalStateException("Missing generated exhibition bounds");
            return JSON.fromJson(new java.io.InputStreamReader(stream,java.nio.charset.StandardCharsets.UTF_8),com.google.gson.JsonObject.class);
        } catch(java.io.IOException ex){throw new RuntimeException(ex);}
    }
    private static final com.google.gson.JsonObject BOUNDS=galleryBounds();
    private static final List<String> LABELS = List.of("Espada longa", "Katana", "Rapieira", "Espada grande", "Adaga", "Estilete",
            "Pique", "Alabarda", "Glaive", "Maça flangeada", "Martelo de guerra", "Machado de guerra", "Cutelo", "Foice", "Tridente",
            "Lança de cavalaria", "Lâmina dupla", "Escudo", "Arco", "Besta", "Flechas", "Cetro");
    private static String quote(String text) { return JSON.toJson(text); }
    private static void command(MinecraftServer server, String text) {
        var source = server.createCommandSourceStack().withSuppressedOutput().withCallback((success, result) -> {
            if (!success) throw new IllegalStateException("Gallery command failed: " + text.substring(0, Math.min(180, text.length())));
        });
        var parsed = server.getCommands().getDispatcher().parse(text, source);
        if (parsed.getReader().canRead()) throw new IllegalStateException("Invalid gallery command: " + text.substring(0, Math.min(180, text.length())));
        server.getCommands().performPrefixedCommand(source, text);
    }
    private static String nbt(ServerLevel level, ItemStack stack) {
        return ItemStack.CODEC.encodeStart(level.registryAccess().createSerializationContext(NbtOps.INSTANCE), stack).getOrThrow().toString();
    }
    private static ItemStack forged(ServerLevel level, Metal metal, ForgedKind kind) {
        ItemStack stack = new ItemStack(ModItems.FORGED.get(kind).get());
        ForgedStats.apply(stack, kind, metal, 80, true, level.registryAccess());
        return stack;
    }
    private static List<ItemStack> collection(ServerLevel level, Metal metal) {
        var items = new ArrayList<ItemStack>();
        for (ForgedKind kind : ForgedKind.values()) if (kind.category == ForgedKind.Category.WEAPON)
            items.add(forged(level, metal, kind));
        items.add(forged(level, metal, ForgedKind.SHIELD));
        for (var item : List.of(ModItems.FORGED_BOW.get(), ModItems.FORGED_CROSSBOW.get())) {
            var stack = new ItemStack(item); ForgedBows.apply(stack, metal, 80, level.registryAccess()); items.add(stack);
        }
        var arrows = new ItemStack(ModItems.FORGED_ARROW.get(), 64); ForgedArrowItem.setMetal(arrows, metal); items.add(arrows);
        if (metal.isLegendary()) items.add(forged(level, metal, ForgedKind.SCEPTER));
        return items;
    }
    private static void text(MinecraftServer server, double x, double y, double z, String title, String color, float scale) {
        command(server, "summon minecraft:text_display " + x + " " + y + " " + z
                + " {text:{text:" + quote(title) + ",color:" + quote(color) + "},billboard:\"center\",line_width:320,background:0,shadow:1b,view_range:0.6f,transformation:{translation:[0f,0f,0f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],scale:["
                + scale + "f," + scale + "f," + scale + "f]}}");
    }
    private static int room(MinecraftServer server, Metal metal, int index) {
        ServerLevel level = server.overworld(); int x = (index % 8) * 28, z = (index / 8) * 30;
        // Eight by seven halls, open aisles, stone vaults and luminous inlaid floor lines.
        for (int dx=0;dx<28;dx++) for(int dz=0;dz<30;dz++) {
            var block = dx==0 || dz==0 || dx==27 || dz==29 ? Blocks.POLISHED_DEEPSLATE
                    : (dx+dz)%2==0 ? Blocks.SMOOTH_STONE : Blocks.POLISHED_ANDESITE;
            level.setBlock(new BlockPos(x+dx,Y,z+dz), block.defaultBlockState(), 2);
        }
        for (int dx : new int[]{1,26}) for (int dz : new int[]{1,27}) {
            for(int dy=1;dy<=6;dy++) level.setBlock(new BlockPos(x+dx,Y+dy,z+dz), Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 2);
            level.setBlock(new BlockPos(x+dx,Y+7,z+dz), Blocks.SEA_LANTERN.defaultBlockState(), 2);
        }
        for (int dx=1;dx<=26;dx++) {
            level.setBlock(new BlockPos(x+dx,Y+7,z+1), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 2);
            level.setBlock(new BlockPos(x+dx,Y+7,z+27), Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 2);
        }
        for(int dz=2;dz<27;dz++) {
            level.setBlock(new BlockPos(x+1,Y,z+dz), Blocks.SEA_LANTERN.defaultBlockState(),2);
            level.setBlock(new BlockPos(x+26,Y,z+dz), Blocks.SEA_LANTERN.defaultBlockState(),2);
        }
        String color = String.format("#%06x", metal.color());
        text(server,x+13.5,Y+5.7,z+1.5,String.format("%02d  %s",index+1,metal.portugueseName()),color,1.4F);
        text(server,x+13.5,Y+1.8,z+1.5,"Arsenal • cópias nos barris • qualidade 80", "gray", .65F);
        var items = collection(level, metal);
        for (int b=0;b<2;b++) level.setBlockAndUpdate(new BlockPos(x+2+b*2,Y+1,z+3),Blocks.BARREL.defaultBlockState());
        for (int i=0;i<items.size();i++) {
            ItemStack stack=items.get(i);
            if(stack.get(ModDataComponents.CAST_METAL.get())!=metal) throw new IllegalStateException("Lost material: "+metal);
            ((BarrelBlockEntity)level.getBlockEntity(new BlockPos(x+2+(i/27)*2,Y+1,z+3))).setItem(i%27,stack.copy());
            double px=x+3.5+(i%7)*3.5,pz=z+6+(i/7)*5.5;
            BlockPos pedestal=new BlockPos((int)px,Y+1,(int)pz);
            level.setBlock(pedestal,Blocks.CHISELED_DEEPSLATE.defaultBlockState(),2);
            level.setBlock(pedestal.above(),Blocks.POLISHED_BLACKSTONE_SLAB.defaultBlockState(),2);
            String kind=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().replace("forged_", "");
            var bounds=BOUNDS.getAsJsonArray(metal.id()+"/"+kind);
            var low=bounds.get(0).getAsJsonArray();var high=bounds.get(1).getAsJsonArray();
            float centerX=(8-(low.get(0).getAsFloat()+high.get(0).getAsFloat())/2)/16;
            float bottomY=(8-low.get(1).getAsFloat())/16;
            command(server,"summon minecraft:item_display "+px+" "+(Y+2.6)+" "+pz
                    +" {Tags:[\"metallurgia_armory\"],item:"+nbt(level,stack.copyWithCount(1))
                    +",item_display:\"none\",view_range:0.45f,shadow_radius:0.35f,transformation:{translation:["+centerX+"f,"+bottomY+"f,0f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],scale:[1f,1f,1f]}}");
            text(server,px,Y+1.20,pz-1.0,LABELS.get(i),"white",.45F);
        }
        // One real-sized mannequin shows the weapon beside the matching armor.
        String equipment="mainhand:"+nbt(level,forged(level,metal,ForgedKind.GREATSWORD));
        var slots=List.of("head","chest","legs","feet");
        var armor=List.of(ForgedKind.HELMET,ForgedKind.CHESTPLATE,ForgedKind.LEGGINGS,ForgedKind.BOOTS);
        for(int a=0;a<4;a++) equipment+=","+slots.get(a)+":"+nbt(level,forged(level,metal,armor.get(a)));
        command(server,"summon minecraft:armor_stand "+(x+23.5)+" "+(Y+1)+" "+(z+2.8)
                +" {ShowArms:1b,NoGravity:1b,Invulnerable:1b,Rotation:[180f,0f],Pose:{RightArm:[-12f,0f,0f]},equipment:{"+equipment+"}}");
        return items.size();
    }
    private static void look(TestSingleplayerContext world, double x, double y, double z, float yaw, float pitch) {
        world.getServer().runOnServer(server->{
            var player=server.getPlayerList().getPlayers().getFirst();
            player.getAbilities().mayfly=true;player.getAbilities().flying=true;player.onUpdateAbilities();
            player.teleportTo(server.overworld(),x,y,z,java.util.Set.of(),yaw,pitch,false);
        });
    }
    private static void swordTip(ClientGameTestContext context, TestSingleplayerContext world, Metal metal, ForgedKind kind, String family, String label, boolean replace) {
        double top = world.getServer().computeOnServer(server->{
            if(replace)command(server,"kill @e[type=minecraft:item_display,tag=sword_tip_study]");
            var bounds=BOUNDS.getAsJsonArray(metal.id()+"/"+family);
            var low=bounds.get(0).getAsJsonArray();var high=bounds.get(1).getAsJsonArray();
            float bottom=(8-low.get(1).getAsFloat())/16;
            command(server,"summon minecraft:item_display 0 65 2 {Tags:[\"sword_tip_study\"],item:"
                    +nbt(server.overworld(),forged(server.overworld(),metal,kind))
                    +",item_display:\"none\",transformation:{translation:[0f,"+bottom+"f,0f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],scale:[1f,1f,1f]}}");
            return 65+(high.get(1).getAsDouble()-low.get(1).getAsDouble())/16;
        });
        look(world,0,top-2.1,-1,0,-5);
        context.runOnClient(mc->{mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);if(family.equals("scythe"))mc.options.fov().set(70);mc.gui.toastManager().clear();});
        context.waitTicks(24);context.takeScreenshot(label);
    }
    private static void steveWideStudy(ClientGameTestContext context) {
        context.waitFor(mc->mc.player!=null && mc.getConnection()!=null && mc.getConnection().getPlayerInfo(mc.player.getUUID())!=null,200);
        context.runOnClient(mc->{
            // Isolated development client only. The built-in wide Steve skin
            // avoids random slim/wide defaults in the guard occlusion study.
            var skin=net.minecraft.client.resources.DefaultPlayerSkin.get(new java.util.UUID(0L,15L));
            if(skin.model()!=net.minecraft.world.entity.player.PlayerModelType.WIDE || !skin.body().texturePath().toString().contains("/wide/steve"))
                throw new IllegalStateException("Expected the built-in wide Steve model");
            try {
                var info=mc.getConnection().getPlayerInfo(mc.player.getUUID());
                var field=net.minecraft.client.multiplayer.PlayerInfo.class.getDeclaredField("skinLookup");
                field.setAccessible(true);
                java.util.function.Supplier<net.minecraft.world.entity.player.PlayerSkin> lookup=()->skin;
                field.set(info,lookup);
                System.out.println("RAPIER_STEVE_WIDE_MODEL "+info.getSkin().model()+" "+info.getSkin().body().texturePath());
            } catch(ReflectiveOperationException ex){throw new RuntimeException("Cannot set isolated Steve test skin",ex);}
        });
    }
    private static void swordHiltStudy(ClientGameTestContext context, TestSingleplayerContext world, Metal metal, ForgedKind kind, String family, String prefix, String gripName, boolean replace) {
        double center=world.getServer().computeOnServer(server->{
            double exhibitY=(family.equals("scythe") || family.equals("pike") || family.equals("halberd") || (family.equals("glaive") || family.equals("trident")))?62:67;
            if(replace)command(server,"kill @e[type=minecraft:item_display,tag=rapier_guard_study]");
            var low=BOUNDS.getAsJsonArray(metal.id()+"/"+family).get(0).getAsJsonArray();
            float bottom=(8-low.get(1).getAsFloat())/16;
            double gripCenter=0;
            try(var stream=WeaponGalleryClientTest.class.getResourceAsStream("/assets/metallurgia/models/item/weapons/"+metal.id()+"/"+family+".json")) {
                if(stream==null)throw new IllegalStateException("Missing hilt study model");
                var model=JSON.fromJson(new java.io.InputStreamReader(stream,java.nio.charset.StandardCharsets.UTF_8),com.google.gson.JsonObject.class);
                if((family.equals("pike") || family.equals("halberd") || (family.equals("glaive") || family.equals("trident")) || family.equals("flanged_mace") || family.equals("scythe"))) {
                    // Pikes are custom meshes throughout; study the head rather
                    // than searching native elements for the lower shaft grip.
                    double high=BOUNDS.getAsJsonArray(metal.id()+"/"+family).get(1).getAsJsonArray().get(1).getAsDouble();
                    gripCenter=(model.get("metallurgia:"+family+"_head_start").getAsDouble()+high)/2-1.25;
                }
                for(var value:model.getAsJsonArray("elements")) {
                    var element=value.getAsJsonObject();
                    if(element.get("name").getAsString().equals(gripName))
                        gripCenter=(element.getAsJsonArray("from").get(1).getAsDouble()+element.getAsJsonArray("to").get(1).getAsDouble())/2;
                }
            } catch(java.io.IOException ex){throw new RuntimeException(ex);}
            command(server,"summon minecraft:item_display 0 "+exhibitY+" 2 {Tags:[\"rapier_guard_study\"],item:"
                    +nbt(server.overworld(),forged(server.overworld(),metal,kind))
                    +",item_display:\"none\",transformation:{translation:[0f,"+bottom+"f,0f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],scale:[1f,1f,1f]}}");
            return exhibitY+(gripCenter+1.25-low.get(1).getAsDouble())/16;
        });
        if(family.equals("scythe")) {
            var b=BOUNDS.getAsJsonArray(metal.id()+"/scythe");
            double cx=(b.get(0).getAsJsonArray().get(0).getAsDouble()+b.get(1).getAsJsonArray().get(0).getAsDouble()-16)/32;
            look(world,cx-1,center-1.62,0,-27,0);
        }
        else if((family.equals("pike") || family.equals("halberd") || (family.equals("glaive") || family.equals("trident"))))look(world,-1.1,center-1.62,.1,-30,-6);
        else if(family.equals("flanged_mace"))look(world,-.8,center-1.62,.7,-30,-6);
        else look(world,-.65,center-1.62,.9,-30,-6);
        context.runOnClient(mc->{mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);if(family.equals("scythe"))mc.options.fov().set(70);mc.gui.toastManager().clear();});
        context.waitTicks(24);clearStudyHud(context);context.takeScreenshot(prefix+"guard_"+metal.name().toLowerCase(java.util.Locale.ROOT));
    }
    private static void clearStudyHud(ClientGameTestContext context) {
        context.runOnClient(mc->{mc.gui.hud.getChat().clearMessages(true);mc.gui.toastManager().clear();});
    }
    private static void swordSizeStudy(ClientGameTestContext context, TestSingleplayerContext world, Metal metal, ForgedKind kind, String family, String prefix) {
        double exhibitY=family.equals("scythe")?65.3:(family.equals("pike") || family.equals("halberd") || (family.equals("glaive") || family.equals("trident")))?66:65.5;
        world.getServer().runOnServer(server->{
            var player=server.getPlayerList().getPlayers().getFirst();
            player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,ItemStack.EMPTY);
            player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND,ItemStack.EMPTY);
            // Both displays use the same physical scale. Rotate the diagonal
            // vanilla sprite upright and align its grip to the dagger anchor.
            double anchorY=0;
            try(var stream=WeaponGalleryClientTest.class.getResourceAsStream("/assets/metallurgia/models/item/weapons/"+metal.id()+"/"+family+".json")) {
                if(stream==null)throw new IllegalStateException("Missing size study model");
                var model=JSON.fromJson(new java.io.InputStreamReader(stream,java.nio.charset.StandardCharsets.UTF_8),com.google.gson.JsonObject.class);
                anchorY=model.getAsJsonArray("metallurgia:grip_anchor").get(1).getAsDouble();
            } catch(java.io.IOException ex){throw new RuntimeException(ex);}
            float daggerShift=(float)((8-anchorY)/16);
            command(server,"summon minecraft:item_display 0.65 "+exhibitY+" 2 {Tags:[\"dagger_size_study\"],item:"
                    +nbt(server.overworld(),new ItemStack(net.minecraft.world.item.Items.IRON_SWORD))
                    +",item_display:\"none\",transformation:{translation:[0f,0.39774756f,0f],left_rotation:[0f,0f,-0.38268343f,0.92387953f],right_rotation:[0f,0f,0f,1f],scale:[1f,1f,1f]}}");
            command(server,"summon minecraft:item_display -0.65 "+exhibitY+" 2 {Tags:[\"dagger_size_study\"],item:"
                    +nbt(server.overworld(),forged(server.overworld(),metal,kind))
                    +",item_display:\"none\",transformation:{translation:[0f,"+daggerShift+"f,0f],left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],scale:[1f,1f,1f]}}");
        });
        if(family.equals("scythe"))look(world,-1,65,-5,0,0);
        else if((family.equals("pike") || family.equals("halberd") || (family.equals("glaive") || family.equals("trident"))))look(world,0,65.73,-4.4,0,0);
        else look(world,0,64.48,-.4,0,0);
        context.runOnClient(mc->{mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);if(family.equals("scythe"))mc.options.fov().set(70);mc.gui.toastManager().clear();});
        context.waitTicks(24);clearStudyHud(context);context.takeScreenshot(prefix+"vanilla_comparison_"+metal.name().toLowerCase(java.util.Locale.ROOT));
        world.getServer().runCommand("kill @e[type=minecraft:item_display,tag=dagger_size_study]");
    }
    private static void swordStudy(ClientGameTestContext context, ForgedKind kind) {
        boolean greatsword=kind==ForgedKind.GREATSWORD;
        boolean longsword=kind==ForgedKind.LONGSWORD;
        boolean rapier=kind==ForgedKind.RAPIER;
        boolean dagger=kind==ForgedKind.DAGGER;
        boolean stiletto=kind==ForgedKind.STILETTO;
        boolean pike=kind==ForgedKind.PIKE;
        boolean halberd=kind==ForgedKind.HALBERD;
        boolean glaive=kind==ForgedKind.GLAIVE;
        boolean mace=kind==ForgedKind.FLANGED_MACE;
        boolean scythe=kind==ForgedKind.SCYTHE;
        boolean trident=kind==ForgedKind.FORGED_TRIDENT;
        boolean pole=pike || halberd || glaive || trident;
        String prefix = trident ? "trident_v23_" : scythe ? "scythe_v19_" : mace ? "mace_v18_" : glaive ? "glaive_v17_" : halberd ? "halberd_v16_" : pike ? "pike_v15_" : stiletto ? "stiletto_v14_" : dagger ? "dagger_v13_" : rapier ? "rapier_v12_" : longsword ? "longsword_v11_" : greatsword ? "greatsword_v10_" : "katana_v6_";
        String nightPrefix = trident ? "trident_v23_shader_night_" : scythe ? "scythe_v19_shader_night_" : mace ? "mace_v18_shader_night_" : glaive ? "glaive_v17_shader_night_" : halberd ? "halberd_v16_shader_night_" : pike ? "pike_v15_shader_night_" : stiletto ? "stiletto_v14_shader_night_" : dagger ? "dagger_v13_shader_night_" : rapier ? "rapier_v12_shader_night_" : longsword ? "longsword_v11_shader_night_" : greatsword ? "greatsword_v10_shader_night_" : "katana_v7_shader_night_";
        try(var world=context.worldBuilder().adjustSettings(settings->{settings.setName(trident ? "Metallurgia Tridentes V23" : scythe ? "Metallurgia Foices V19" : mace ? "Metallurgia Macas V18" : glaive ? "Metallurgia Glaives V17" : halberd ? "Metallurgia Alabardas V16" : pike ? "Metallurgia Piques V15" : stiletto ? "Metallurgia Estiletes V14" : dagger ? "Metallurgia Adagas V13" : rapier ? "Metallurgia Rapieiras V12" : longsword ? "Metallurgia Espadas Longas V11" : greatsword ? "Metallurgia Espadas Grandes V10" : "Metallurgia Katanas V6");settings.setAllowCommands(true);}).create()) {
            world.getServer().runCommand("time set day");
            world.getServer().runCommand("weather clear");
            world.getServer().runCommand("gamemode creative @a");
            world.getServer().runCommand("gamerule minecraft:spawn_mobs false");
            world.getServer().runCommand("fill -18 63 -18 18 63 18 minecraft:smooth_stone");
            world.getServer().runCommand("fill -18 64 -18 18 77 18 minecraft:air");
            world.getServer().runOnServer(server->{
                for(int x=-10;x<=10;x++) for(int y=64;y<=((pole||mace||scythe)?77:70);y++)
                    server.overworld().setBlock(new BlockPos(x,y,4),((Math.floorDiv(x,2)+y/2)%2==0?Blocks.CONCRETE.white():Blocks.CONCRETE.black()).defaultBlockState(),2);
            });
            if(rapier || dagger || stiletto || pole || mace || scythe)steveWideStudy(context);
            var samples=dagger || stiletto || pole || mace || scythe
                    ? List.of(Metal.IRON,Metal.COPPER,Metal.SILVER,Metal.LEAD,Metal.MITHRIL,Metal.BRASANIUM,Metal.ASTRALIUM,Metal.AMETHYST,Metal.GLACIAL_CRYSTAL,Metal.VOID_CRYSTAL,Metal.SOLAR_CRYSTAL,Metal.SPIRIT_CRYSTAL,Metal.ESPERITE,Metal.EMERALD,Metal.ETHEREAL_CRYSTAL)
                    : rapier
                    ? List.of(Metal.IRON,Metal.BRASS,Metal.SILVER,Metal.LEAD,Metal.MITHRIL,Metal.BRASANIUM,Metal.ASTRALIUM,Metal.AMETHYST,Metal.GLACIAL_CRYSTAL,Metal.VOID_CRYSTAL,Metal.SOLAR_CRYSTAL,Metal.SPIRIT_CRYSTAL,Metal.ESPERITE,Metal.EMERALD,Metal.ETHEREAL_CRYSTAL)
                    : longsword
                    ? List.of(Metal.IRON,Metal.LEAD,Metal.TITANIUM,Metal.DAMASCUS_STEEL,Metal.BRASANIUM,Metal.MITHRIL,Metal.ASTRALIUM,Metal.AMETHYST,Metal.GLACIAL_CRYSTAL,Metal.BLOOD_CRYSTAL,Metal.VOID_CRYSTAL,Metal.ETHEREAL_CRYSTAL,Metal.SPIRIT_CRYSTAL,Metal.ESPERITE,Metal.EMERALD)
                    : greatsword ? List.of(Metal.IRON,Metal.DAMASCUS_STEEL,Metal.TUNGSTEN,Metal.BRASANIUM,Metal.MITHRIL,Metal.ASTRALIUM,Metal.AMETHYST,Metal.GLACIAL_CRYSTAL,Metal.BLOOD_CRYSTAL,Metal.VOID_CRYSTAL,Metal.SOLAR_CRYSTAL,Metal.SPIRIT_CRYSTAL,Metal.LUMINIUM,Metal.ESPERITE,Metal.EMERALD)
                    : List.of(Metal.IRON,Metal.SILVER,Metal.COBALT,Metal.BRASANIUM,Metal.MITHRIL,Metal.ASTRALIUM,Metal.GLACIAL_CRYSTAL,Metal.BLOOD_CRYSTAL,Metal.SPIRIT_CRYSTAL);
            for(int i=-1;i<samples.size();i++) {
                final int index=i;
                String label=i<0?"vanilla_iron":samples.get(i).name().toLowerCase(java.util.Locale.ROOT);
                for(var hand:List.of(net.minecraft.world.entity.EquipmentSlot.MAINHAND,net.minecraft.world.entity.EquipmentSlot.OFFHAND)) {
                    world.getServer().runOnServer(server->{
                        var player=server.getPlayerList().getPlayers().getFirst();
                        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,ItemStack.EMPTY);
                        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND,ItemStack.EMPTY);
                        player.setItemSlot(hand,index<0?new ItemStack(net.minecraft.world.item.Items.IRON_SWORD):forged(server.overworld(),samples.get(index),kind));
                    });
                    look(world,0,65,0,180,0);
                    for(var camera:List.of(net.minecraft.client.CameraType.FIRST_PERSON,net.minecraft.client.CameraType.THIRD_PERSON_FRONT)) {
                        context.runOnClient(mc->{mc.options.setCameraType(camera);if(scythe || trident)mc.options.fov().set(70);mc.gui.toastManager().clear();});
                        context.waitTicks(20);
                        clearStudyHud(context);context.takeScreenshot(prefix+label+"_"+hand.name().toLowerCase(java.util.Locale.ROOT)+"_"+camera.name().toLowerCase(java.util.Locale.ROOT));
                    }
                }
            }
            if(greatsword || longsword) {
                world.getServer().runOnServer(server->{
                    var player=server.getPlayerList().getPlayers().getFirst();
                    player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,ItemStack.EMPTY);
                    player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND,ItemStack.EMPTY);
                });
                context.getInput().pressKey(options -> options.keyToggleGui);
                var tipSamples=longsword
                        ? List.of(Metal.LEAD,Metal.TITANIUM,Metal.BRASANIUM,Metal.ASTRALIUM,Metal.ETHEREAL_CRYSTAL,Metal.GLACIAL_CRYSTAL)
                        : List.of(Metal.TUNGSTEN,Metal.TUNGSTEN_CARBIDE,Metal.BRASANIUM,Metal.ASTRALIUM,Metal.BLOOD_CRYSTAL,Metal.GLACIAL_CRYSTAL);
                for(int i=0;i<tipSamples.size();i++) {
                    var metal=tipSamples.get(i);
                    swordTip(context,world,metal,kind,longsword?"longsword":"greatsword",prefix+"tip_"+metal.name().toLowerCase(java.util.Locale.ROOT),i>0);
                }
                if(longsword)swordTip(context,world,Metal.LEAD,ForgedKind.GREATSWORD,"greatsword","longsword_v11_lead_greatsword_tip",true);
                world.getServer().runCommand("kill @e[type=minecraft:item_display,tag=sword_tip_study]");
                context.getInput().pressKey(options -> options.keyToggleGui);
            }
            if(rapier || dagger || stiletto || pole || mace || scythe) {
                world.getServer().runOnServer(server->{
                    var player=server.getPlayerList().getPlayers().getFirst();
                    player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,ItemStack.EMPTY);
                    player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND,ItemStack.EMPTY);
                });
                context.getInput().pressKey(options -> options.keyToggleGui);
                var guards=List.of(Metal.IRON,mace?Metal.TUNGSTEN:Metal.BRASS,Metal.SILVER,Metal.MITHRIL,Metal.BRASANIUM,Metal.ASTRALIUM,Metal.AMETHYST,Metal.GLACIAL_CRYSTAL,Metal.VOID_CRYSTAL,Metal.SOLAR_CRYSTAL,Metal.SPIRIT_CRYSTAL,Metal.ESPERITE);
                for(int i=0;i<guards.size();i++)swordHiltStudy(context,world,guards.get(i),kind,trident?"trident":scythe?"scythe":mace?"flanged_mace":glaive?"glaive":halberd?"halberd":pike?"pike":stiletto?"stiletto":dagger?"dagger":"rapier",prefix,trident?"__trident_head__":scythe?"__scythe_head__":mace?"__head_study__":glaive?"v17_grip":halberd?"h16_grip":pike?"p15_grip":stiletto?"s14_grip":dagger?"d13_grip":"r12_grip",i>0);
                world.getServer().runCommand("kill @e[type=minecraft:item_display,tag=rapier_guard_study]");
                if(dagger || stiletto || pole || mace || scythe)for(var metal:List.of(Metal.IRON,Metal.BRASANIUM,Metal.VOID_CRYSTAL,Metal.ETHEREAL_CRYSTAL))swordSizeStudy(context,world,metal,kind,trident?"trident":scythe?"scythe":mace?"flanged_mace":glaive?"glaive":halberd?"halberd":pike?"pike":stiletto?"stiletto":"dagger",prefix);
                context.getInput().pressKey(options -> options.keyToggleGui);
                for(var metal:List.of(Metal.IRON,mace?Metal.BRASANIUM:Metal.BRASS,Metal.MITHRIL,Metal.SPIRIT_CRYSTAL)) {
                    for(var hand:List.of(net.minecraft.world.entity.EquipmentSlot.MAINHAND,net.minecraft.world.entity.EquipmentSlot.OFFHAND)) {
                        world.getServer().runOnServer(server->{
                            var player=server.getPlayerList().getPlayers().getFirst();
                            player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,ItemStack.EMPTY);
                            player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND,ItemStack.EMPTY);
                            player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST,new ItemStack(net.minecraft.world.item.Items.DIAMOND_CHESTPLATE));
                            player.setItemSlot(hand,forged(server.overworld(),metal,kind));
                        });
                        look(world,0,65,0,180,0);
                        for(var camera:List.of(net.minecraft.client.CameraType.FIRST_PERSON,net.minecraft.client.CameraType.THIRD_PERSON_FRONT)) {
                            context.runOnClient(mc->{mc.options.setCameraType(camera);if(scythe || trident)mc.options.fov().set(70);mc.gui.toastManager().clear();});
                            context.waitTicks(24);clearStudyHud(context);context.takeScreenshot(prefix+"steve_diamond_"+metal.name().toLowerCase(java.util.Locale.ROOT)+"_"+hand.name().toLowerCase(java.util.Locale.ROOT)+"_"+camera.name().toLowerCase(java.util.Locale.ROOT));
                        }
                    }
                }
                world.getServer().runOnServer(server->server.getPlayerList().getPlayers().getFirst().setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST,ItemStack.EMPTY));
            }
            world.getServer().runCommand("time set midnight");
            for(var metal:List.of(Metal.BRASANIUM,Metal.ASTRALIUM,Metal.GLACIAL_CRYSTAL,Metal.SPIRIT_CRYSTAL)) {
                world.getServer().runOnServer(server->{
                    var player=server.getPlayerList().getPlayers().getFirst();
                    player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND,ItemStack.EMPTY);
                    player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,forged(server.overworld(),metal,kind));
                });
                look(world,0,65,0,180,0);
                for(var camera:List.of(net.minecraft.client.CameraType.FIRST_PERSON,net.minecraft.client.CameraType.THIRD_PERSON_FRONT)) {
                    context.runOnClient(mc->{mc.options.setCameraType(camera);if(scythe || trident)mc.options.fov().set(70);mc.gui.toastManager().clear();});
                    context.waitTicks(24);
                    clearStudyHud(context);context.takeScreenshot(nightPrefix+metal.name().toLowerCase(java.util.Locale.ROOT)+"_"+camera.name().toLowerCase(java.util.Locale.ROOT));
                }
            }
            context.runOnClient(mc->{mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);if(scythe || trident)mc.options.fov().set(70);});
        }
    }
    @Override public void runTest(ClientGameTestContext context) {
        if(!Boolean.getBoolean("metallurgia.weaponGallery")) return;
        if(Boolean.getBoolean("metallurgia.focusTrident")){swordStudy(context,ForgedKind.FORGED_TRIDENT);return;}
        if(Boolean.getBoolean("metallurgia.focusScythe")){swordStudy(context,ForgedKind.SCYTHE);return;}
        if(Boolean.getBoolean("metallurgia.focusMace")){swordStudy(context,ForgedKind.FLANGED_MACE);return;}
        if(Boolean.getBoolean("metallurgia.focusGlaive")){swordStudy(context,ForgedKind.GLAIVE);return;}
        if(Boolean.getBoolean("metallurgia.focusHalberd")){swordStudy(context,ForgedKind.HALBERD);return;}
        if(Boolean.getBoolean("metallurgia.focusPike")){swordStudy(context,ForgedKind.PIKE);return;}
        if(Boolean.getBoolean("metallurgia.focusStiletto")){swordStudy(context,ForgedKind.STILETTO);return;}
        if(Boolean.getBoolean("metallurgia.focusDagger")){swordStudy(context,ForgedKind.DAGGER);return;}
        if(Boolean.getBoolean("metallurgia.focusRapier")){swordStudy(context,ForgedKind.RAPIER);return;}
        if(Boolean.getBoolean("metallurgia.focusLongsword")){swordStudy(context,ForgedKind.LONGSWORD);return;}
        if(Boolean.getBoolean("metallurgia.focusGreatsword")){swordStudy(context,ForgedKind.GREATSWORD);return;}
        if(Boolean.getBoolean("metallurgia.focusKatana")){swordStudy(context,ForgedKind.KATANA);return;}
        Path save;
        try(var world=context.worldBuilder().adjustSettings(settings->{settings.setName("Metallurgia Arsenal Fantasy V3");settings.setAllowCommands(true);}).create()) {
            save=world.getWorldSave().getSaveDirectory();
            context.runOnClient(mc->{mc.options.languageCode="pt_br";mc.options.renderDistance().set(5);});
            var reload=context.computeOnClient(mc->{mc.getLanguageManager().setSelected("pt_br");return mc.reloadResourcePacks();});
            context.waitFor(mc->reload.isDone(),2400);
            world.getServer().runCommand("time set day");world.getServer().runCommand("weather clear");
            world.getServer().runCommand("gamemode creative @a");
            world.getServer().runCommand("gamerule minecraft:spawn_mobs false");
            world.getServer().runCommand("gamerule minecraft:advance_time false");
            int index=0,total=0;
            for(Metal metal:Metal.values()) if(metal.hasFluid()||metal.isGem()) {
                final int i=index++;
                total+=world.getServer().computeOnServer(server->room(server,metal,i));
                context.waitTick();
            }
            if(total!=1531)throw new IllegalStateException("Expected 1531 exhibits, got "+total);
            world.getServer().runCommand("setworldspawn 13 65 2");
            world.getServer().runOnServer(server->{
                var level=server.overworld();
                for(int x=3;x<=24;x++)for(int z=-25;z<0;z++)level.setBlock(new BlockPos(x,Y,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
                for(int x:new int[]{7,13,19}) {
                    level.setBlock(new BlockPos(x,Y+1,-23),Blocks.POLISHED_DEEPSLATE.defaultBlockState(),2);
                    level.setBlock(new BlockPos(x,Y+2,-23),Blocks.TARGET.defaultBlockState(),2);
                    level.setBlock(new BlockPos(x,Y+3,-23),Blocks.SEA_LANTERN.defaultBlockState(),2);
                }
            });
            context.getInput().pressKey(options -> options.keyToggleGui);
            // Close-up of every crystal hall, a common metal and the heaviest alloy.
            for(int i:new int[]{30,36,50,51,52,53,54,55}) {
                int x=(i%8)*28,z=(i/8)*30;
                look(world,x+12.5,Y+5,z+3.3,0,23);
                context.waitTicks(35);
                context.takeScreenshot("weapons_hall_"+i);
            }
            // First and third person tests exercise held transforms and emissive surfaces.
            world.getServer().runOnServer(server->{
                var player=server.getPlayerList().getPlayers().getFirst();var level=server.overworld();
                player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,forged(level,Metal.BLOOD_CRYSTAL,ForgedKind.GREATSWORD));
            });
            context.getInput().pressKey(options -> options.keyToggleGui);
            look(world,13,Y+2,3,0,0);context.waitTicks(20);context.takeScreenshot("weapons_firstperson_blood");
            context.runOnClient(mc->mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT));
            context.waitTicks(20);context.takeScreenshot("weapons_thirdperson_blood");
            world.getServer().runOnServer(server->{
                var player=server.getPlayerList().getPlayers().getFirst();var level=server.overworld();
                player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,forged(level,Metal.SPIRIT_CRYSTAL,ForgedKind.KATANA));
                player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,forged(level,Metal.SPIRIT_CRYSTAL,ForgedKind.SAMURAI_HELMET));
                player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST,forged(level,Metal.SPIRIT_CRYSTAL,ForgedKind.CHESTPLATE));
                player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS,forged(level,Metal.SPIRIT_CRYSTAL,ForgedKind.LEGGINGS));
                player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET,forged(level,Metal.SPIRIT_CRYSTAL,ForgedKind.BOOTS));
            });
            context.waitTicks(25);context.runOnClient(mc->mc.gui.toastManager().clear());context.takeScreenshot("weapons_katana_spirit_v2");
            context.runOnClient(mc->mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
            world.getServer().runOnServer(server->{
                var player=server.getPlayerList().getPlayers().getFirst();var bow=new ItemStack(ModItems.FORGED_BOW.get());
                ForgedBows.apply(bow,Metal.ASTRALIUM,80,server.overworld().registryAccess());
                player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,bow);
                player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND,ItemStack.EMPTY);
                player.getInventory().add(new ItemStack(net.minecraft.world.item.Items.ARROW,64));
            });
            look(world,13,Y+2,-2,180,0);context.waitTicks(10);context.runOnClient(mc->mc.gui.toastManager().clear());context.takeScreenshot("weapons_bow_idle_v2");
            context.getInput().holdKey(options->options.keyUse);
            context.waitFor(mc->mc.player!=null && mc.player.isUsingItem(),100);
            for(int stage=0;stage<4;stage++) {context.waitTicks(3);context.runOnClient(mc->mc.gui.toastManager().clear());context.takeScreenshot("weapons_bow_draw_v2_"+stage);}
            context.getInput().releaseKey(options->options.keyUse);
            context.waitTicks(5);
            // Every weapon family is captured in both hands, first and third person.
            var kinds = new ArrayList<ForgedKind>();
            for (ForgedKind kind : ForgedKind.values()) if (kind.category == ForgedKind.Category.WEAPON || kind == ForgedKind.SCEPTER) kinds.add(kind);
            context.getInput().pressKey(options -> options.keyToggleGui);
            for (int i=0;i<kinds.size()+3;i++) {
                final int qaIndex=i;
                ForgedKind kind=i<kinds.size()?kinds.get(i):null;
                String label=kind==null?List.of("bow","crossbow","arrow").get(i-kinds.size()):kind.name().toLowerCase(java.util.Locale.ROOT);
                if (Boolean.getBoolean("metallurgia.focusGrip") && !List.of("longsword","greatsword","katana","dagger","bow","double_blade","lance","scythe").contains(label)) continue;
                for (var hand : List.of(net.minecraft.world.entity.EquipmentSlot.MAINHAND,net.minecraft.world.entity.EquipmentSlot.OFFHAND)) {
                    world.getServer().runOnServer(server->{
                        var player=server.getPlayerList().getPlayers().getFirst();var level=server.overworld();
                        Metal metal=kind==ForgedKind.SCEPTER?Metal.ASTRALIUM:List.of(Metal.IRON,Metal.TUNGSTEN_CARBIDE,Metal.BLOOD_CRYSTAL,Metal.SPIRIT_CRYSTAL,Metal.ETHEREAL_CRYSTAL,Metal.VOID_CRYSTAL,Metal.GLACIAL_CRYSTAL,Metal.SOLAR_CRYSTAL).get(qaIndex%8);
                        ItemStack stack;
                        if(kind!=null)stack=forged(level,metal,kind);
                        else if(label.equals("arrow")){stack=new ItemStack(ModItems.FORGED_ARROW.get());ForgedArrowItem.setMetal(stack,metal);}
                        else {stack=new ItemStack(label.equals("bow")?ModItems.FORGED_BOW.get():ModItems.FORGED_CROSSBOW.get());ForgedBows.apply(stack,metal,80,level.registryAccess());}
                        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,ItemStack.EMPTY);
                        player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND,ItemStack.EMPTY);
                        player.setItemSlot(hand,stack);
                    });
                    look(world,13,Y+1,-2,180,0);
                    for (var camera : List.of(net.minecraft.client.CameraType.FIRST_PERSON,net.minecraft.client.CameraType.THIRD_PERSON_FRONT)) {
                        context.getInput().pressKey(options -> options.keyToggleGui);
                        context.runOnClient(mc->{mc.options.setCameraType(camera);mc.gui.toastManager().clear();});
                        // F1 also hides held items in first person; keep the HUD for grip QA.
                        // Wait for the vanilla equip animation to finish after each hand swap.
                        context.waitTicks(20);
                        context.takeScreenshot("qa_"+label+"_"+hand.name().toLowerCase(java.util.Locale.ROOT)+"_"+camera.name().toLowerCase(java.util.Locale.ROOT));
                    }
                }
            }
            context.runOnClient(mc->mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
            look(world,13,Y+2,2,0,0);
        }
        try {
            Files.createDirectories(Path.of("../../work"));
            Files.writeString(Path.of("../../work/weapon-gallery-save.txt"),save.toAbsolutePath().toString());
        } catch(java.io.IOException ex) {throw new RuntimeException(ex);}
    }
}
