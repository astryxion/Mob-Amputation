package com.astryxion.mobamputation.common;

import net.minecraft.network.chat.Component;

public enum Limb {
   HEAD(1),
   LEFT_ARM(2),
   RIGHT_ARM(4),
   LEFT_LEG(8),
   RIGHT_LEG(16);

   private final int bit;

   private Limb(int bit) {
      this.bit = bit;
   }

   public int bit() {
      return this.bit;
   }

   public boolean isArm() {
      return this == LEFT_ARM || this == RIGHT_ARM;
   }

   public boolean isLeg() {
      return this == LEFT_LEG || this == RIGHT_LEG;
   }

   public Component displayName() {
      if (this == HEAD) {
         return Component.translatable("mobamputation.limb.head");
      } else {
         return this.isArm() ? Component.translatable("mobamputation.limb.arm") : Component.translatable("mobamputation.limb.leg");
      }
   }

   public static Limb fromIndex(int index) {
      return index >= 0 && index < values().length ? values()[index] : null;
   }

   // $FF: synthetic method
   private static Limb[] $values() {
      return new Limb[]{HEAD, LEFT_ARM, RIGHT_ARM, LEFT_LEG, RIGHT_LEG};
   }
}
