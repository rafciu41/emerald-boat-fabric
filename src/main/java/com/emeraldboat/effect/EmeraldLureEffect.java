package com.emeraldboat.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * The {@code emeraldboat:lure} benefit.
 *
 * <p>The effect itself has no payload: the actual fishing speed-up is applied by
 * {@code EnchantmentHelperMixin}, which adds a time reduction to
 * {@code EnchantmentHelper.getFishingTimeReduction(...)} while the angler has this effect.
 * That is the very same value vanilla's Lure enchantment feeds into, so it genuinely reduces
 * the fishing wait time. The colour is a "clover green" used for the (hidden) effect icon.</p>
 */
public class EmeraldLureEffect extends MobEffect {
   public static final int CLOVER_GREEN = 0x35C94A;

   public EmeraldLureEffect() {
      super(MobEffectCategory.BENEFICIAL, CLOVER_GREEN);
   }
}
