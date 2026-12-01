package com.emeraldboat.client;

import com.emeraldboat.EmeraldBoat;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/**
 * Renderer for {@code emeraldboat:emerald_boat}.
 *
 * <p>{@link BoatRenderer} derives the texture path from the model layer location it is given.
 * With the path {@code emerald_boat} it resolves
 * {@code emeraldboat:textures/entity/emerald_boat.png}, which is the green boat texture
 * shipped with the mod. The layer itself is baked from vanilla's
 * {@code BoatModel.createBoatModel} (registered in the client initializer), so the model is
 * exactly the vanilla boat geometry (the Blockbench file is the authoring source only).</p>
 */
public class EmeraldBoatRenderer extends BoatRenderer {
   public static final ModelLayerLocation BOAT_LAYER = new ModelLayerLocation(EmeraldBoat.id("emerald_boat"), "main");

   public EmeraldBoatRenderer(EntityRendererProvider.Context context) {
      super(context, BOAT_LAYER);
   }
}
