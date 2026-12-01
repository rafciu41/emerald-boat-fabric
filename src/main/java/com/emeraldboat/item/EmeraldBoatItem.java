package com.emeraldboat.item;

import com.emeraldboat.entity.EmeraldBoatEntity;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The {@code emeraldboat:emerald_boat} item. Placing it spawns an
 * {@link EmeraldBoatEntity}; the placement logic mirrors vanilla's boat item so the boat is
 * dropped exactly like a normal boat would be.
 */
public class EmeraldBoatItem extends Item {
   private static final Predicate<Entity> ENTITY_PREDICATE = EntitySelector.NO_SPECTATORS.and(Entity::isPickable);

   public EmeraldBoatItem(Properties properties) {
      super(properties);
   }

   @Override
   public InteractionResult use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      BlockHitResult hitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);

      if (hitResult.getType() == HitResult.Type.MISS) {
         return InteractionResult.PASS;
      }

      Vec3 view = player.getViewVector(1.0F);
      List<Entity> nearby = level.getEntities(player, player.getBoundingBox().expandTowards(view.scale(5.0D)).inflate(1.0D), ENTITY_PREDICATE);

      if (!nearby.isEmpty()) {
         Vec3 eye = player.getEyePosition();

         for (Entity entity : nearby) {
            if (entity.getBoundingBox().inflate(entity.getPickRadius()).contains(eye)) {
               return InteractionResult.PASS;
            }
         }
      }

      if (hitResult.getType() != HitResult.Type.BLOCK) {
         return InteractionResult.PASS;
      }

      EmeraldBoatEntity boat = new EmeraldBoatEntity(level, hitResult.getLocation());
      boat.yRotO = player.yRotO;
      boat.setYRot(player.getYRot());

      if (!level.noCollision(boat, boat.getBoundingBox().inflate(-0.1D))) {
         return InteractionResult.FAIL;
      }

      if (!level.isClientSide()) {
         level.addFreshEntity(boat);
         level.gameEvent(player, GameEvent.ENTITY_PLACE, hitResult.getLocation());

         if (!player.getAbilities().instabuild) {
            stack.shrink(1);
         }
      }

      player.awardStat(Stats.ITEM_USED.get(this));
      return InteractionResult.SUCCESS_SERVER;
   }
}
