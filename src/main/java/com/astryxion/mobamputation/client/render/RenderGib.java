package com.astryxion.mobamputation.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import com.astryxion.mobamputation.common.Limb;
import com.astryxion.mobamputation.common.entity.GibEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.ZombieVillagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.DyedItemColor;
import net.neoforged.neoforge.client.ClientHooks;

public class RenderGib extends EntityRenderer<GibEntity> {
   private static final float HEAD_HELMET_Y_OFFSET = 0.75F;
   private static final ResourceLocation ZOMBIE_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/zombie/zombie.png");
   private static final ResourceLocation HUSK_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/zombie/husk.png");
   private static final ResourceLocation DROWNED_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/zombie/drowned.png");
   private static final ResourceLocation ZOMBIE_VILLAGER_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/zombie_villager/zombie_villager.png");
   private static final ResourceLocation ZOMBIFIED_PIGLIN_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/piglin/zombified_piglin.png");
   private static final ResourceLocation SKELETON_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/skeleton/skeleton.png");
   private static final ResourceLocation STRAY_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/skeleton/stray.png");
   private static final ResourceLocation WITHER_SKELETON_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/skeleton/wither_skeleton.png");
   private static final ResourceLocation COW_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/cow/cow.png");
   private static final ResourceLocation PIG_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/pig/pig.png");
   private static final ResourceLocation SHEEP_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/sheep/sheep.png");
   private static final ResourceLocation CHICKEN_TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/chicken.png");
   private final ModelGib model = new ModelGib();
   private final ItemInHandRenderer itemInHandRenderer;
   private final HumanoidModel<LivingEntity> armorModel;
   private final ZombieVillagerModel<ZombieVillager> zombieVillagerOverlayModel;

