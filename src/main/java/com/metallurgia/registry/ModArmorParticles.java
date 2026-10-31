package com.metallurgia.registry;
import com.metallurgia.Metallurgia;
import com.metallurgia.metal.Metal;
import java.util.EnumMap;
import java.util.Map;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.Identifier;
/** Sprite-only ambient effects; no attributes, damage or block light. */
public final class ModArmorParticles {
 public static final Map<Metal,SimpleParticleType> TYPES=new EnumMap<>(Metal.class);
 public static void register(){for(Metal m:Metal.values())if(m.hasFluid()||m.isGem())TYPES.put(m,Registry.register(BuiltInRegistries.PARTICLE_TYPE,Identifier.fromNamespaceAndPath(Metallurgia.MODID,"aura_"+m.id()),FabricParticleTypes.simple()));}
 private ModArmorParticles(){}
}
