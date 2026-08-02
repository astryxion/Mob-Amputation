package com.astryxion.mobamputation.common.core;

import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;
import com.astryxion.mobamputation.common.Limb;
import com.astryxion.mobamputation.common.entity.GibEntity;
import com.astryxion.mobamputation.common.network.MobAmputationNetwork;
import com.astryxion.mobamputation.common.packet.PacketDetachLimb;
import com.astryxion.mobamputation.common.util.GibHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.network.PacketDistributor;

@EventBusSubscriber(
   modid = "mobamputation",
   bus = Bus.FORGE
)
public final class EventHandlerServer {
   private static final UUID LEG_SPEED_MODIFIER_ID = UUID.fromString("37950609-8f5e-4d73-9dca-8ea690aa0ee4");
   private static final Map<LivingEntity, Integer> DETACHED_LIMBS = new IdentityHashMap();
   private static final Map<LivingEntity, Integer> HEADLESS_TIME = new IdentityHashMap();

   private EventHandlerServer() {
   }

   @SubscribeEvent
   public static void onLivingHurt(LivingHurtEvent event) {
      LivingEntity target = event.getEntity();
      if (!target.level().isClientSide() && target.isAlive() && !target.isBaby() && isSupported(target) && !(event.getAmount() <= 0.0F)) {
         DamageSource source = event.getSource();
         Entity directEntity = source.getDirectEntity();
         Entity attacker = source.getEntity();
         if (target != attacker && target != directEntity) {
            int detachedMask = (Integer)DETACHED_LIMBS.getOrDefault(target, 0);
            Optional<LimbHit> hit = findHit(target, source, detachedMask);
            if (!hit.isEmpty() && shouldDetach(attacker, directEntity, target, target.getRandom())) {
               detachLimb(target, ((LimbHit)hit.get()).limb());
            }
         }
      }
   }

