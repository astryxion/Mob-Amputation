package com.astryxion.mobamputation.client.core;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import com.astryxion.mobamputation.common.Limb;
import com.astryxion.mobamputation.common.core.Config;
import com.astryxion.mobamputation.common.entity.GibEntity;
import com.astryxion.mobamputation.common.init.ModParticles;
import com.astryxion.mobamputation.common.util.GibHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.animal.chicken.ChickenModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.animal.sheep.SheepFurModel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.SheepWoolLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import com.mojang.blaze3d.vertex.PoseStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = "mobamputation", value = Dist.CLIENT)
public final class EventHandlerClient {
   private static final float DOUBLE_LEG_AMPUTATION_BODY_DROP = 0.84375F;
   private static final float DOUBLE_LEG_AMPUTATION_DROP_GRAVITY = 0.04F;
   private static final Map<Integer, DetachedState> DETACHED_STATES = new HashMap();
   private static final Map<Integer, VisibilitySnapshot> VISIBILITY_SNAPSHOTS = new HashMap();
   private static final Map<Integer, List<PartVisibility>> ANIMAL_PART_SNAPSHOTS = new HashMap();
   private static final IdentityHashMap<LivingEntityRenderState, Integer> RENDER_STATE_ENTITY_IDS = new IdentityHashMap<>();
   private static Field[] quadrupedPartFields;
   private static Field[] chickenPartFields;
   private static Field sheepFurLayerModelField;
   private static Field rendererLayersField;
   private static final int QUADRUPED_HEAD = 0;
   private static final int QUADRUPED_RIGHT_HIND_LEG = 2;
   private static final int QUADRUPED_LEFT_HIND_LEG = 3;
   private static final int QUADRUPED_RIGHT_FRONT_LEG = 4;
   private static final int QUADRUPED_LEFT_FRONT_LEG = 5;
   private static final int CHICKEN_HEAD = 0;
   private static final int CHICKEN_RIGHT_LEG = 2;
   private static final int CHICKEN_LEFT_LEG = 3;
   private static final int CHICKEN_RIGHT_WING = 4;
   private static final int CHICKEN_LEFT_WING = 5;
   private static final int CHICKEN_BEAK = 6;
   private static final int CHICKEN_RED_THING = 7;
   private static int currentRenderEntityId = Integer.MIN_VALUE;

   private EventHandlerClient() {
   }

   @SubscribeEvent
   public static void onClientTickPreEvent(ClientTickEvent.Pre event) {
      RENDER_STATE_ENTITY_IDS.clear();
   }

   @SubscribeEvent
   public static void onClientTickEvent(ClientTickEvent.Post event) {
      onClientTick();
   }

   public static void rememberRenderStateEntity(LivingEntityRenderState state, int entityId) {
      RENDER_STATE_ENTITY_IDS.put(state, entityId);
   }

   public static void applyDetachedVisibilityAfterSetupAnim(EntityModel<?> model, LivingEntityRenderState renderState) {
      Integer entityId = RENDER_STATE_ENTITY_IDS.get(renderState);
      if (entityId == null) {
         return;
      }

      DetachedState state = DETACHED_STATES.get(entityId);
      if (model instanceof HumanoidModel<?> humanoidModel) {
         resetHumanoidVisibility(humanoidModel);
         if (state != null && state.mask != 0) {
            hideHumanoidDetachedParts(humanoidModel, state);
         }
      } else if (model instanceof QuadrupedModel<?> quadrupedModel) {
         resetQuadrupedVisibility(quadrupedModel);
         LivingEntity living = livingFromId(entityId);
         if (living instanceof Sheep) {
            QuadrupedModel<?> furModel = sheepFurModel(living);
            if (furModel != null) {
               resetQuadrupedVisibility(furModel);
            }
         }

         if (state != null && state.mask != 0) {
            hideQuadrupedDetachedParts(quadrupedModel, state, living);
         }
      } else if (model instanceof ChickenModel chickenModel) {
         resetChickenVisibility(chickenModel);
         if (state != null && state.mask != 0) {
            hideChickenDetachedParts(chickenModel, state);
         }
      }
   }