   public RenderGib(EntityRendererProvider.Context context) {
      super(context);
      this.shadowRadius = 0.0F;
      this.itemInHandRenderer = context.getItemInHandRenderer();
      this.armorModel = new HumanoidModel(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR));
      this.zombieVillagerOverlayModel = new ZombieVillagerModel(context.bakeLayer(ModelLayers.ZOMBIE_VILLAGER));
   }

   public void render(GibEntity gib, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
      float alpha = gib.alpha(partialTick);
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
            this.renderZombieVillagerHeadModel(gib, poseStack, buffer, packedLight, alpha);
            poseStack.popPose();
         } else {
            VertexConsumer consumer = buffer.getBuffer(this.renderType(gib, alpha));
            this.model.renderGib(gib, poseStack, consumer, packedLight, alpha);
         }

         this.renderHeadItem(gib, poseStack, buffer, packedLight, alpha);
         this.renderArmItem(gib, poseStack, buffer, packedLight);
         poseStack.popPose();
         super.render(gib, entityYaw, partialTick, poseStack, buffer, packedLight);
      }
   }

   private RenderType renderType(GibEntity gib, float alpha) {
      ResourceLocation texture = this.getTextureLocation(gib);
      return alpha >= 1.0F ? RenderType.entityCutoutNoCull(texture) : RenderType.entityTranslucent(texture);
   }

   private boolean isZombieVillagerHead(GibEntity gib) {
      return gib.limb() == Limb.HEAD && gib.appearance() == GibEntity.Appearance.ZOMBIE_VILLAGER;
   }

   public ResourceLocation getTextureLocation(GibEntity gib) {
      ResourceLocation var10000;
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

   private ResourceLocation resolvePlayerTexture(GibEntity gib) {
      if (gib.ownerUuid().isPresent()) {
         Player var3 = gib.level().getPlayerByUUID((UUID)gib.ownerUuid().get());
         if (var3 instanceof AbstractClientPlayer) {
            AbstractClientPlayer player = (AbstractClientPlayer)var3;
            return player.getSkin().texture();
         }
      }

      UUID uuid = (UUID)gib.ownerUuid().orElse(UUID.nameUUIDFromBytes("mobamputation".getBytes(StandardCharsets.UTF_8)));
      return DefaultPlayerSkin.get(uuid).texture();
   }

   private void renderZombieVillagerHeadModel(GibEntity gib, PoseStack poseStack, MultiBufferSource buffer, int packedLight, float alpha) {
      this.zombieVillagerOverlayModel.setAllVisible(false);
      this.zombieVillagerOverlayModel.hatVisible(true);
      this.renderVillagerOverlay(poseStack, buffer, packedLight, alpha, ZOMBIE_VILLAGER_TEXTURE);
      if (gib.villagerTypeId() >= 0) {
         ResourceLocation typeTexture = ResourceLocation.withDefaultNamespace("textures/entity/zombie_villager/type/" + BuiltInRegistries.VILLAGER_TYPE.getKey(BuiltInRegistries.VILLAGER_TYPE.byId(gib.villagerTypeId())).getPath() + ".png");
         this.renderVillagerOverlay(poseStack, buffer, packedLight, alpha, typeTexture);
         VillagerProfession profession = BuiltInRegistries.VILLAGER_PROFESSION.byId(gib.villagerProfessionId());
         if (profession != null && profession != VillagerProfession.NONE) {
            ResourceLocation professionTexture = ResourceLocation.withDefaultNamespace("textures/entity/zombie_villager/profession/" + BuiltInRegistries.VILLAGER_PROFESSION.getKey(profession).getPath() + ".png");
            this.renderVillagerOverlay(poseStack, buffer, packedLight, alpha, professionTexture);
            if (profession != VillagerProfession.NITWIT) {
               ResourceLocation levelTexture = this.villagerLevelTexture(gib.villagerLevel());
               if (levelTexture != null) {
                  this.renderVillagerOverlay(poseStack, buffer, packedLight, alpha, levelTexture);
               }
            }
         }
      }
   }

   private void renderVillagerOverlay(PoseStack poseStack, MultiBufferSource buffer, int packedLight, float alpha, ResourceLocation texture) {
      VertexConsumer overlayConsumer = buffer.getBuffer(alpha >= 1.0F ? RenderType.entityCutoutNoCull(texture) : RenderType.entityTranslucent(texture));
      this.zombieVillagerOverlayModel.renderToBuffer(poseStack, overlayConsumer, packedLight, OverlayTexture.NO_OVERLAY, colorWithAlpha(1.0F, 1.0F, 1.0F, alpha));
   }

   private ResourceLocation villagerLevelTexture(int level) {
      ResourceLocation levelName = switch (Mth.clamp(level, 1, 5)) {
         case 1 -> ResourceLocation.withDefaultNamespace("stone");
         case 2 -> ResourceLocation.withDefaultNamespace("iron");
         case 3 -> ResourceLocation.withDefaultNamespace("gold");
         case 4 -> ResourceLocation.withDefaultNamespace("emerald");
         default -> ResourceLocation.withDefaultNamespace("diamond");
      };
      return ResourceLocation.withDefaultNamespace("textures/entity/zombie_villager/profession_level/" + levelName.getPath() + ".png");
   }

   private void renderHeadItem(GibEntity gib, PoseStack poseStack, MultiBufferSource buffer, int packedLight, float alpha) {
      if (gib.limb() == Limb.HEAD) {
         ItemStack headItem = gib.headItem();
         if (!headItem.isEmpty()) {
            LivingEntity renderEntity = resolveRenderEntity(gib);
            if (renderEntity != null) {
               poseStack.pushPose();
               this.model.translateToHead(gib, poseStack);
               Item var9 = headItem.getItem();
               if (var9 instanceof ArmorItem armorItem) {
                  if (armorItem.getType() == Type.HELMET && this.renderArmorHelmet(renderEntity, headItem, armorItem, poseStack, buffer, packedLight, alpha)) {
                     poseStack.popPose();
                     return;
                  }
               }

               CustomHeadLayer.translateToHead(poseStack, false);
               this.itemInHandRenderer.renderItem(renderEntity, headItem, ItemDisplayContext.HEAD, false, poseStack, buffer, packedLight);
               poseStack.popPose();
            }
         }
      }
   }

   private void renderArmItem(GibEntity gib, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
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
               this.itemInHandRenderer.renderItem(renderEntity, armItem, leftHand ? ItemDisplayContext.THIRD_PERSON_LEFT_HAND : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, leftHand, poseStack, buffer, packedLight);
               poseStack.popPose();
            }
         }
      }
   }

   private boolean renderArmorHelmet(LivingEntity renderEntity, ItemStack headItem, ArmorItem armorItem, PoseStack poseStack, MultiBufferSource buffer, int packedLight, float alpha) {
      Model armorModel = ClientHooks.getArmorModel(renderEntity, headItem, EquipmentSlot.HEAD, this.armorModel);
      if (armorModel instanceof HumanoidModel<?> humanoidModel) {
         setHeadOnlyVisible(humanoidModel);
         poseStack.translate(0.0F, 0.75F, 0.0F);
         if (headItem.get(DataComponents.DYED_COLOR) != null) {
            int color = DyedItemColor.getOrDefault(headItem, 0);
            float red = (float)(color >> 16 & 255) / 255.0F;
            float green = (float)(color >> 8 & 255) / 255.0F;
            float blue = (float)(color & 255) / 255.0F;
            this.renderArmorModel(renderEntity, headItem, armorItem, humanoidModel, poseStack, buffer, packedLight, red, green, blue, alpha, (String)null);
            this.renderArmorModel(renderEntity, headItem, armorItem, humanoidModel, poseStack, buffer, packedLight, 1.0F, 1.0F, 1.0F, alpha, "overlay");
            return true;
         } else {
            this.renderArmorModel(renderEntity, headItem, armorItem, humanoidModel, poseStack, buffer, packedLight, 1.0F, 1.0F, 1.0F, alpha, (String)null);
            return true;
         }
      } else {
         return false;
      }
   }

   private void renderArmorModel(LivingEntity renderEntity, ItemStack headItem, ArmorItem armorItem, HumanoidModel<?> armorModel, PoseStack poseStack, MultiBufferSource buffer, int packedLight, float red, float green, float blue, float alpha, String type) {
      ArmorMaterial.Layer layer = armorItem.getMaterial().value().layers().get(type == null ? 0 : Math.min(1, armorItem.getMaterial().value().layers().size() - 1));
      ResourceLocation texture = ClientHooks.getArmorTexture(renderEntity, headItem, layer, false, EquipmentSlot.HEAD);
      if (texture != null) {
         VertexConsumer consumer = ItemRenderer.getArmorFoilBuffer(buffer, RenderType.entityTranslucent(texture), headItem.hasFoil());
         armorModel.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, colorWithAlpha(red, green, blue, alpha));
      }
   }

   private static void setHeadOnlyVisible(HumanoidModel<?> armorModel) {
      armorModel.setAllVisible(false);
      armorModel.head.visible = true;
      armorModel.hat.visible = true;
   }

   private static int colorWithAlpha(float red, float green, float blue, float alpha) {
      int alphaChannel = Mth.floor(alpha * 255.0F);
      int redChannel = Mth.floor(red * 255.0F);
      int greenChannel = Mth.floor(green * 255.0F);
      int blueChannel = Mth.floor(blue * 255.0F);
      return alphaChannel << 24 | redChannel << 16 | greenChannel << 8 | blueChannel;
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
}
