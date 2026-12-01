package com.emeraldboat;

import net.minecraft.resources.Identifier;

/**
 * Shared constants for the Emerald Boat mod.
 */
public final class EmeraldBoat {
   public static final String MOD_ID = "emeraldboat";

   private EmeraldBoat() {
   }

   public static Identifier id(String path) {
      return Identifier.fromNamespaceAndPath(MOD_ID, path);
   }
}