   @SubscribeEvent
   public static void onStartTracking(PlayerEvent.StartTracking event) {
      Player var3 = event.getEntity();
      if (var3 instanceof ServerPlayer player) {
         Entity var8 = event.getTarget();
         if (var8 instanceof LivingEntity living) {
            int mask = (Integer)DETACHED_LIMBS.getOrDefault(living, 0);
            if (mask == 0) {
               return;
            }

            for(Limb limb : Limb.values()) {
               if ((mask & limb.bit()) != 0) {
                  MobAmputationNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new PacketDetachLimb(living.getId(), limb.ordinal()));
               }
            }

            return;
         }
      }

   }

   @SubscribeEvent
   public static void onEntityLeave(EntityLeaveLevelEvent event) {
      if (!event.getLevel().isClientSide()) {
         Entity var2 = event.getEntity();
         if (var2 instanceof LivingEntity) {
            LivingEntity living = (LivingEntity)var2;
            clearLegPenalty(living);
            DETACHED_LIMBS.remove(living);
            HEADLESS_TIME.remove(living);
         }
      }

   }

   @SubscribeEvent
   public static void onServerTick(TickEvent.ServerTickEvent event) {
      if (event.phase == Phase.END) {
         Iterator<Map.Entry<LivingEntity, Integer>> detachedIterator = DETACHED_LIMBS.entrySet().iterator();

         while(detachedIterator.hasNext()) {
            Map.Entry<LivingEntity, Integer> entry = (Map.Entry)detachedIterator.next();
            LivingEntity living = (LivingEntity)entry.getKey();
            if (!living.isAlive()) {
               clearLegPenalty(living);
               detachedIterator.remove();
               HEADLESS_TIME.remove(living);
            } else {
               updateLegPenalty(living, (Integer)entry.getValue());
            }
         }

         Iterator<Map.Entry<LivingEntity, Integer>> iterator = HEADLESS_TIME.entrySet().iterator();

         while(iterator.hasNext()) {
            Map.Entry<LivingEntity, Integer> entry = (Map.Entry)iterator.next();
            LivingEntity living = (LivingEntity)entry.getKey();
            if (!living.isAlive()) {
               iterator.remove();
            } else {
               int remaining = (Integer)entry.getValue() - 1;
               if (remaining <= 0) {
                  living.hurt(living.level().damageSources().genericKill(), 200.0F);
                  iterator.remove();
               } else {
                  entry.setValue(remaining);
               }
            }
         }

      }
   }

   @SubscribeEvent
   public static void onServerStopping(ServerStoppingEvent event) {
      DETACHED_LIMBS.clear();
      HEADLESS_TIME.clear();
   }

   private static boolean isSupported(LivingEntity living) {
      if (Config.isMobBlacklisted(living)) {
         return false;
      }

      return living instanceof Zombie || living instanceof AbstractSkeleton || (Boolean)Config.COMMON.playerGibs.get() && living instanceof Player || (Boolean)Config.COMMON.enableAnimalDecapitation.get() && isSupportedAnimal(living);
   }

   private static boolean shouldDetach(Entity attacker, Entity directEntity, LivingEntity target, RandomSource random) {
      int chance = (Integer)Config.COMMON.gibChance.get();
      if (directEntity instanceof Projectile projectile) {
         OptionalInt configuredChance = Config.getProjectileChance(projectile);
         if (!(Boolean)Config.COMMON.allowProjectileGibbing.get() && configuredChance.isEmpty()) {
            return false;
         }

         chance = configuredChance.orElse((Boolean)Config.COMMON.toolEffect.get() ? 33 : chance);
      } else {
         label47: {
            if (attacker instanceof LivingEntity living) {
               if ((Boolean)Config.COMMON.toolEffect.get()) {
                  OptionalInt configuredChance = AmputationRuleConfig.resolveChance(living.getMainHandItem());
                  chance = configuredChance.isPresent() ? configuredChance.getAsInt() : getToolChance(living.getMainHandItem(), chance);
                  break label47;
               }
            }

            if (attacker instanceof LivingEntity living) {
               OptionalInt configuredChance = AmputationRuleConfig.resolveChance(living.getMainHandItem());
               if (configuredChance.isPresent()) {
                  chance = configuredChance.getAsInt();
               }
            }
         }
      }

      if (isSupportedAnimal(target)) {
         chance = Math.min(100, chance * 2);
      }

      return chance > 0 && random.nextInt(100) < chance;
   }

   private static int getToolChance(ItemStack stack, int fallbackChance) {
      if (stack.isEmpty()) {
         return 0;
      } else if (!(stack.getItem() instanceof SwordItem) && !(stack.getItem() instanceof AxeItem)) {
         if (stack.getItem() instanceof PickaxeItem) {
            return 33;
         } else {
            return stack.getItem() instanceof ShovelItem ? 25 : fallbackChance;
         }
      } else {
         return 50;
      }
   }

   private static Optional<LimbHit> findHit(LivingEntity target, DamageSource source, int detachedMask) {
      TraceSegment trace = buildTrace(target, source);
      if (trace == null) {
         return Optional.empty();
      } else {
         LimbHit bestHit = null;
         double bestDistance = Double.MAX_VALUE;

         for(Limb limb : Limb.values()) {
            if ((detachedMask & limb.bit()) == 0 && isLimbEnabled(target, limb)) {
               AABB limbBox = getLimbBox(target, limb).inflate(0.08);
               Optional<Vec3> clipped = limbBox.clip(trace.start(), trace.end());
               if (!clipped.isEmpty() || limbBox.contains(trace.end())) {
                  Vec3 hitPos = (Vec3)clipped.orElse(trace.end());
                  double distance = trace.start().distanceToSqr(hitPos);
                  if (distance < bestDistance) {
                     bestDistance = distance;
                     bestHit = new LimbHit(limb);
                  }
               }
            }
         }

         return Optional.ofNullable(bestHit);
      }
   }

   private static boolean isLimbEnabled(LivingEntity target, Limb limb) {
      if (!isSupportedAnimal(target)) {
         boolean var10000;
         switch (limb) {
            case HEAD:
               var10000 = (Boolean)Config.COMMON.enableHeadAmputation.get();
               break;
            case LEFT_ARM:
            case RIGHT_ARM:
               var10000 = (Boolean)Config.COMMON.enableArmAmputation.get();
               break;
            case LEFT_LEG:
            case RIGHT_LEG:
               var10000 = (Boolean)Config.COMMON.enableLegAmputation.get();
               break;
            default:
               throw new IncompatibleClassChangeError();
         }

         return var10000;
      } else {
         return limb == Limb.HEAD && (Boolean)Config.COMMON.enableAnimalDecapitation.get();
      }
   }

   private static TraceSegment buildTrace(LivingEntity target, DamageSource source) {
      Entity directEntity = source.getDirectEntity();
      if (directEntity instanceof Projectile projectile) {
         Vec3 end = projectile.position();
         Vec3 start = end.subtract(projectile.getDeltaMovement());
         if (start.distanceToSqr(end) < 1.0E-4) {
            Entity var12 = source.getEntity();
            if (var12 instanceof LivingEntity) {
               LivingEntity attacker = (LivingEntity)var12;
               start = attacker.getEyePosition();
            }
         }

         return new TraceSegment(start, end);
      } else {
         Entity sourceEntity = source.getEntity();
         if (sourceEntity instanceof LivingEntity attacker) {
            Vec3 start = attacker.getEyePosition();
            double reach = Math.max((double)3.0F, start.distanceTo(target.getBoundingBox().getCenter()) + (double)1.0F);
            Vec3 traceEnd = start.add(attacker.getLookAngle().scale(reach));
            return new TraceSegment(start, traceEnd);
         } else {
            return null;
         }
      }
   }

   private static AABB getLimbBox(LivingEntity living, Limb limb) {
      AABB bounds = living.getBoundingBox();
      double centerX = living.getX();
      double centerZ = living.getZ();
      if (isSupportedAnimal(living)) {
         double headRadius = headRadiusForAnimal(living);
         double headY = bounds.minY + bounds.getYsize() * headHeightFactorForAnimal(living);
         return new AABB(centerX - headRadius, headY - headRadius, centerZ - headRadius, centerX + headRadius, headY + headRadius, centerZ + headRadius);
      } else if (limb == Limb.HEAD) {
         double headRadius = Math.max(0.24, (double)living.getBbWidth() * 0.45);
         double headY = bounds.minY + (double)living.getEyeHeight() - 0.1;
         return new AABB(centerX - headRadius, headY - headRadius, centerZ - headRadius, centerX + headRadius, headY + headRadius, centerZ + headRadius);
      } else {
         double lateralOffset = Math.max(0.28, (double)living.getBbWidth() * 0.55);
         double yaw = Math.toRadians((double)living.yBodyRot);
         double offsetX = Math.cos(yaw) * lateralOffset;
         double offsetZ = Math.sin(yaw) * lateralOffset;
         if (limb == Limb.RIGHT_ARM) {
            offsetX *= (double)-1.0F;
            offsetZ *= (double)-1.0F;
         }

         if (limb.isLeg()) {
            double legOffset = Math.max(0.14, (double)living.getBbWidth() * 0.22);
            double legOffsetX = Math.cos(yaw) * legOffset;
            double legOffsetZ = Math.sin(yaw) * legOffset;
            if (limb == Limb.RIGHT_LEG) {
               legOffsetX *= (double)-1.0F;
               legOffsetZ *= (double)-1.0F;
            }

            double legMinY = bounds.minY + bounds.getYsize() * 0.02;
            double legMaxY = bounds.minY + bounds.getYsize() * 0.52;
            return new AABB(centerX + legOffsetX - 0.18, legMinY, centerZ + legOffsetZ - 0.18, centerX + legOffsetX + 0.18, legMaxY, centerZ + legOffsetZ + 0.18);
         } else {
            double armY = bounds.minY + bounds.getYsize() * 0.68;
            return new AABB(centerX + offsetX - 0.18, armY - 0.34, centerZ + offsetZ - 0.18, centerX + offsetX + 0.18, armY + 0.34, centerZ + offsetZ + 0.18);
         }
      }
   }

   private static boolean isSupportedAnimal(LivingEntity living) {
      return living instanceof Cow || living instanceof Pig || living instanceof Sheep || living instanceof Chicken;
   }

   private static double headRadiusForAnimal(LivingEntity living) {
      if (living instanceof Chicken) {
         return 0.18;
      } else {
         return living instanceof Cow ? 0.34 : 0.28;
      }
   }

   private static double headHeightFactorForAnimal(LivingEntity living) {
      if (living instanceof Chicken) {
         return 0.72;
      } else {
         return living instanceof Cow ? 0.76 : 0.74;
      }
   }

   private static void detachLimb(LivingEntity living, Limb limb) {
      int currentMask = (Integer)DETACHED_LIMBS.getOrDefault(living, 0);
      if ((currentMask & limb.bit()) == 0) {
         DETACHED_LIMBS.put(living, currentMask | limb.bit());
         if (limb.isArm()) {
            EquipmentSlot slot = GibHelper.armEquipmentSlot(living, limb);
            living.setItemSlot(slot, ItemStack.EMPTY);
            if (slot == EquipmentSlot.MAINHAND && living instanceof AbstractSkeleton) {
               AbstractSkeleton skeleton = (AbstractSkeleton)living;
               skeleton.reassessWeaponGoal();
            }
         } else if (limb == Limb.HEAD && !(living instanceof Player)) {
            int delayTicks = Config.getHeadlessDeathDelayTicks(isSupportedAnimal(living));
            if ((Boolean)Config.COMMON.headlessDeath.get() && delayTicks > 0) {
               HEADLESS_TIME.putIfAbsent(living, delayTicks);
            }
         }

         updateLegPenalty(living, currentMask | limb.bit());
         living.level().addFreshEntity(new GibEntity(living.level(), living, limb));
         MobAmputationNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> living), new PacketDetachLimb(living.getId(), limb.ordinal()));
      }
   }

   private static void updateLegPenalty(LivingEntity living, int mask) {
      if (!(living instanceof Player)) {
         AttributeInstance movementSpeed = living.getAttribute(Attributes.MOVEMENT_SPEED);
         if (movementSpeed != null) {
            int missingLegs = countMissingLegs(mask);
            double penalty = missingLegs >= 2 ? -0.35 : (missingLegs == 1 ? (double)-0.25F : (double)0.0F);
            AttributeModifier existing = movementSpeed.getModifier(LEG_SPEED_MODIFIER_ID);
            if (existing != null) {
               movementSpeed.removeModifier(existing);
            }

            if (penalty != (double)0.0F) {
               movementSpeed.addTransientModifier(new AttributeModifier(LEG_SPEED_MODIFIER_ID, "mobamputation_leg_penalty", penalty, Operation.MULTIPLY_TOTAL));
            }

         }
      }
   }

   private static void clearLegPenalty(LivingEntity living) {
      AttributeInstance movementSpeed = living.getAttribute(Attributes.MOVEMENT_SPEED);
      if (movementSpeed != null) {
         AttributeModifier existing = movementSpeed.getModifier(LEG_SPEED_MODIFIER_ID);
         if (existing != null) {
            movementSpeed.removeModifier(existing);
         }

      }
   }

   private static int countMissingLegs(int mask) {
      int count = 0;
      if ((mask & Limb.LEFT_LEG.bit()) != 0) {
         ++count;
      }

      if ((mask & Limb.RIGHT_LEG.bit()) != 0) {
         ++count;
      }

      return count;
   }

   private static record TraceSegment(Vec3 start, Vec3 end) {
   }

   private static record LimbHit(Limb limb) {
   }
}
