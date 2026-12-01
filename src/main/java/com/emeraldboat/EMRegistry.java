package com.emeraldboat;

import com.emeraldboat.effect.EmeraldLureEffect;
import com.emeraldboat.entity.EmeraldBoatEntity;
import com.emeraldboat.item.EmeraldBoatItem;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;

/**
 * Static registration for {@code emeraldboat:emerald_boat} and its companions.
 *
 * <p>Everything is registered against the vanilla built-in registries under the
 * {@code emeraldboat} namespace. This class is initialised from the common mod
 * entrypoint so the registrations happen on both the physical client and the
 * dedicated server. No vanilla boat registration or behaviour is touched.</p>
 */
public final class EMRegistry {
   /**
    * In Minecraft 26.3 {@link Item.Properties} must carry the item's {@link ResourceKey}
    * before the {@link Item} instance is constructed: the {@code Item} constructor resolves
    * the description id and model from it and throws {@code NullPointerException: Item id
    * not set} otherwise.
    */
   public static final ResourceKey<Item> BOAT_ITEM_KEY =
      ResourceKey.create(Registries.ITEM, EmeraldBoat.id("emerald_boat"));

   public static final EmeraldBoatItem EMERALD_BOAT_ITEM = Registry.register(
      BuiltInRegistries.ITEM,
      BOAT_ITEM_KEY,
      new EmeraldBoatItem(new Item.Properties().setId(BOAT_ITEM_KEY).stacksTo(1))
   );

   public static final EntityType<EmeraldBoatEntity> ENTITY_TYPE = Registry.register(
      BuiltInRegistries.ENTITY_TYPE,
      EmeraldBoat.id("emerald_boat"),
      EntityType.Builder.<EmeraldBoatEntity>of(EmeraldBoatEntity::new, MobCategory.MISC)
         .sized(1.375F, 0.5625F)
         .clientTrackingRange(10)
         .build(ResourceKey.create(Registries.ENTITY_TYPE, EmeraldBoat.id("emerald_boat")))
   );

   /**
    * The custom beneficial {@code emeraldboat:lure} status effect. Registered as a
    * {@link Holder.Reference} so it can be granted to the rider and queried cheaply by the
    * fishing mixin.
    */
   public static final Holder.Reference<MobEffect> LURE = Registry.registerForHolder(
      BuiltInRegistries.MOB_EFFECT,
      EmeraldBoat.id("lure"),
      new EmeraldLureEffect()
   );

   /** The custom clover trail particle, spawned only by {@link EmeraldBoatEntity} on the server. */
   public static final SimpleParticleType CLOVER = Registry.register(
      BuiltInRegistries.PARTICLE_TYPE,
      EmeraldBoat.id("clover"),
      FabricParticleTypes.simple()
   );

   private EMRegistry() {
   }

   /** Forces this class to initialise and perform the static registrations above. */
   public static void register() {
   }
}