   private static LivingEntity livingFromId(int entityId) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level == null) {
         return null;
      } else {
         Entity entity = minecraft.level.getEntity(entityId);
         return entity instanceof LivingEntity living ? living : null;
      }
   }

   private static void hideHumanoidDetachedParts(HumanoidModel<?> humanoidModel, DetachedState state) {
      if ((state.mask & Limb.HEAD.bit()) != 0) {
         humanoidModel.head.visible = false;
         humanoidModel.hat.visible = false;
      }

      if ((state.mask & Limb.LEFT_ARM.bit()) != 0) {
         humanoidModel.leftArm.visible = false;
      }

      if ((state.mask & Limb.RIGHT_ARM.bit()) != 0) {
         humanoidModel.rightArm.visible = false;
      }

      if ((state.mask & Limb.LEFT_LEG.bit()) != 0) {
         humanoidModel.leftLeg.visible = false;
      }

      if ((state.mask & Limb.RIGHT_LEG.bit()) != 0) {
         humanoidModel.rightLeg.visible = false;
      }
   }

   private static void hideQuadrupedDetachedParts(QuadrupedModel<?> model, DetachedState state, LivingEntity living) {
      if ((state.mask & Limb.HEAD.bit()) != 0) {
         setQuadrupedPartVisible(model, living, QUADRUPED_HEAD, false);
      }

      if ((state.mask & Limb.LEFT_ARM.bit()) != 0) {
         setQuadrupedPartVisible(model, living, QUADRUPED_LEFT_FRONT_LEG, false);
      }

      if ((state.mask & Limb.RIGHT_ARM.bit()) != 0) {
         setQuadrupedPartVisible(model, living, QUADRUPED_RIGHT_FRONT_LEG, false);
      }

      if ((state.mask & Limb.LEFT_LEG.bit()) != 0) {
         setQuadrupedPartVisible(model, living, QUADRUPED_LEFT_HIND_LEG, false);
      }

      if ((state.mask & Limb.RIGHT_LEG.bit()) != 0) {
         setQuadrupedPartVisible(model, living, QUADRUPED_RIGHT_HIND_LEG, false);
      }
   }

   private static void hideChickenDetachedParts(ChickenModel model, DetachedState state) {
      if ((state.mask & Limb.HEAD.bit()) != 0) {
         setChickenPartVisible(model, CHICKEN_HEAD, false);
         setChickenPartVisible(model, CHICKEN_BEAK, false);
         setChickenPartVisible(model, CHICKEN_RED_THING, false);
      }

      if ((state.mask & Limb.LEFT_ARM.bit()) != 0) {
         setChickenPartVisible(model, CHICKEN_LEFT_WING, false);
      }

      if ((state.mask & Limb.RIGHT_ARM.bit()) != 0) {
         setChickenPartVisible(model, CHICKEN_RIGHT_WING, false);
      }

      if ((state.mask & Limb.LEFT_LEG.bit()) != 0) {
         setChickenPartVisible(model, CHICKEN_LEFT_LEG, false);
      }

      if ((state.mask & Limb.RIGHT_LEG.bit()) != 0) {
         setChickenPartVisible(model, CHICKEN_RIGHT_LEG, false);
      }
   }

   private static void resetQuadrupedVisibility(QuadrupedModel<?> model) {
      setQuadrupedPartVisible(model, null, QUADRUPED_HEAD, true);
      setQuadrupedPartVisible(model, null, QUADRUPED_RIGHT_HIND_LEG, true);
      setQuadrupedPartVisible(model, null, QUADRUPED_LEFT_HIND_LEG, true);
      setQuadrupedPartVisible(model, null, QUADRUPED_RIGHT_FRONT_LEG, true);
      setQuadrupedPartVisible(model, null, QUADRUPED_LEFT_FRONT_LEG, true);
   }

   private static void resetChickenVisibility(ChickenModel model) {
      setChickenPartVisible(model, CHICKEN_HEAD, true);
      setChickenPartVisible(model, CHICKEN_RIGHT_LEG, true);
      setChickenPartVisible(model, CHICKEN_LEFT_LEG, true);
      setChickenPartVisible(model, CHICKEN_RIGHT_WING, true);
      setChickenPartVisible(model, CHICKEN_LEFT_WING, true);
      setChickenPartVisible(model, CHICKEN_BEAK, true);
      setChickenPartVisible(model, CHICKEN_RED_THING, true);
   }

   private static void setQuadrupedPartVisible(QuadrupedModel<?> model, LivingEntity living, int partIndex, boolean visible) {
      ModelPart part = quadrupedPart(model, partIndex);
      if (part != null) {
         part.visible = visible;
      }

      if (living instanceof Sheep) {
         QuadrupedModel<?> furModel = sheepFurModel(living);
         if (furModel != null) {
            ModelPart furPart = quadrupedPart(furModel, partIndex);
            if (furPart != null) {
               furPart.visible = visible;
            }
         }
      }
   }

   private static void setChickenPartVisible(ChickenModel model, int partIndex, boolean visible) {
      ModelPart part = chickenPart(model, partIndex);
      if (part != null) {
         part.visible = visible;
      }
   }


   @SubscribeEvent
   public static void onLogoutEvent(ClientPlayerNetworkEvent.LoggingOut event) {
      onLogout();
   }

   public static boolean isHeadDetached(int entityId) {
      DetachedState state = (DetachedState)DETACHED_STATES.get(entityId);
      return state != null && (state.mask & Limb.HEAD.bit()) != 0;
   }

   public static int currentRenderEntityId() {
      return currentRenderEntityId;
   }

   public static void applyDetachedArmorVisibility(HumanoidModel<?> model, int entityId) {
      DetachedState state = (DetachedState)DETACHED_STATES.get(entityId);
      if (state != null && state.mask != 0) {
         if ((state.mask & Limb.HEAD.bit()) != 0) {
            model.head.visible = false;
            model.hat.visible = false;
         }

         if ((state.mask & Limb.LEFT_ARM.bit()) != 0) {
            model.leftArm.visible = false;
         }

         if ((state.mask & Limb.RIGHT_ARM.bit()) != 0) {
            model.rightArm.visible = false;
         }

         if ((state.mask & Limb.LEFT_LEG.bit()) != 0) {
            model.leftLeg.visible = false;
         }

         if ((state.mask & Limb.RIGHT_LEG.bit()) != 0) {
            model.rightLeg.visible = false;
         }
      }
   }

   private static boolean isEntityDetached(int entityId) {
      DetachedState state = (DetachedState)DETACHED_STATES.get(entityId);
      return state != null && state.mask != 0;
   }

   public static void handleDetachPacket(int entityId, int limbId) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level != null) {
         Limb limb = Limb.fromIndex(limbId);
         Entity entity = minecraft.level.getEntity(entityId);
         if (limb != null && entity instanceof LivingEntity) {
            LivingEntity living = (LivingEntity)entity;
            if (!(living instanceof LocalPlayer)) {
               if (living instanceof Player && !(Boolean)Config.CLIENT.showPlayerGibs.get()) {
                  return;
               }

               DetachedState state = (DetachedState)DETACHED_STATES.computeIfAbsent(entityId, (ignored) -> new DetachedState());
               if ((state.mask & limb.bit()) != 0) {
                  return;
               }

               state.mask |= limb.bit();
               if (state.hasBothLegsDetached() && !state.collapseStarted) {
                  state.startCollapse();
               }

               spawnBlood(living, GibHelper.woundOrigin(living, limb), (Integer)Config.CLIENT.bloodCount.get());
               return;
            }
         }

      }
   }

   public static void onRenderLivingPre(LivingEntityRenderer<?, ?, ?> renderer, LivingEntity living, PoseStack poseStack, float partialTick, LivingEntityRenderState renderState) {
      currentRenderEntityId = living.getId();
      DetachedState state = (DetachedState)DETACHED_STATES.get(living.getId());
      if (state != null && state.mask != 0) {
         EntityModel<?> model = renderer.getModel();
         if (model instanceof QuadrupedModel<?> quadrupedModel) {
            applyQuadrupedDetachedParts(poseStack, partialTick, state, living, quadrupedModel);
         } else if (model instanceof ChickenModel chickenModel) {
            applyChickenDetachedParts(poseStack, partialTick, state, living, chickenModel);
         } else if (model instanceof HumanoidModel) {
               HumanoidModel<?> humanoidModel = (HumanoidModel)model;
               boolean var30 = humanoidModel.head.visible;
               boolean hatVisible = humanoidModel.hat.visible;
               boolean leftArmVisible = humanoidModel.leftArm.visible;
               boolean rightArmVisible = humanoidModel.rightArm.visible;
               boolean leftLegVisible = humanoidModel.leftLeg.visible;
               boolean rightLegVisible = humanoidModel.rightLeg.visible;
               ItemStack hiddenHeadItem = ItemStack.EMPTY;
               ItemStack hiddenMainHandItem = ItemStack.EMPTY;
               ItemStack hiddenOffhandItem = ItemStack.EMPTY;
               boolean headItemHidden = false;
               boolean mainHandItemHidden = false;
               boolean offhandItemHidden = false;
               float bodyXRot = humanoidModel.body.xRot;
               float leftArmXRot = humanoidModel.leftArm.xRot;
               float rightArmXRot = humanoidModel.rightArm.xRot;
               float headY = humanoidModel.head.y;
               float bodyY = humanoidModel.body.y;
               float leftArmY = humanoidModel.leftArm.y;
               float rightArmY = humanoidModel.rightArm.y;
               float headXRot = humanoidModel.head.xRot;
               float headZ = humanoidModel.head.z;
               float bodyZ = humanoidModel.body.z;
               float leftArmZ = humanoidModel.leftArm.z;
               float rightArmZ = humanoidModel.rightArm.z;
               if ((state.mask & Limb.HEAD.bit()) != 0) {
                  humanoidModel.head.visible = false;
                  humanoidModel.hat.visible = false;

                  ItemStack headItem = living.getItemBySlot(EquipmentSlot.HEAD);
                  if (!headItem.isEmpty()) {
                     hiddenHeadItem = headItem.copy();
                     living.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
                     headItemHidden = true;
                  }
               }

               if ((state.mask & Limb.LEFT_ARM.bit()) != 0) {
                  humanoidModel.leftArm.visible = false;
                  EquipmentSlot slot = armEquipmentSlot(living, Limb.LEFT_ARM);
                  if (slot == EquipmentSlot.MAINHAND) {
                     ItemStack mainHandItem = living.getItemBySlot(EquipmentSlot.MAINHAND);
                     if (!mainHandItem.isEmpty()) {
                        hiddenMainHandItem = mainHandItem.copy();
                        living.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                        mainHandItemHidden = true;
                     }
                  } else {
                     ItemStack offhandItem = living.getItemBySlot(EquipmentSlot.OFFHAND);
                     if (!offhandItem.isEmpty()) {
                        hiddenOffhandItem = offhandItem.copy();
                        living.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
                        offhandItemHidden = true;
                     }
                  }
               }

               if ((state.mask & Limb.RIGHT_ARM.bit()) != 0) {
                  humanoidModel.rightArm.visible = false;
                  EquipmentSlot slot = armEquipmentSlot(living, Limb.RIGHT_ARM);
                  if (slot == EquipmentSlot.MAINHAND) {
                     ItemStack mainHandItem = living.getItemBySlot(EquipmentSlot.MAINHAND);
                     if (!mainHandItem.isEmpty()) {
                        hiddenMainHandItem = mainHandItem.copy();
                        living.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                        mainHandItemHidden = true;
                     }
                  } else {
                     ItemStack offhandItem = living.getItemBySlot(EquipmentSlot.OFFHAND);
                     if (!offhandItem.isEmpty()) {
                        hiddenOffhandItem = offhandItem.copy();
                        living.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
                        offhandItemHidden = true;
                     }
                  }
               }

               if ((state.mask & Limb.LEFT_LEG.bit()) != 0) {
                  humanoidModel.leftLeg.visible = false;
               }

               if ((state.mask & Limb.RIGHT_LEG.bit()) != 0) {
                  humanoidModel.rightLeg.visible = false;
               }

               if ((state.mask & Limb.LEFT_LEG.bit()) != 0 && (state.mask & Limb.RIGHT_LEG.bit()) != 0) {
                  poseStack.translate((double)0.0F, (double)(-state.collapseDrop(partialTick)), (double)0.0F);
               }

               VisibilitySnapshot snapshot = new VisibilitySnapshot(var30, hatVisible, leftArmVisible, rightArmVisible, leftLegVisible, rightLegVisible, hiddenHeadItem, headItemHidden, hiddenMainHandItem, mainHandItemHidden, hiddenOffhandItem, offhandItemHidden, bodyXRot, leftArmXRot, rightArmXRot, headY, bodyY, leftArmY, rightArmY, headXRot, headZ, bodyZ, leftArmZ, rightArmZ);
               VISIBILITY_SNAPSHOTS.put(living.getId(), snapshot);
               applyDetachedRenderStateItems(renderState, state, living);
         }
      }
   }

   public static void onRenderLivingPost(LivingEntityRenderer<?, ?, ?> renderer, LivingEntity living) {
      currentRenderEntityId = Integer.MIN_VALUE;
      List<PartVisibility> animalSnapshot = (List)ANIMAL_PART_SNAPSHOTS.remove(living.getId());
      if (animalSnapshot != null) {
         restorePartVisibility(animalSnapshot);
      }

      EntityModel var2 = renderer.getModel();
      if (var2 instanceof HumanoidModel<?> humanoidModel) {
         VisibilitySnapshot snapshot = (VisibilitySnapshot)VISIBILITY_SNAPSHOTS.remove(living.getId());
         if (snapshot != null) {
            humanoidModel.head.visible = snapshot.headVisible();
            humanoidModel.hat.visible = snapshot.hatVisible();
            humanoidModel.leftArm.visible = snapshot.leftArmVisible();
            humanoidModel.rightArm.visible = snapshot.rightArmVisible();
            humanoidModel.leftLeg.visible = snapshot.leftLegVisible();
            humanoidModel.rightLeg.visible = snapshot.rightLegVisible();
            humanoidModel.body.xRot = snapshot.bodyXRot();
            humanoidModel.leftArm.xRot = snapshot.leftArmXRot();
            humanoidModel.rightArm.xRot = snapshot.rightArmXRot();
            humanoidModel.head.xRot = snapshot.headXRot();
            humanoidModel.head.y = snapshot.headY();
            humanoidModel.body.y = snapshot.bodyY();
            humanoidModel.leftArm.y = snapshot.leftArmY();
            humanoidModel.rightArm.y = snapshot.rightArmY();
            humanoidModel.head.z = snapshot.headZ();
            humanoidModel.body.z = snapshot.bodyZ();
            humanoidModel.leftArm.z = snapshot.leftArmZ();
            humanoidModel.rightArm.z = snapshot.rightArmZ();
            if (snapshot.headItemHidden()) {
               living.setItemSlot(EquipmentSlot.HEAD, snapshot.headItem());
            }

            if (snapshot.mainHandItemHidden()) {
               living.setItemSlot(EquipmentSlot.MAINHAND, snapshot.mainHandItem());
            }

            if (snapshot.offhandItemHidden()) {
               living.setItemSlot(EquipmentSlot.OFFHAND, snapshot.offhandItem());
            }
         } else if (!isEntityDetached(living.getId())) {
            resetHumanoidVisibility(humanoidModel);
         }
      }
   }

   public static void onClientTick() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level == null) {
         DETACHED_STATES.clear();
         VISIBILITY_SNAPSHOTS.clear();
         ANIMAL_PART_SNAPSHOTS.clear();
         RENDER_STATE_ENTITY_IDS.clear();
      } else if (!minecraft.isPaused()) {
            Iterator<Map.Entry<Integer, DetachedState>> iterator = DETACHED_STATES.entrySet().iterator();

            while(iterator.hasNext()) {
               Map.Entry<Integer, DetachedState> entry = (Map.Entry)iterator.next();
               Entity entity = minecraft.level.getEntity((Integer)entry.getKey());
               LivingEntity var10000;
               if (entity instanceof LivingEntity) {
                  LivingEntity livingEntity = (LivingEntity)entity;
                  var10000 = livingEntity;
               } else {
                  var10000 = null;
               }

               LivingEntity living = var10000;
               DetachedState state = (DetachedState)entry.getValue();
               if (state.hasBothLegsDetached()) {
                  state.tickCollapse();
                  spawnDraggingParticles(living, state);
               }

               if (living != null && (Boolean)Config.CLIENT.blood.get() && (Boolean)Config.CLIENT.bloodSplurt.get() && canBleed(living) && living.isAlive()) {
                  spawnBloodSplurts(living, state);
               }

               if (living == null) {
                  iterator.remove();
               }
            }

      }
   }

   public static void onLogout() {
      DETACHED_STATES.clear();
      VISIBILITY_SNAPSHOTS.clear();
      ANIMAL_PART_SNAPSHOTS.clear();
      RENDER_STATE_ENTITY_IDS.clear();
      currentRenderEntityId = Integer.MIN_VALUE;
   }

   private static void applyDetachedRenderStateItems(LivingEntityRenderState renderState, DetachedState state, LivingEntity living) {
      if (renderState instanceof HumanoidRenderState humanoidRenderState) {
         if ((state.mask & Limb.HEAD.bit()) != 0) {
            renderState.headItem.clear();
            humanoidRenderState.headEquipment = ItemStack.EMPTY;
         }

         if ((state.mask & Limb.LEFT_ARM.bit()) != 0) {
            humanoidRenderState.leftHandItemState.clear();
            humanoidRenderState.leftHandItemStack = ItemStack.EMPTY;
         }

         if ((state.mask & Limb.RIGHT_ARM.bit()) != 0) {
            humanoidRenderState.rightHandItemState.clear();
            humanoidRenderState.rightHandItemStack = ItemStack.EMPTY;
         }
      } else if ((state.mask & Limb.HEAD.bit()) != 0) {
         renderState.headItem.clear();
      }
   }

   private static EquipmentSlot armEquipmentSlot(LivingEntity living, Limb limb) {
      boolean mainHandOnLeft = living.getMainArm() == HumanoidArm.LEFT;
      boolean leftArm = limb == Limb.LEFT_ARM;
      return leftArm == mainHandOnLeft ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
   }

   private static boolean canBleed(LivingEntity living) {
      return GibHelper.canBleed(living);
   }

   private static void spawnBlood(LivingEntity living, Vec3 origin, int amount) {
      if ((Boolean)Config.CLIENT.blood.get() && canBleed(living)) {
         Minecraft minecraft = Minecraft.getInstance();
         if (minecraft.level != null) {
            ParticleOptions particleType = (Boolean)Config.CLIENT.greenBlood.get() && !(living instanceof Player) ? (ParticleOptions)ModParticles.GREEN_BLOOD.get() : (ParticleOptions)ModParticles.RED_BLOOD.get();

            for(int i = 0; i < amount; ++i) {
               Vec3 bloodMotion = createBloodMotion(living);
               minecraft.level.addParticle(particleType, origin.x, origin.y + living.getRandom().nextDouble() * 0.2, origin.z, bloodMotion.x, bloodMotion.y, bloodMotion.z);
            }

         }
      }
   }

   private static Vec3 createBloodMotion(LivingEntity living) {
      float burstStrength = 0.3F;
      float yawRadians = living.getYRot() * ((float)Math.PI / 180F);
      float pitchRadians = living.getXRot() * ((float)Math.PI / 180F);
      double motionX = (double)(-Mth.sin(yawRadians) * Mth.cos(pitchRadians) * burstStrength);
      double motionZ = (double)(Mth.cos(yawRadians) * Mth.cos(pitchRadians) * burstStrength);
      double motionY = (double)(-Mth.sin(pitchRadians) * burstStrength + 0.1F);
      float spread = 0.02F * living.getRandom().nextFloat();
      float angle = living.getRandom().nextFloat() * ((float)Math.PI * 2F);
      motionX += Math.cos((double)angle) * (double)spread;
      motionY += (double)((living.getRandom().nextFloat() - living.getRandom().nextFloat()) * 0.1F);
      motionZ += Math.sin((double)angle) * (double)spread;
      return living.getDeltaMovement().add(motionX, motionY, motionZ);
   }

   private static void spawnBloodSplurts(LivingEntity living, DetachedState state) {
      if ((Boolean)Config.CLIENT.infiniteBloodParticles.get()) {
         for(Limb limb : Limb.values()) {
            float chance = limb == Limb.HEAD ? 0.2F : 0.1F;
            if ((state.mask & limb.bit()) != 0 && living.getRandom().nextFloat() < chance) {
               spawnBlood(living, GibHelper.woundOrigin(living, limb), Math.max(1, (Integer)Config.CLIENT.bloodCount.get() / 2));
            }
         }

      } else {
         for(GibEntity gib : living.level().getEntitiesOfClass(GibEntity.class, living.getBoundingBox().inflate((double)6.0F), (entity) -> {
            Optional var10000 = entity.ownerUuid();
            UUID var10001 = living.getUUID();
            Objects.requireNonNull(var10001);
            return var10000.filter(var10001::equals).isPresent();
         })) {
            float chance = gib.limb() == Limb.HEAD ? 0.2F : 0.1F;
            if (gib.bleeds() && living.getRandom().nextFloat() < chance) {
               spawnBlood(living, GibHelper.woundOrigin(living, gib.limb()), Math.max(1, (Integer)Config.CLIENT.bloodCount.get() / 2));
            }
         }

      }
   }

   private static void spawnDraggingParticles(LivingEntity living, DetachedState state) {
      if (living != null && living.isAlive()) {
         float collapseProgress = state.collapseDrop(1.0F) / 0.84375F;
         if (!(collapseProgress < 0.65F)) {
            Vec3 motion = living.getDeltaMovement();
            double moveX = living.getX() - living.xo;
            double moveZ = living.getZ() - living.zo;
            double horizontalSpeed = Math.max(Math.sqrt(motion.x * motion.x + motion.z * motion.z), Math.sqrt(moveX * moveX + moveZ * moveZ));
            if (horizontalSpeed < 0.005) {
               state.dragParticleBudget = 0.0F;
            } else {
               double contactY = living.getBoundingBox().minY - 0.02;
               BlockPos supportPos = BlockPos.containing(living.getX(), contactY, living.getZ());
               BlockState supportState = living.level().getBlockState(supportPos);
               if (supportState.isAir() || supportState.getRenderShape() == RenderShape.INVISIBLE) {
                  supportPos = supportPos.below();
                  supportState = living.level().getBlockState(supportPos);
               }

               if (!supportState.isAir() && supportState.getRenderShape() != RenderShape.INVISIBLE) {
                  state.dragParticleBudget = Math.min(6.0F, state.dragParticleBudget + (float)(horizontalSpeed * (double)28.0F));
                  int particleCount = Mth.floor(state.dragParticleBudget);
                  if (particleCount > 0) {
                     state.dragParticleBudget -= (float)particleCount;
                     Minecraft minecraft = Minecraft.getInstance();
                     if (minecraft.level != null) {
                        BlockParticleOption particle = new BlockParticleOption(ParticleTypes.BLOCK, supportState);
                        double bodyY = (double)supportPos.getY() + 0.08;

                        for(int i = 0; i < particleCount; ++i) {
                           double side = living.getRandom().nextBoolean() ? 0.22 : -0.22;
                           double x = living.getX() + side + (living.getRandom().nextDouble() - (double)0.5F) * 0.12;
                           double y = bodyY + living.getRandom().nextDouble() * 0.04;
                           double z = living.getZ() + (living.getRandom().nextDouble() - (double)0.5F) * 0.35;
                           double vx = -moveX * 0.8 + (living.getRandom().nextDouble() - (double)0.5F) * 0.03;
                           double vy = 0.03 + living.getRandom().nextDouble() * 0.03;
                           double vz = -moveZ * 0.8 + (living.getRandom().nextDouble() - (double)0.5F) * 0.03;
                           minecraft.level.addParticle(particle, x, y, z, vx, vy, vz);
                        }

                     }
                  }
               } else {
                  state.dragParticleBudget = 0.0F;
               }
            }
         }
      } else {
         if (state != null) {
            state.dragParticleBudget = 0.0F;
         }

      }
   }

   private static void applyQuadrupedDetachedParts(PoseStack poseStack, float partialTick, DetachedState state, LivingEntity living, QuadrupedModel<?> model) {
      List<PartVisibility> snapshot = new ArrayList();
      if ((state.mask & Limb.HEAD.bit()) != 0) {
         hideQuadrupedPart(snapshot, model, living, QUADRUPED_HEAD);
      }

      if ((state.mask & Limb.LEFT_ARM.bit()) != 0) {
         hideQuadrupedPart(snapshot, model, living, QUADRUPED_LEFT_FRONT_LEG);
      }

      if ((state.mask & Limb.RIGHT_ARM.bit()) != 0) {
         hideQuadrupedPart(snapshot, model, living, QUADRUPED_RIGHT_FRONT_LEG);
      }

      if ((state.mask & Limb.LEFT_LEG.bit()) != 0) {
         hideQuadrupedPart(snapshot, model, living, QUADRUPED_LEFT_HIND_LEG);
      }

      if ((state.mask & Limb.RIGHT_LEG.bit()) != 0) {
         hideQuadrupedPart(snapshot, model, living, QUADRUPED_RIGHT_HIND_LEG);
      }

      if ((state.mask & Limb.LEFT_LEG.bit()) != 0 && (state.mask & Limb.RIGHT_LEG.bit()) != 0) {
         poseStack.translate((double)0.0F, (double)(-state.collapseDrop(partialTick)), (double)0.0F);
      }

      if (!snapshot.isEmpty()) {
         ANIMAL_PART_SNAPSHOTS.put(living.getId(), snapshot);
      }
   }

   private static void applyChickenDetachedParts(PoseStack poseStack, float partialTick, DetachedState state, LivingEntity living, ChickenModel model) {
      List<PartVisibility> snapshot = new ArrayList();
      if ((state.mask & Limb.HEAD.bit()) != 0) {
         hideChickenPart(snapshot, model, CHICKEN_HEAD);
         hideChickenPart(snapshot, model, CHICKEN_BEAK);
         hideChickenPart(snapshot, model, CHICKEN_RED_THING);
      }

      if ((state.mask & Limb.LEFT_ARM.bit()) != 0) {
         hideChickenPart(snapshot, model, CHICKEN_LEFT_WING);
      }

      if ((state.mask & Limb.RIGHT_ARM.bit()) != 0) {
         hideChickenPart(snapshot, model, CHICKEN_RIGHT_WING);
      }

      if ((state.mask & Limb.LEFT_LEG.bit()) != 0) {
         hideChickenPart(snapshot, model, CHICKEN_LEFT_LEG);
      }

      if ((state.mask & Limb.RIGHT_LEG.bit()) != 0) {
         hideChickenPart(snapshot, model, CHICKEN_RIGHT_LEG);
      }

      if ((state.mask & Limb.LEFT_LEG.bit()) != 0 && (state.mask & Limb.RIGHT_LEG.bit()) != 0) {
         poseStack.translate((double)0.0F, (double)(-state.collapseDrop(partialTick)), (double)0.0F);
      }

      if (!snapshot.isEmpty()) {
         ANIMAL_PART_SNAPSHOTS.put(living.getId(), snapshot);
      }
   }

   private static void hideQuadrupedPart(List<PartVisibility> snapshot, QuadrupedModel<?> model, LivingEntity living, int partIndex) {
      hidePart(snapshot, quadrupedPart(model, partIndex));
      if (living instanceof Sheep) {
         QuadrupedModel<?> furModel = sheepFurModel(living);
         if (furModel != null) {
            hidePart(snapshot, quadrupedPart(furModel, partIndex));
         }
      }

   }

   private static void hideChickenPart(List<PartVisibility> snapshot, ChickenModel model, int partIndex) {
      hidePart(snapshot, chickenPart(model, partIndex));
   }

   private static void hidePart(List<PartVisibility> snapshot, ModelPart part) {
      if (part != null) {
         snapshot.add(new PartVisibility(part, part.visible));
         part.visible = false;
      }

   }

   private static void restorePartVisibility(List<PartVisibility> snapshot) {
      for(PartVisibility partVisibility : snapshot) {
         partVisibility.part.visible = partVisibility.visible;
      }

   }

   private static Field[] quadrupedPartFields() {
      if (quadrupedPartFields == null) {
         quadrupedPartFields = resolveOrderedModelPartFields(QuadrupedModel.class);
      }

      return quadrupedPartFields;
   }

   private static Field[] chickenPartFields() {
      if (chickenPartFields == null) {
         chickenPartFields = resolveOrderedModelPartFields(ChickenModel.class);
      }

      return chickenPartFields;
   }

   private static Field sheepFurLayerModelField() {
      if (sheepFurLayerModelField == null) {
         sheepFurLayerModelField = resolveFirstFieldOfType(SheepWoolLayer.class, SheepFurModel.class);
      }

      return sheepFurLayerModelField;
   }

   private static Field rendererLayersField() {
      if (rendererLayersField == null) {
         rendererLayersField = resolveField(LivingEntityRenderer.class, "layers");
      }

      return rendererLayersField;
   }

   private static ModelPart quadrupedPart(QuadrupedModel<?> model, int partIndex) {
      return modelPart(quadrupedPartFields(), model, partIndex);
   }

   private static ModelPart chickenPart(ChickenModel model, int partIndex) {
      ModelPart root = model.root();
      ModelPart namedPart = switch (partIndex) {
         case CHICKEN_HEAD -> childOrNull(root, "head");
         case CHICKEN_RIGHT_LEG -> childOrNull(root, "right_leg");
         case CHICKEN_LEFT_LEG -> childOrNull(root, "left_leg");
         case CHICKEN_RIGHT_WING -> childOrNull(root, "right_wing");
         case CHICKEN_LEFT_WING -> childOrNull(root, "left_wing");
         case CHICKEN_BEAK -> childOrNull(childOrNull(root, "head"), "beak");
         case CHICKEN_RED_THING -> childOrNull(childOrNull(root, "head"), "red_thing");
         default -> null;
      };
      return namedPart != null ? namedPart : modelPart(chickenPartFields(), model, partIndex);
   }

   private static ModelPart childOrNull(ModelPart parent, String name) {
      return parent != null && parent.hasChild(name) ? parent.getChild(name) : null;
   }

   private static ModelPart modelPart(Field[] fields, Object model, int partIndex) {
      if (fields != null && partIndex >= 0 && partIndex < fields.length) {
         return getModelPart(fields[partIndex], model);
      } else {
         return null;
      }
   }

   private static QuadrupedModel<?> sheepFurModel(LivingEntity living) {
      if (!(living instanceof Sheep)) {
         return null;
      } else {
         EntityRenderer<?, ?> renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(living);
         Field layersField = rendererLayersField();
         if (layersField == null) {
            return null;
         } else {
            try {
               List<?> layers = (List)layersField.get(renderer);

               for(Object layer : layers) {
                  if (layer instanceof SheepWoolLayer) {
                     Field furField = sheepFurLayerModelField();
                     if (furField != null) {
                        try {
                           Object furModel = furField.get(layer);
                           if (furModel instanceof QuadrupedModel<?> quadrupedFurModel) {
                              return quadrupedFurModel;
                           }
                        } catch (IllegalAccessException ignored) {
                           return null;
                        }
                     }

                     QuadrupedModel<?> matchedFurModel = null;

                     for(Field field : SheepWoolLayer.class.getDeclaredFields()) {
                        if (net.minecraft.client.model.EntityModel.class.isAssignableFrom(field.getType())) {
                           field.setAccessible(true);
                           boolean babyField = field.getName().toLowerCase().contains("baby");
                           if (living.isBaby() != babyField) {
                              continue;
                           }

                           try {
                              Object furModel = field.get(layer);
                              if (furModel instanceof QuadrupedModel<?> quadrupedFurModel) {
                                 return quadrupedFurModel;
                              }
                           } catch (IllegalAccessException ignored) {
                           }
                        }
                     }

                     for(Field field : SheepWoolLayer.class.getDeclaredFields()) {
                        if (net.minecraft.client.model.EntityModel.class.isAssignableFrom(field.getType())) {
                           field.setAccessible(true);

                           try {
                              Object furModel = field.get(layer);
                              if (furModel instanceof QuadrupedModel<?> quadrupedFurModel) {
                                 matchedFurModel = quadrupedFurModel;
                                 break;
                              }
                           } catch (IllegalAccessException ignored) {
                           }
                        }
                     }

                     if (matchedFurModel != null) {
                        return matchedFurModel;
                     }
                  }
               }

               return null;
            } catch (IllegalAccessException var7) {
               return null;
            }
         }
      }
   }

   private static Field[] resolveOrderedModelPartFields(Class<?> owner) {
      List<Field> parts = new ArrayList();

      for(Field field : owner.getDeclaredFields()) {
         if (ModelPart.class.isAssignableFrom(field.getType())) {
            field.setAccessible(true);
            parts.add(field);
         }
      }

      return parts.isEmpty() ? null : parts.toArray(new Field[0]);
   }

   private static Field resolveFirstFieldOfType(Class<?> owner, Class<?> valueType) {
      for(Field field : owner.getDeclaredFields()) {
         if (valueType.isAssignableFrom(field.getType())) {
            field.setAccessible(true);
            return field;
         }
      }

      return null;
   }

   private static void resetHumanoidVisibility(HumanoidModel<?> humanoidModel) {
      humanoidModel.head.visible = true;
      humanoidModel.hat.visible = true;

      humanoidModel.leftArm.visible = true;
      humanoidModel.rightArm.visible = true;
      humanoidModel.leftLeg.visible = true;
      humanoidModel.rightLeg.visible = true;
   }

   private static Field resolveField(Class<?> owner, String name) {
      try {
         Field field = owner.getDeclaredField(name);
         field.setAccessible(true);
         return field;
      } catch (NoSuchFieldException var3) {
         if (owner == LivingEntityRenderer.class) {
            for(Field field : owner.getDeclaredFields()) {
               if (List.class.isAssignableFrom(field.getType())) {
                  field.setAccessible(true);
                  return field;
               }
            }
         }

         return null;
      }
   }

   private static ModelPart getModelPart(Field field, Object instance) {
      if (field == null) {
         return null;
      } else {
         try {
            return (ModelPart)field.get(instance);
         } catch (IllegalAccessException var3) {
            return null;
         }
      }
   }

   private static final class DetachedState {
      private int mask;
      private boolean collapseStarted;
      private float collapseDrop;
      private float previousCollapseDrop;
      private float collapseVelocity;
      private float dragParticleBudget;

      private boolean hasBothLegsDetached() {
         return (this.mask & Limb.LEFT_LEG.bit()) != 0 && (this.mask & Limb.RIGHT_LEG.bit()) != 0;
      }

      private void startCollapse() {
         this.collapseStarted = true;
         this.collapseDrop = 0.0F;
         this.previousCollapseDrop = 0.0F;
         this.collapseVelocity = 0.0F;
      }

      private void tickCollapse() {
         this.previousCollapseDrop = this.collapseDrop;
         if (this.collapseDrop >= 0.84375F) {
            this.collapseDrop = 0.84375F;
            this.collapseVelocity = 0.0F;
         } else {
            this.collapseVelocity += 0.04F;
            this.collapseDrop = Math.min(0.84375F, this.collapseDrop + this.collapseVelocity);
         }
      }

      private float collapseDrop(float partialTick) {
         if (!this.hasBothLegsDetached()) {
            return 0.0F;
         } else {
            return !this.collapseStarted ? 0.84375F : Mth.lerp(partialTick, this.previousCollapseDrop, this.collapseDrop);
         }
      }
   }

   private static record VisibilitySnapshot(boolean headVisible, boolean hatVisible, boolean leftArmVisible, boolean rightArmVisible, boolean leftLegVisible, boolean rightLegVisible, ItemStack headItem, boolean headItemHidden, ItemStack mainHandItem, boolean mainHandItemHidden, ItemStack offhandItem, boolean offhandItemHidden, float bodyXRot, float leftArmXRot, float rightArmXRot, float headY, float bodyY, float leftArmY, float rightArmY, float headXRot, float headZ, float bodyZ, float leftArmZ, float rightArmZ) {
   }

   private static record PartVisibility(ModelPart part, boolean visible) {
   }
}
