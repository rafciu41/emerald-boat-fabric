package com.emeraldboat.mixin;

import com.emeraldboat.entity.EmeraldBoatEntity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Gives the Emerald Boat its 3x water speed.
 *
 * <p>The forward thrust of a boat is computed in the <em>private</em>
 * {@code AbstractBoat.controlBoat()} method as
 * {@code setDeltaMovement(getDeltaMovement().add(sin(-yRot) * f, 0, cos(yRot) * f))}. Because
 * the velocity is damped every tick by {@code floatBoat()} (horizontal friction 0.9 in water),
 * the terminal speed is {@code f / 0.1}. Scaling the impulse {@code f} by 3 therefore scales
 * both the acceleration and the terminal speed by exactly 3, instead of naively multiplying a
 * single movement value.</p>
 *
 * <p>{@code controlBoat()} only ever runs on the logical client (it is invoked inside the
 * {@code level.isClientSide()} branch of {@code AbstractBoat.tick()}), which matches the
 * client-authoritative boat movement; the server simply mirrors the client's position. The
 * scaling is additionally scoped to instances of {@link EmeraldBoatEntity} whose status is
 * {@link AbstractBoat.Status#IN_WATER}, so vanilla boats and the Emerald Boat's land handling
 * are left completely untouched.</p>
 */
@Mixin(AbstractBoat.class)
public abstract class AbstractBoatMixin {
   private static final double EMERALD_SPEED_MULTIPLIER = 3.0D;

   @Shadow
   private AbstractBoat.Status status;

   @ModifyArg(
      method = "controlBoat",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/phys/Vec3;add(DDD)Lnet/minecraft/world/phys/Vec3;"
      ),
      index = 0
   )
   private double emeraldboat$scaleForwardX(double original) {
      return this.emeraldboat$scaleImpulse(original);
   }

   @ModifyArg(
      method = "controlBoat",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/phys/Vec3;add(DDD)Lnet/minecraft/world/phys/Vec3;"
      ),
      index = 2
   )
   private double emeraldboat$scaleForwardZ(double original) {
      return this.emeraldboat$scaleImpulse(original);
   }

   private double emeraldboat$scaleImpulse(double original) {
      if ((Object)this instanceof EmeraldBoatEntity && this.status == AbstractBoat.Status.IN_WATER) {
         return original * EMERALD_SPEED_MULTIPLIER;
      }

      return original;
   }
}
