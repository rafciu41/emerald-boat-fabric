package com.emeraldboat.client.particle;

import net.fabricmc.fabric.api.client.particle.v1.FabricSpriteSet;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;

/**
 * The {@code emeraldboat:clover} particle: a small green clover puff that drifts up and fades
 * out. It is a plain particle-atlas quad particle, like vanilla's own sparkle particles.
 */
public class CloverParticle extends SingleQuadParticle {
   private CloverParticle(
      ClientLevel level,
      double x,
      double y,
      double z,
      double xSpeed,
      double ySpeed,
      double zSpeed,
      TextureAtlasSprite sprite
   ) {
      super(level, x, y, z, 0.0D, 0.0D, 0.0D, sprite);
      this.setSize(0.02F, 0.02F);
      this.quadSize *= 0.6F;
      this.lifetime = 30 + this.random.nextInt(20);
      this.gravity = -0.01F;
      this.friction = 0.96F;
      this.xd = xSpeed * 0.2D;
      this.yd = ySpeed * 0.2D + 0.01D;
      this.zd = zSpeed * 0.2D;
   }

   /**
    * The particle atlas is rendered through the opaque particle layer (this is what every
    * vanilla particle-atlas sprite, including translucent ones such as the flame or bubble,
    * uses), so the clover matches the vanilla look.
    */
   @Override
   public SingleQuadParticle.Layer getLayer() {
      return SingleQuadParticle.Layer.OPAQUE;
   }

   @Override
   public float getQuadSize(float partialTick) {
      float progress = (float)this.age / (float)this.lifetime;
      return this.quadSize * (1.0F - progress * 0.5F);
   }

   /** Wires the sprite from the particle atlas into the particle instances. */
   public static class Provider implements ParticleProviderRegistry.PendingParticleProvider<SimpleParticleType> {
      @Override
      public ParticleProvider<SimpleParticleType> create(FabricSpriteSet sprites) {
         return (type, level, x, y, z, xSpeed, ySpeed, zSpeed, random) ->
            new CloverParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, sprites.get(random));
      }
   }
}
