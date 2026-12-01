package com.emeraldboat.fabric;

import com.emeraldboat.EMRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;

/**
 * Common mod entrypoint: forces registration and places the Emerald Boat in the vanilla
 * "Tools &amp; Utilities" tab (the same tab vanilla boats live in).
 */
public class EmeraldBoatFabric implements ModInitializer {
   // CreativeModeTabs.TOOLS_AND_UTILITIES is private in 26.3, so the equivalent key is
   // rebuilt from the vanilla tab id.
   private static final ResourceKey<CreativeModeTab> TOOLS_AND_UTILITIES =
      ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace("tools_and_utilities"));

   @Override
   public void onInitialize() {
      EMRegistry.register();
      CreativeModeTabEvents.modifyOutputEvent(TOOLS_AND_UTILITIES).register(output -> output.accept(EMRegistry.EMERALD_BOAT_ITEM));
   }
}
