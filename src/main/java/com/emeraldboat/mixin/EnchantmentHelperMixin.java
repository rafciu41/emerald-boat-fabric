package com.emeraldboat.mixin;

import com.emeraldboat.EMRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Makes the custom {@code emeraldboat:lure} effect genuinely speed up fishing.
 *
 * <p>When a fishing rod is cast, vanilla computes the {@code lureSpeed} as
 * {@code (int) (EnchantmentHelper.getFishingTimeReduction(...) * 20)} and subtracts it from
 * the hook's countdown each tick. That helper returns the reduction in <em>seconds</em>, and
 * vanilla's own Lure enchantment feeds it through the same
 * {@code minecraft:fishing_time_reduction} value. Adding to that return value while the
 * angler has {@code emeraldboat:lure} therefore reduces the wait time using the exact vanilla
 * code path (no field writes, no final-state hacks).</p>
 *
 * <p>The bonus is applied for any {@link LivingEntity} holding the effect; in practice it is
 * only ever granted to the player riding an Emerald Boat.</p>
 */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {
   /**
    * Seconds of fishing-time reduction granted by {@code emeraldboat:lure}. Vanilla's Lure
    * enchantment returns 5/10/15 seconds for levels I/II/III; this matches Lure III.
    */
   private static final float EMERALD_LURE_TIME_REDUCTION_SECONDS = 15.0F;

   @Inject(
      method = "getFishingTimeReduction",
      at = @At("RETURN"),
      cancellable = true
   )
   private static void emeraldboat$applyRiderLure(
      ServerLevel level,
      ItemStack stack,
      Entity entity,
      CallbackInfoReturnable<Float> cir
   ) {
      if (entity instanceof LivingEntity living && living.hasEffect(EMRegistry.LURE)) {
         cir.setReturnValue(cir.getReturnValueF() + EMERALD_LURE_TIME_REDUCTION_SECONDS);
      }
   }
}
