package com.astryxion.mobamputation.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import com.astryxion.mobamputation.common.Limb;
import com.astryxion.mobamputation.common.entity.GibEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.monster.zombie.ZombieVillagerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.ZombieVillagerRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;

public class RenderGib extends EntityRenderer<GibEntity, RenderGib.GibRenderState> {
   private static final float HEAD_HELMET_Y_OFFSET = 0.75F;
   private static final Identifier ZOMBIE_TEXTURE = Identifier.withDefaultNamespace("textures/entity/zombie/zombie.png");
   private static final Identifier HUSK_TEXTURE = Identifier.withDefaultNamespace("textures/entity/zombie/husk.png");
   private static final Identifier DROWNED_TEXTURE = Identifier.withDefaultNamespace("textures/entity/zombie/drowned.png");
   private static final Identifier ZOMBIE_VILLAGER_TEXTURE = Identifier.withDefaultNamespace("textures/entity/zombie_villager/zombie_villager.png");
   private static final Identifier ZOMBIFIED_PIGLIN_TEXTURE = Identifier.withDefaultNamespace("textures/entity/piglin/zombified_piglin.png");
   private static final Identifier SKELETON_TEXTURE = Identifier.withDefaultNamespace("textures/entity/skeleton/skeleton.png");
   private static final Identifier STRAY_TEXTURE = Identifier.withDefaultNamespace("textures/entity/skeleton/stray.png");
   private static final Identifier WITHER_SKELETON_TEXTURE = Identifier.withDefaultNamespace("textures/entity/skeleton/wither_skeleton.png");
   private static final Identifier COW_TEXTURE = Identifier.withDefaultNamespace("textures/entity/cow/cow.png");
   private static final Identifier PIG_TEXTURE = Identifier.withDefaultNamespace("textures/entity/pig/pig.png");
   private static final Identifier SHEEP_TEXTURE = Identifier.withDefaultNamespace("textures/entity/sheep/sheep.png");
   private static final Identifier CHICKEN_TEXTURE = Identifier.withDefaultNamespace("textures/entity/chicken.png");
   private final ModelGib model = new ModelGib();
   private final ItemModelResolver itemModelResolver;
   private final EquipmentLayerRenderer equipmentRenderer;
   private final HumanoidModel<HumanoidRenderState> armorModel;
   private final ZombieVillagerModel<ZombieVillagerRenderState> zombieVillagerOverlayModel;
   private final HumanoidRenderState armorRenderState = new HumanoidRenderState();
   private final ZombieVillagerRenderState villagerOverlayState = new ZombieVillagerRenderState();
   private final ItemStackRenderState itemRenderState = new ItemStackRenderState();

