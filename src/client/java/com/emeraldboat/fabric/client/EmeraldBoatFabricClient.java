package com.emeraldboat.fabric.client;

import com.emeraldboat.EMRegistry;
import com.emeraldboat.client.EmeraldBoatRenderer;
import com.emeraldboat.client.particle.CloverParticle;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.object.boat.BoatModel;

/**
 * Client entrypoint. Keeps every rendering-only registration out of the common source set.
 */
public class EmeraldBoatFabricClient implements ClientModInitializer {
   @Override
   public void onInitializeClient() {
      // Minecraft 26.3 makes the vanilla EntityRenderers.register private, so the Fabric
      // EntityRendererRegistry is used instead (same behaviour, same registry).
      EntityRendererRegistry.register(EMRegistry.ENTITY_TYPE, EmeraldBoatRenderer::new);

      // Bake the vanilla boat geometry under the emeraldboat:emerald_boat layer.
      ModelLayerRegistry.registerModelLayer(EmeraldBoatRenderer.BOAT_LAYER, BoatModel::createBoatModel);

      // Register the clover particle provider against the custom particle type.
      ParticleProviderRegistry.getInstance().register(EMRegistry.CLOVER, new CloverParticle.Provider());
   }
}
