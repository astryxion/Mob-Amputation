package com.astryxion.mobamputation.common.util;

import com.astryxion.mobamputation.common.Limb;
import com.astryxion.mobamputation.common.entity.GibEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.entity.monster.zombie.Husk;
import net.minecraft.world.entity.monster.skeleton.Stray;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class GibHelper {
   private GibHelper() {
   }

   public static Vec3 limbOrigin(LivingEntity living, Limb limb) {
      AABB bounds = living.getBoundingBox();
      double x = living.getX();
      double z = living.getZ();
      if (limb == Limb.HEAD) {
         return new Vec3(x, bounds.minY + (double)living.getEyeHeight(), z);
      } else {
         double yaw = Math.toRadians((double)living.yBodyRot);
         double y = limb.isLeg() ? bounds.minY + bounds.getYsize() * 0.36 : bounds.minY + bounds.getYsize() * 0.72;
         double offset = limb.isLeg() ? Math.max(0.14, (double)living.getBbWidth() * 0.22) : Math.max(0.28, (double)living.getBbWidth() * 0.52);
         double offsetX = Math.cos(yaw) * offset;
         double offsetZ = Math.sin(yaw) * offset;
         if (limb == Limb.RIGHT_ARM || limb == Limb.RIGHT_LEG) {
            offsetX *= (double)-1.0F;
            offsetZ *= (double)-1.0F;
         }

         return new Vec3(x + offsetX, y, z + offsetZ);
      }
   }

   public static Vec3 woundOrigin(LivingEntity living, Limb limb) {
      if (limb == Limb.HEAD && isSupportedAnimal(living)) {
         AABB bounds = living.getBoundingBox();
         float yawRadians = living.yBodyRot * ((float)Math.PI / 180F);
         double forwardOffset = living instanceof Chicken ? 0.1 : Math.max(0.18, (double)living.getBbWidth() * 0.32);
         double x = living.getX() - Math.sin((double)yawRadians) * forwardOffset;
         double z = living.getZ() + Math.cos((double)yawRadians) * forwardOffset;
         double y = bounds.minY + (living instanceof Chicken ? bounds.getYsize() * 0.56 : bounds.getYsize() * 0.68);
         return new Vec3(x, y, z);
      } else {
         return limbOrigin(living, limb);
      }
   }

   public static Vec3 launchVelocity(LivingEntity living, Limb limb) {
      double motionX = living.getDeltaMovement().x * 1.05;
      double motionY = living.getDeltaMovement().y * 1.05 + living.getRandom().nextDouble() * 0.2;
      double motionZ = living.getDeltaMovement().z * 1.05;
      if (limb == Limb.HEAD) {
         motionX *= 0.55;
         motionY *= 0.45;
         motionZ *= 0.55;
      } else {
         motionX += (living.getRandom().nextDouble() - (double)0.5F) * 0.06;
         motionZ += (living.getRandom().nextDouble() - (double)0.5F) * 0.06;
      }

      return new Vec3(motionX, motionY, motionZ);
   }

   public static float pitchSpin(LivingEntity living, Limb limb) {
      return limb == Limb.HEAD ? (living.getRandom().nextFloat() * 8.0F + 4.0F) * signed(living) : (living.getRandom().nextFloat() * 18.0F + 10.0F) * signed(living);
   }

   public static float yawSpin(LivingEntity living, Limb limb) {
      return limb == Limb.HEAD ? (living.getRandom().nextFloat() * 8.0F + 4.0F) * signed(living) : (living.getRandom().nextFloat() * 18.0F + 10.0F) * signed(living);
   }

   public static GibEntity.Appearance appearanceFor(LivingEntity living) {
      if (living instanceof WitherSkeleton) {
         return GibEntity.Appearance.WITHER_SKELETON;
      } else if (living instanceof Stray) {
         return GibEntity.Appearance.STRAY;
      } else if (living instanceof AbstractSkeleton) {
         return GibEntity.Appearance.SKELETON;
      } else if (living instanceof Player) {
         return GibEntity.Appearance.PLAYER;
      } else if (living instanceof Husk) {
         return GibEntity.Appearance.HUSK;
      } else if (living instanceof Drowned) {
         return GibEntity.Appearance.DROWNED;
      } else if (living instanceof ZombieVillager) {
         return GibEntity.Appearance.ZOMBIE_VILLAGER;
      } else if (living instanceof ZombifiedPiglin) {
         return GibEntity.Appearance.ZOMBIFIED_PIGLIN;
      } else if (living instanceof Zombie) {
         return GibEntity.Appearance.ZOMBIE;
      } else if (living instanceof Cow) {
         return GibEntity.Appearance.COW;
      } else if (living instanceof Pig) {
         return GibEntity.Appearance.PIG;
      } else if (living instanceof Sheep) {
         return GibEntity.Appearance.SHEEP;
      } else {
         return living instanceof Chicken ? GibEntity.Appearance.CHICKEN : GibEntity.Appearance.ZOMBIE;
      }
   }

   public static EquipmentSlot armEquipmentSlot(LivingEntity living, Limb limb) {
      boolean mainHandOnLeft = living.getMainArm() == HumanoidArm.LEFT;
      boolean leftArm = limb == Limb.LEFT_ARM;
      return leftArm == mainHandOnLeft ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
   }

   public static boolean canBleed(LivingEntity living) {
      return living instanceof Zombie || living instanceof Player || living instanceof Cow || living instanceof Pig || living instanceof Sheep || living instanceof Chicken;
   }

   public static boolean isSupportedAnimal(LivingEntity living) {
      return living instanceof Cow || living instanceof Pig || living instanceof Sheep || living instanceof Chicken;
   }

   private static float signed(LivingEntity living) {
      return living.getRandom().nextBoolean() ? 1.0F : -1.0F;
   }
}
