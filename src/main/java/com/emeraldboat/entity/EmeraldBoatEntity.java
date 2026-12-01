package com.emeraldboat.entity;

import com.emeraldboat.EMRegistry;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The {@code emeraldboat:emerald_boat} entity.
 *
 * <p>It is a completely separate entity from the vanilla boats and only overrides behaviour
 * that is specific to the Emerald Boat:</p>
 * <ul>
 *   <li>keeps the rider's fishing bonuses refreshed (server-side, riders only),</li>
 *   <li>emits the green clover trail while moving on water (server-side, broadcast to
 *       tracking clients so it also works in multiplayer without duplicate effects).</li>
 * </ul>
 *
 * <p>The 3x water speed is applied by a scoped mixin inside
 * {@code AbstractBoat.controlBoat()} and is intentionally not implemented here.</p>
 */
public class EmeraldBoatEntity extends Boat {
   /** Refresh threshold: re-add the effects when they are missing or about to lapse. */
   private static final int EFFECT_DURATION_TICKS = 20;
   private static final int EFFECT_REFRESH_THRESHOLD_TICKS = 10;

   /** Minimum horizontal speed (squared) before the trail starts, to avoid stationary particles. */
   private static final double MIN_TRAIL_SPEED_SQR = 0.0035D;
   /** Distance behind the boat's origin at which the trail is emitted. */
   private static final double TRAIL_OFFSET = 1.0D;
   /**
    * Clover particles emitted per tick while moving on water. This is 5x the original single
    * particle. The particles share the one broadcast packet, so this is still a single emission
    * per tick with no extra per-tick scheduling or duplicate broadcasts.
    */
   private static final int TRAIL_PARTICLE_COUNT = 5;

   /** Last server-side position sampled for the trail speed check (updated once per tick). */
   private double trailLastX;
   private double trailLastZ;
   /** Whether {@link #trailLastX}/{@link #trailLastZ} already hold a valid previous sample. */
   private boolean trailHasLast;

   public EmeraldBoatEntity(EntityType<? extends Boat> entityType, Level level) {
      super(entityType, level, () -> EMRegistry.EMERALD_BOAT_ITEM);
   }

   public EmeraldBoatEntity(Level level, double x, double y, double z) {
      this(EMRegistry.ENTITY_TYPE, level);
      this.setPos(x, y, z);
      this.setDeltaMovement(Vec3.ZERO);
      this.xo = x;
      this.yo = y;
      this.zo = z;
   }

   public EmeraldBoatEntity(Level level, Vec3 location) {
      this(level, location.x, location.y, location.z);
   }

   @Override
   public void tick() {
      super.tick();

      if (!(this.level() instanceof ServerLevel serverLevel)) {
         return;
      }

      this.applyRiderFishingBuffs();
      this.spawnCloverTrail(serverLevel);
   }

   /**
    * Grants Lure and Luck to every <em>player</em> currently riding this boat. Only the
    * passengers of this boat are considered, so nearby players and the riders of other boats
    * are never affected. Both effects are added invisibly (no particles and no HUD icon) and
    * with a short duration so they lapse almost immediately after a dismount.
    */
   private void applyRiderFishingBuffs() {
      for (Entity passenger : this.getPassengers()) {
         if (passenger instanceof Player player) {
            refreshEffect(player, EMRegistry.LURE);
            refreshEffect(player, MobEffects.LUCK);
         }
      }
   }

   /**
    * Adds {@code effect} only when it is missing or nearly expired. Vanilla
    * {@link LivingEntity#addEffect(MobEffectInstance)} keeps a longer/stronger instance that
    * the player may already have (for example a Luck potion), so this never downgrades it.
    */
   private static void refreshEffect(LivingEntity living, Holder<MobEffect> effect) {
      MobEffectInstance current = living.getEffect(effect);

      if (current == null || current.getDuration() <= EFFECT_REFRESH_THRESHOLD_TICKS) {
         living.addEffect(new MobEffectInstance(effect, EFFECT_DURATION_TICKS, 0, false, false, false));
      }
   }

   /**
    * Emits a small burst of clover particles behind the boat while it is moving on water. Because the
    * particle is spawned on the logical server and broadcast through
    * {@link ServerLevel#sendParticles}, it appears for every tracking client (multiplayer
    * included) and is never spawned twice on the client.
    *
    * <p>The speed is measured from the boat's actual position change between server ticks, not
    * from {@link Entity#getDeltaMovement()}: a player-driven boat is simulated by the client and
    * only position-synced on the server ({@code ServerboundMoveVehiclePacket} handling calls
    * {@link Entity#move}), and {@code move} resets {@code getDeltaMovement()} to zero, so the
    * server-side delta movement of a ridden boat is always approximately zero.</p>
    */
   private void spawnCloverTrail(ServerLevel level) {
      double x = this.getX();
      double z = this.getZ();
      double deltaX = x - this.trailLastX;
      double deltaZ = z - this.trailLastZ;
      boolean moving = this.trailHasLast && deltaX * deltaX + deltaZ * deltaZ >= MIN_TRAIL_SPEED_SQR;
      this.trailLastX = x;
      this.trailLastZ = z;
      this.trailHasLast = true;

      if (!moving || !this.isInWater()) {
         return;
      }

      double yaw = Math.toRadians(this.getYRot());
      double backX = Math.sin(yaw) * TRAIL_OFFSET;
      double backZ = -Math.cos(yaw) * TRAIL_OFFSET;

      level.sendParticles(
         EMRegistry.CLOVER,
         x + backX,
         this.getY() + 0.1D,
         z + backZ,
         TRAIL_PARTICLE_COUNT,
         0.12D, 0.04D, 0.12D,
         0.0D
      );
   }
}
