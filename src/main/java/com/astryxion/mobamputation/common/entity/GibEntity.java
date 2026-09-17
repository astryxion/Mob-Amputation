package com.astryxion.mobamputation.common.entity;

import java.util.Optional;
import java.util.UUID;
import com.astryxion.mobamputation.common.Limb;
import com.astryxion.mobamputation.common.core.Config;
import com.astryxion.mobamputation.common.init.ModEntities;
import com.astryxion.mobamputation.common.util.GibHelper;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerDataHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public class GibEntity extends Entity {
   private static final EntityDataAccessor<Integer> DATA_LIMB;
   private static final EntityDataAccessor<Integer> DATA_APPEARANCE;
   private static final EntityDataAccessor<Optional<EntityReference<LivingEntity>>> DATA_OWNER;
   private static final EntityDataAccessor<Boolean> DATA_BLEEDS;
   private static final EntityDataAccessor<ItemStack> DATA_HEAD_ITEM;
   private static final EntityDataAccessor<ItemStack> DATA_ARM_ITEM;
   private static final EntityDataAccessor<String> DATA_SOURCE_NAME_KEY;
   private static final EntityDataAccessor<Integer> DATA_VILLAGER_TYPE;
   private static final EntityDataAccessor<Integer> DATA_VILLAGER_PROFESSION;
   private static final EntityDataAccessor<Integer> DATA_VILLAGER_LEVEL;
   private float pitchSpin;
   private float yawSpin;
   private int groundTime;

   public GibEntity(EntityType<? extends GibEntity> type, Level level) {
      super(type, level);
      this.blocksBuilding = true;
      this.setNoGravity(false);
   }

   public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
      return false;
   }

   public GibEntity(Level level, LivingEntity owner, Limb limb) {
      this((EntityType)ModEntities.GIB, level);
      this.entityData.set(DATA_LIMB, limb.ordinal());
      this.entityData.set(DATA_APPEARANCE, GibHelper.appearanceFor(owner).ordinal());
      this.entityData.set(DATA_OWNER, Optional.of(EntityReference.of(owner)));
      this.entityData.set(DATA_BLEEDS, GibHelper.canBleed(owner));
      this.entityData.set(DATA_HEAD_ITEM, limb == Limb.HEAD ? owner.getItemBySlot(EquipmentSlot.HEAD).copy() : ItemStack.EMPTY);
      this.entityData.set(DATA_ARM_ITEM, limb.isArm() ? owner.getItemBySlot(GibHelper.armEquipmentSlot(owner, limb)).copy() : ItemStack.EMPTY);
      this.entityData.set(DATA_SOURCE_NAME_KEY, owner.getType().getDescriptionId());
      if (owner instanceof VillagerDataHolder holder) {
         VillagerData villagerData = holder.getVillagerData();
         this.entityData.set(DATA_VILLAGER_TYPE, BuiltInRegistries.VILLAGER_TYPE.getId(villagerData.type().value()));
         this.entityData.set(DATA_VILLAGER_PROFESSION, BuiltInRegistries.VILLAGER_PROFESSION.getId(villagerData.profession().value()));
         this.entityData.set(DATA_VILLAGER_LEVEL, villagerData.level());
      } else {
         this.entityData.set(DATA_VILLAGER_TYPE, -1);
         this.entityData.set(DATA_VILLAGER_PROFESSION, -1);
         this.entityData.set(DATA_VILLAGER_LEVEL, 1);
      }

      Vec3 origin = GibHelper.limbOrigin(owner, limb);
      this.setPos(origin);
      this.setYRot(owner.getYHeadRot());
      this.setXRot(limb == Limb.HEAD ? owner.getXRot() : -90.0F);
      this.yRotO = this.getYRot();
      this.xRotO = this.getXRot();
      this.setDeltaMovement(GibHelper.launchVelocity(owner, limb));
      this.pitchSpin = GibHelper.pitchSpin(owner, limb);
      this.yawSpin = GibHelper.yawSpin(owner, limb);
      this.refreshDimensions();
   }

   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      builder.define(DATA_LIMB, Limb.HEAD.ordinal());
      builder.define(DATA_APPEARANCE, GibEntity.Appearance.ZOMBIE.ordinal());
      builder.define(DATA_OWNER, Optional.empty());
      builder.define(DATA_BLEEDS, false);
      builder.define(DATA_HEAD_ITEM, ItemStack.EMPTY);
      builder.define(DATA_ARM_ITEM, ItemStack.EMPTY);
      builder.define(DATA_SOURCE_NAME_KEY, "entity.minecraft.zombie");
      builder.define(DATA_VILLAGER_TYPE, -1);
      builder.define(DATA_VILLAGER_PROFESSION, -1);
      builder.define(DATA_VILLAGER_LEVEL, 1);
   }

   public void tick() {
      super.tick();
      this.xo = this.getX();
      this.yo = this.getY();
      this.zo = this.getZ();
      this.yRotO = this.getYRot();
      this.xRotO = this.getXRot();
      if (this.onGround() && !this.isSupportedBy(this.blockPosition().below())) {
         this.setOnGround(false);
      }

      Vec3 motion = this.getDeltaMovement();
      this.move(MoverType.SELF, motion);
      Vec3 updatedMotion = this.getDeltaMovement();
      updatedMotion = updatedMotion.add((double)0.0F, -0.08, (double)0.0F);
      updatedMotion = new Vec3(updatedMotion.x * 0.91, updatedMotion.y * 0.98, updatedMotion.z * 0.91);
      if (this.onGround()) {
         ++this.groundTime;
         this.setXRot(this.getXRot() + (-90.0F - this.getXRot() % 360.0F) * 0.5F);
         updatedMotion = new Vec3(updatedMotion.x * 0.8, updatedMotion.y * 0.8, updatedMotion.z * 0.8);
      } else {
         this.groundTime = Math.max(0, this.groundTime - 1);
         this.setXRot(this.getXRot() + this.pitchSpin);
         this.setYRot(this.getYRot() + this.yawSpin);
         this.pitchSpin *= 0.98F;
         this.yawSpin *= 0.98F;
      }

      this.setDeltaMovement(updatedMotion);
      if (!this.level().isClientSide()) {
         this.pushNearbyEntities();
         if (this.tickCount > (Integer)Config.COMMON.gibTime.get() || this.groundTime > (Integer)Config.COMMON.gibGroundTime.get() + 20) {
            this.discard();
         }
      }

   }

   private void pushNearbyEntities() {
      for(Entity entity : this.level().getEntities(this, this.getBoundingBox().inflate(0.15, (double)0.0F, 0.15), Entity::isPushable)) {
         entity.push(this);
      }

   }

   public boolean isPushable() {
      return true;
   }

   public boolean canBeCollidedWith() {
      return this.isAlive();
   }

   public boolean isPickable() {
      return this.isAlive();
   }

   public EntityDimensions getDimensions(Pose pose) {
      Limb limb = this.limb();
      if (limb == Limb.HEAD) {
         EntityDimensions var10000;
         switch (this.appearance()) {
            case COW:
               var10000 = EntityDimensions.fixed(0.62F, 0.55F);
               break;
            case PIG:
            case SHEEP:
               var10000 = EntityDimensions.fixed(0.5F, 0.5F);
               break;
            case CHICKEN:
               var10000 = EntityDimensions.fixed(0.28F, 0.34F);
               break;
            default:
               var10000 = isSkeletonAppearance(this.appearance()) ? EntityDimensions.fixed(0.55F, 0.44F) : EntityDimensions.fixed(0.5F, 0.5F);
         }

         return var10000;
      } else {
         return limb.isLeg() ? EntityDimensions.fixed(0.25F, 0.38F) : EntityDimensions.fixed(0.2F, 0.25F);
      }
   }

   protected void readAdditionalSaveData(ValueInput input) {
      this.entityData.set(DATA_LIMB, input.getIntOr("Limb", Limb.HEAD.ordinal()));
      this.entityData.set(DATA_APPEARANCE, input.getIntOr("Appearance", GibEntity.Appearance.ZOMBIE.ordinal()));
      this.entityData.set(DATA_BLEEDS, input.getBooleanOr("Bleeds", false));
      this.entityData.set(DATA_HEAD_ITEM, input.read("HeadItem", ItemStack.CODEC).orElse(ItemStack.EMPTY));
      this.entityData.set(DATA_ARM_ITEM, input.read("ArmItem", ItemStack.CODEC).orElse(ItemStack.EMPTY));
      this.entityData.set(DATA_SOURCE_NAME_KEY, input.getStringOr("SourceNameKey", this.appearance().defaultEntityTranslationKey()));
      this.entityData.set(DATA_VILLAGER_TYPE, input.getIntOr("VillagerType", -1));
      this.entityData.set(DATA_VILLAGER_PROFESSION, input.getIntOr("VillagerProfession", -1));
      this.entityData.set(DATA_VILLAGER_LEVEL, input.getIntOr("VillagerLevel", 1));
      input.read("Owner", UUIDUtil.CODEC).ifPresent((uuid) -> this.entityData.set(DATA_OWNER, Optional.of(EntityReference.of(uuid))));
      this.pitchSpin = input.getFloatOr("PitchSpin", 0.0F);
      this.yawSpin = input.getFloatOr("YawSpin", 0.0F);
      this.groundTime = input.getIntOr("GroundTime", 0);
      this.refreshDimensions();
   }

   protected void addAdditionalSaveData(ValueOutput output) {
      output.putInt("Limb", (Integer)this.entityData.get(DATA_LIMB));
      output.putInt("Appearance", (Integer)this.entityData.get(DATA_APPEARANCE));
      output.putBoolean("Bleeds", (Boolean)this.entityData.get(DATA_BLEEDS));
      if (!this.headItem().isEmpty()) {
         output.store("HeadItem", ItemStack.CODEC, this.headItem());
      }

      if (!this.armItem().isEmpty()) {
         output.store("ArmItem", ItemStack.CODEC, this.armItem());
      }

      output.putString("SourceNameKey", this.sourceNameKey());
      if (this.villagerTypeId() >= 0) {
         output.putInt("VillagerType", this.villagerTypeId());
         output.putInt("VillagerProfession", this.villagerProfessionId());
         output.putInt("VillagerLevel", this.villagerLevel());
      }

      this.ownerUuid().ifPresent((uuid) -> output.store("Owner", UUIDUtil.CODEC, uuid));
      output.putFloat("PitchSpin", this.pitchSpin);
      output.putFloat("YawSpin", this.yawSpin);
      output.putInt("GroundTime", this.groundTime);
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
      return new ClientboundAddEntityPacket(this, serverEntity);
   }

   public Limb limb() {
      return Limb.fromIndex((Integer)this.entityData.get(DATA_LIMB));
   }

   public Appearance appearance() {
      int ordinal = Mth.clamp((Integer)this.entityData.get(DATA_APPEARANCE), 0, GibEntity.Appearance.values().length - 1);
      return GibEntity.Appearance.values()[ordinal];
   }

   public Optional<UUID> ownerUuid() {
      return ((Optional<EntityReference<LivingEntity>>)this.entityData.get(DATA_OWNER)).map(EntityReference::getUUID);
   }

   public boolean bleeds() {
      return (Boolean)this.entityData.get(DATA_BLEEDS);
   }

   public ItemStack headItem() {
      return (ItemStack)this.entityData.get(DATA_HEAD_ITEM);
   }

   public ItemStack armItem() {
      return (ItemStack)this.entityData.get(DATA_ARM_ITEM);
   }

   public float alpha(float partialTick) {
      int groundFadeStart = (Integer)Config.COMMON.gibGroundTime.get();
      return this.groundTime <= groundFadeStart ? 1.0F : Mth.clamp(1.0F - ((float)(this.groundTime - groundFadeStart) + partialTick) / 20.0F, 0.0F, 1.0F);
   }

   public String sourceNameKey() {
      String key = (String)this.entityData.get(DATA_SOURCE_NAME_KEY);
      return key != null && !key.isBlank() ? key : this.appearance().defaultEntityTranslationKey();
   }

   public int villagerTypeId() {
      return (Integer)this.entityData.get(DATA_VILLAGER_TYPE);
   }

   public int villagerProfessionId() {
      return (Integer)this.entityData.get(DATA_VILLAGER_PROFESSION);
   }

   public int villagerLevel() {
      return (Integer)this.entityData.get(DATA_VILLAGER_LEVEL);
   }

   public Component getName() {
      return Component.translatable("entity.mobamputation.gib.named", new Object[]{Component.translatable(this.sourceNameKey()), this.limb().displayName()});
   }

   public static boolean isSkeletonAppearance(Appearance appearance) {
      return appearance == GibEntity.Appearance.SKELETON || appearance == GibEntity.Appearance.STRAY || appearance == GibEntity.Appearance.WITHER_SKELETON;
   }

   static {
      DATA_LIMB = SynchedEntityData.defineId(GibEntity.class, EntityDataSerializers.INT);
      DATA_APPEARANCE = SynchedEntityData.defineId(GibEntity.class, EntityDataSerializers.INT);
      DATA_OWNER = SynchedEntityData.defineId(GibEntity.class, EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE);
      DATA_BLEEDS = SynchedEntityData.defineId(GibEntity.class, EntityDataSerializers.BOOLEAN);
      DATA_HEAD_ITEM = SynchedEntityData.defineId(GibEntity.class, EntityDataSerializers.ITEM_STACK);
      DATA_ARM_ITEM = SynchedEntityData.defineId(GibEntity.class, EntityDataSerializers.ITEM_STACK);
      DATA_SOURCE_NAME_KEY = SynchedEntityData.defineId(GibEntity.class, EntityDataSerializers.STRING);
      DATA_VILLAGER_TYPE = SynchedEntityData.defineId(GibEntity.class, EntityDataSerializers.INT);
      DATA_VILLAGER_PROFESSION = SynchedEntityData.defineId(GibEntity.class, EntityDataSerializers.INT);
      DATA_VILLAGER_LEVEL = SynchedEntityData.defineId(GibEntity.class, EntityDataSerializers.INT);
   }

   public static enum Appearance {
      ZOMBIE,
      HUSK,
      DROWNED,
      ZOMBIE_VILLAGER,
      ZOMBIFIED_PIGLIN,
      SKELETON,
      STRAY,
      WITHER_SKELETON,
      PLAYER,
      COW,
      PIG,
      SHEEP,
      CHICKEN;

      public String defaultEntityTranslationKey() {
         String var10000;
         switch (this) {
            case COW -> var10000 = "entity.minecraft.cow";
            case PIG -> var10000 = "entity.minecraft.pig";
            case SHEEP -> var10000 = "entity.minecraft.sheep";
            case CHICKEN -> var10000 = "entity.minecraft.chicken";
            case ZOMBIE -> var10000 = "entity.minecraft.zombie";
            case HUSK -> var10000 = "entity.minecraft.husk";
            case DROWNED -> var10000 = "entity.minecraft.drowned";
            case ZOMBIE_VILLAGER -> var10000 = "entity.minecraft.zombie_villager";
            case ZOMBIFIED_PIGLIN -> var10000 = "entity.minecraft.zombified_piglin";
            case SKELETON -> var10000 = "entity.minecraft.skeleton";
            case STRAY -> var10000 = "entity.minecraft.stray";
            case WITHER_SKELETON -> var10000 = "entity.minecraft.wither_skeleton";
            case PLAYER -> var10000 = "entity.minecraft.player";
            default -> throw new IncompatibleClassChangeError();
         }

         return var10000;
      }

      // $FF: synthetic method
      private static Appearance[] $values() {
         return new Appearance[]{ZOMBIE, HUSK, DROWNED, ZOMBIE_VILLAGER, ZOMBIFIED_PIGLIN, SKELETON, STRAY, WITHER_SKELETON, PLAYER, COW, PIG, SHEEP, CHICKEN};
      }
   }
}