   public RenderGib(EntityRendererProvider.Context context) {
      super(context);
      this.shadowRadius = 0.0F;
      this.itemModelResolver = context.getItemModelResolver();
      this.equipmentRenderer = context.getEquipmentRenderer();
      this.armorModel = new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_ARMOR.get(EquipmentSlot.HEAD)));
      this.zombieVillagerOverlayModel = new ZombieVillagerModel<>(context.bakeLayer(ModelLayers.ZOMBIE_VILLAGER));
   }

   public GibRenderState createRenderState() {
      return new GibRenderState();
   }

   public void extractRenderState(GibEntity gib, GibRenderState state, float partialTick) {
      super.extractRenderState(gib, state, partialTick);
      state.gib = gib;
      state.partialTick = partialTick;
   }

   public boolean affectedByCulling(GibEntity entity) {
      return false;
   }

   public void submit(GibRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
      GibEntity gib = state.gib;
      if (gib == null) {
         super.submit(state, poseStack, collector, camera);
         return;
      }

      float alpha = gib.alpha(state.partialTick);
      if (!(alpha <= 0.0F)) {
         poseStack.pushPose();
         poseStack.translate((double)0.0F, verticalOffset(gib), (double)0.0F);
         poseStack.mulPose(Axis.YP.rotationDegrees(gib.getYRot()));
         poseStack.mulPose(Axis.XN.rotationDegrees(gib.getXRot()));
         poseStack.translate((double)0.0F, (double)1.5F, (double)0.0F);
         poseStack.scale(-1.0F, -1.0F, 1.0F);
         if (this.isZombieVillagerHead(gib)) {
            poseStack.pushPose();
            this.model.translateToHead(gib, poseStack);
            this.renderZombieVillagerHeadModel(gib, poseStack, collector, state.lightCoords, alpha);
            poseStack.popPose();
         } else {
            RenderType renderType = this.renderType(gib, alpha);
            int color = ARGB.color((int)(alpha * 255.0F), 255, 255, 255);
            collector.submitCustomGeometry(poseStack, renderType, (pose, vertexConsumer) -> {
               PoseStack modelPose = new PoseStack();
               modelPose.last().pose().set(pose.pose());
               modelPose.last().normal().set(pose.normal());
               this.model.renderGib(gib, modelPose, vertexConsumer, state.lightCoords, alpha);
            });
         }

         this.renderHeadItem(gib, poseStack, collector, state.lightCoords, alpha);
         this.renderArmItem(gib, poseStack, collector, state.lightCoords);
         poseStack.popPose();
         super.submit(state, poseStack, collector, camera);
      }
   }

   private RenderType renderType(GibEntity gib, float alpha) {
      Identifier texture = this.getTextureLocation(gib);
      return alpha >= 1.0F ? RenderTypes.entityCutout(texture) : RenderTypes.entityTranslucent(texture);
   }

   private boolean isZombieVillagerHead(GibEntity gib) {
      return gib.limb() == Limb.HEAD && gib.appearance() == GibEntity.Appearance.ZOMBIE_VILLAGER;
   }

   public Identifier getTextureLocation(GibEntity gib) {
      Identifier var10000;
      switch (gib.appearance()) {
         case HUSK -> var10000 = HUSK_TEXTURE;
         case DROWNED -> var10000 = DROWNED_TEXTURE;
         case ZOMBIE_VILLAGER -> var10000 = ZOMBIE_VILLAGER_TEXTURE;
         case ZOMBIFIED_PIGLIN -> var10000 = ZOMBIFIED_PIGLIN_TEXTURE;
         case SKELETON -> var10000 = SKELETON_TEXTURE;
         case STRAY -> var10000 = STRAY_TEXTURE;
         case WITHER_SKELETON -> var10000 = WITHER_SKELETON_TEXTURE;
         case PLAYER -> var10000 = this.resolvePlayerTexture(gib);
         case COW -> var10000 = COW_TEXTURE;
         case PIG -> var10000 = PIG_TEXTURE;
         case SHEEP -> var10000 = SHEEP_TEXTURE;
         case CHICKEN -> var10000 = CHICKEN_TEXTURE;
         case ZOMBIE -> var10000 = ZOMBIE_TEXTURE;
         default -> throw new IncompatibleClassChangeError();
      }

      return var10000;
   }

   private Identifier resolvePlayerTexture(GibEntity gib) {
      if (gib.ownerUuid().isPresent()) {
         Player var3 = gib.level().getPlayerByUUID((UUID)gib.ownerUuid().get());
         if (var3 instanceof AbstractClientPlayer) {
            AbstractClientPlayer player = (AbstractClientPlayer)var3;
            return player.getSkin().body().texturePath();
         }
      }

      UUID uuid = (UUID)gib.ownerUuid().orElse(UUID.nameUUIDFromBytes("mobamputation".getBytes(StandardCharsets.UTF_8)));
      return DefaultPlayerSkin.get(uuid).body().texturePath();
   }

   private void renderZombieVillagerHeadModel(GibEntity gib, PoseStack poseStack, SubmitNodeCollector collector, int packedLight, float alpha) {
      for(ModelPart part : this.zombieVillagerOverlayModel.allParts()) {
         part.visible = false;
      }

      this.zombieVillagerOverlayModel.head.visible = true;
      this.zombieVillagerOverlayModel.hat.visible = true;
      this.renderVillagerOverlay(poseStack, collector, packedLight, alpha, ZOMBIE_VILLAGER_TEXTURE);
      if (gib.villagerTypeId() >= 0) {
         Identifier typeTexture = Identifier.withDefaultNamespace("textures/entity/zombie_villager/type/" + BuiltInRegistries.VILLAGER_TYPE.getKey(BuiltInRegistries.VILLAGER_TYPE.byId(gib.villagerTypeId())).getPath() + ".png");
         this.renderVillagerOverlay(poseStack, collector, packedLight, alpha, typeTexture);
         VillagerProfession profession = BuiltInRegistries.VILLAGER_PROFESSION.byId(gib.villagerProfessionId());
         if (profession != null && !BuiltInRegistries.VILLAGER_PROFESSION.wrapAsHolder(profession).is(VillagerProfession.NONE)) {
            Identifier professionTexture = Identifier.withDefaultNamespace("textures/entity/zombie_villager/profession/" + BuiltInRegistries.VILLAGER_PROFESSION.getKey(profession).getPath() + ".png");
            this.renderVillagerOverlay(poseStack, collector, packedLight, alpha, professionTexture);
            if (!BuiltInRegistries.VILLAGER_PROFESSION.wrapAsHolder(profession).is(VillagerProfession.NITWIT)) {
               Identifier levelTexture = this.villagerLevelTexture(gib.villagerLevel());
               if (levelTexture != null) {
                  this.renderVillagerOverlay(poseStack, collector, packedLight, alpha, levelTexture);
               }
            }
         }
      }
   }

   private void renderVillagerOverlay(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, float alpha, Identifier texture) {
      RenderType renderType = alpha >= 1.0F ? RenderTypes.entityCutout(texture) : RenderTypes.entityTranslucent(texture);
      int color = ARGB.color((int)(alpha * 255.0F), 255, 255, 255);
      collector.submitModel(this.zombieVillagerOverlayModel, this.villagerOverlayState, poseStack, renderType, packedLight, OverlayTexture.NO_OVERLAY, color, null);
   }

   private Identifier villagerLevelTexture(int level) {
      Identifier levelName = switch (Mth.clamp(level, 1, 5)) {
         case 1 -> Identifier.withDefaultNamespace("stone");
         case 2 -> Identifier.withDefaultNamespace("iron");
         case 3 -> Identifier.withDefaultNamespace("gold");
         case 4 -> Identifier.withDefaultNamespace("emerald");
         default -> Identifier.withDefaultNamespace("diamond");
      };
      return Identifier.withDefaultNamespace("textures/entity/zombie_villager/profession_level/" + levelName.getPath() + ".png");
   }

   private void renderHeadItem(GibEntity gib, PoseStack poseStack, SubmitNodeCollector collector, int packedLight, float alpha) {
      if (gib.limb() == Limb.HEAD) {
         ItemStack headItem = gib.headItem();
         if (!headItem.isEmpty()) {
            LivingEntity renderEntity = resolveRenderEntity(gib);
            if (renderEntity != null) {
               poseStack.pushPose();
               this.model.translateToHead(gib, poseStack);
               if (this.renderArmorHelmet(renderEntity, headItem, poseStack, collector, packedLight, alpha)) {
                  poseStack.popPose();
                  return;
               }

               CustomHeadLayer.translateToHead(poseStack, CustomHeadLayer.Transforms.DEFAULT);
               this.submitItem(renderEntity, headItem, ItemDisplayContext.HEAD, poseStack, collector, packedLight);
               poseStack.popPose();
            }
         }
      }
   }

   private void renderArmItem(GibEntity gib, PoseStack poseStack, SubmitNodeCollector collector, int packedLight) {
      if (gib.limb().isArm()) {
         ItemStack armItem = gib.armItem();
         if (!armItem.isEmpty()) {
            LivingEntity renderEntity = resolveRenderEntity(gib);
            if (renderEntity != null) {
               boolean leftHand = gib.limb() == Limb.LEFT_ARM;
               poseStack.pushPose();
               this.model.translateToArm(gib, poseStack);
               poseStack.translate(leftHand ? 0.1 : -0.1, 0.62, (double)0.0F);
               poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
               poseStack.mulPose(Axis.ZP.rotationDegrees(leftHand ? 180.0F : 0.0F));
               this.submitItem(renderEntity, armItem, leftHand ? ItemDisplayContext.THIRD_PERSON_LEFT_HAND : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, poseStack, collector, packedLight);
               poseStack.popPose();
            }
         }
      }
   }

   private boolean renderArmorHelmet(LivingEntity renderEntity, ItemStack headItem, PoseStack poseStack, SubmitNodeCollector collector, int packedLight, float alpha) {
      Equippable equippable = headItem.get(DataComponents.EQUIPPABLE);
      if (equippable == null || equippable.slot() != EquipmentSlot.HEAD || equippable.assetId().isEmpty()) {
         return false;
      }

      Model armorModel = this.armorModel;
      if (armorModel instanceof HumanoidModel<?> humanoidModel) {
         setHeadOnlyVisible(humanoidModel);
         poseStack.translate(0.0F, 0.75F, 0.0F);
         this.equipmentRenderer.renderLayers(EquipmentClientInfo.LayerType.HUMANOID, equippable.assetId().orElseThrow(), this.armorModel, this.armorRenderState, headItem, poseStack, collector, packedLight, 0);
         return true;
      } else {
         return false;
      }
   }

   private void submitItem(LivingEntity renderEntity, ItemStack item, ItemDisplayContext displayContext, PoseStack poseStack, SubmitNodeCollector collector, int packedLight) {
      this.itemRenderState.clear();
      this.itemModelResolver.updateForLiving(this.itemRenderState, item, displayContext, renderEntity);
      this.itemRenderState.submit(poseStack, collector, packedLight, OverlayTexture.NO_OVERLAY, 0);
   }

   private static void setHeadOnlyVisible(HumanoidModel<?> armorModel) {
      for(ModelPart part : armorModel.allParts()) {
         part.visible = false;
      }

      armorModel.head.visible = true;
      armorModel.hat.visible = true;
   }

   private static LivingEntity resolveRenderEntity(GibEntity gib) {
      if (gib.ownerUuid().isPresent()) {
         Entity entity = gib.level().getPlayerByUUID((UUID)gib.ownerUuid().get());
         if (entity instanceof LivingEntity) {
            LivingEntity living = (LivingEntity)entity;
            return living;
         }

         for(Entity candidate : gib.level().getEntities(gib, gib.getBoundingBox().inflate((double)16.0F), (entityIn) -> {
            boolean var10000;
            if (entityIn instanceof LivingEntity livingEntity) {
               if (livingEntity.getUUID().equals(gib.ownerUuid().get())) {
                  var10000 = true;
                  return var10000;
               }
            }

            var10000 = false;
            return var10000;
         })) {
            if (candidate instanceof LivingEntity) {
               LivingEntity living = (LivingEntity)candidate;
               return living;
            }
         }
      }

      return Minecraft.getInstance().player;
   }

   private static double verticalOffset(GibEntity gib) {
      if (gib.limb() == Limb.HEAD) {
         double var10000;
         switch (gib.appearance()) {
            case COW -> var10000 = (double)0.3125F;
            case CHICKEN -> var10000 = (double)0.125F;
            default -> var10000 = (double)0.25F;
         }

         return var10000;
      } else {
         return GibEntity.isSkeletonAppearance(gib.appearance()) ? (double)0.0625F : (double)0.125F;
      }
   }

   public static class GibRenderState extends EntityRenderState {
      public GibEntity gib;
      public float partialTick;
   }
}
