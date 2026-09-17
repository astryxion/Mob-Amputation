package com.astryxion.mobamputation.client.gui;

import java.util.function.Consumer;
import com.astryxion.mobamputation.common.core.AmputationRuleConfig;
import com.astryxion.mobamputation.common.core.Config;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class MobAmputationConfigScreen extends Screen {
   private static final Component TITLE = Component.translatable("mobamputation.config.title");
   private static final Component AMPUTATED_PART_LIFETIME_LABEL = Component.translatable("mobamputation.config.amputated_part_lifetime");
   private static final Component AMPUTATED_PART_LIFETIME_TOOLTIP = Component.translatable("mobamputation.config.amputated_part_lifetime.tooltip");
   private static final Component INFINITE_BLOOD_LABEL = Component.translatable("mobamputation.config.infinite_blood");
   private static final Component INFINITE_BLOOD_TOOLTIP = Component.translatable("mobamputation.config.infinite_blood.tooltip");
   private static final Component ARM_AMPUTATION_LABEL = Component.translatable("mobamputation.config.enable_arm_amputation");
   private static final Component HEAD_AMPUTATION_LABEL = Component.translatable("mobamputation.config.enable_head_amputation");
   private static final Component LEG_AMPUTATION_LABEL = Component.translatable("mobamputation.config.enable_leg_amputation");
   private static final Component ANIMAL_DECAPITATION_LABEL = Component.translatable("mobamputation.config.enable_animal_decapitation");
   private static final Component DELAYED_DEATH_AFTER_DECAPITATION_LABEL = Component.translatable("mobamputation.config.delayed_death_after_decapitation");
   private static final Component DELAYED_DEATH_AFTER_DECAPITATION_TOOLTIP = Component.translatable("mobamputation.config.delayed_death_after_decapitation.tooltip");
   private static final Component RESET_SETTINGS_LABEL = Component.translatable("mobamputation.config.reset_settings");
   private static final Component TOGGLE_ON;
   private static final Component TOGGLE_OFF;
   private final Screen parent;
   private int amputatedPartLifetimeSeconds = Config.getAmputatedPartLifetimeSeconds();
   private boolean infiniteBloodParticles;
   private boolean armAmputationEnabled;
   private boolean headAmputationEnabled;
   private boolean legAmputationEnabled;
   private boolean animalDecapitationEnabled;
   private double delayedDeathAfterDecapitationSeconds;
   private EditBox amputatedPartLifetimeField;
   private EditBox delayedDeathAfterDecapitationField;
   private int lifetimeLabelX;
   private int lifetimeLabelY;
   private int delayedDeathLabelX;
   private int delayedDeathLabelY;

   public MobAmputationConfigScreen(Screen parent) {
      super(TITLE);
      this.infiniteBloodParticles = (Boolean)Config.CLIENT.infiniteBloodParticles.get();
      this.armAmputationEnabled = (Boolean)Config.COMMON.enableArmAmputation.get();
      this.headAmputationEnabled = (Boolean)Config.COMMON.enableHeadAmputation.get();
      this.legAmputationEnabled = (Boolean)Config.COMMON.enableLegAmputation.get();
      this.animalDecapitationEnabled = (Boolean)Config.COMMON.enableAnimalDecapitation.get();
      this.delayedDeathAfterDecapitationSeconds = Config.getHeadlessDeathDelaySeconds();
      this.parent = parent;
   }

   protected void init() {
      super.init();
      this.clearWidgets();
      int centerX = this.width / 2;
      int y = this.height / 4;
      int buttonWidth = 220;
      int buttonHeight = 20;
      int left = centerX - buttonWidth / 2;
      this.lifetimeLabelX = left;
      this.lifetimeLabelY = y - 12;
      this.amputatedPartLifetimeField = new EditBox(this.font, left, y, buttonWidth, buttonHeight, AMPUTATED_PART_LIFETIME_LABEL) {
         @Override
         public void insertText(String text) {
            String before = this.getValue();
            super.insertText(text);
            String value = this.getValue();
            if (!(value.isEmpty() || value.chars().allMatch(Character::isDigit))) {
               this.setValue(before);
            }
         }
      };
      this.amputatedPartLifetimeField.setValue(Integer.toString(this.amputatedPartLifetimeSeconds));
      this.amputatedPartLifetimeField.setTooltip(Tooltip.create(AMPUTATED_PART_LIFETIME_TOOLTIP));
      this.amputatedPartLifetimeField.setResponder((value) -> this.updateLifetimeFieldState());
      this.addRenderableWidget(this.amputatedPartLifetimeField);
      this.updateLifetimeFieldState();
      y += 28;
      this.addRenderableWidget(this.createToggle(left, y, buttonWidth, buttonHeight, INFINITE_BLOOD_LABEL, INFINITE_BLOOD_TOOLTIP, this.infiniteBloodParticles, (value) -> this.infiniteBloodParticles = value));
      y += 24;
      this.addRenderableWidget(this.createToggle(left, y, buttonWidth, buttonHeight, ARM_AMPUTATION_LABEL, (Component)null, this.armAmputationEnabled, (value) -> this.armAmputationEnabled = value));
      y += 24;
      this.addRenderableWidget(this.createToggle(left, y, buttonWidth, buttonHeight, HEAD_AMPUTATION_LABEL, (Component)null, this.headAmputationEnabled, (value) -> this.headAmputationEnabled = value));
      y += 24;
      this.addRenderableWidget(this.createToggle(left, y, buttonWidth, buttonHeight, LEG_AMPUTATION_LABEL, (Component)null, this.legAmputationEnabled, (value) -> this.legAmputationEnabled = value));
      y += 24;
      this.addRenderableWidget(this.createToggle(left, y, buttonWidth, buttonHeight, ANIMAL_DECAPITATION_LABEL, (Component)null, this.animalDecapitationEnabled, (value) -> this.animalDecapitationEnabled = value));
      y += 34;
      this.delayedDeathLabelX = left;
      this.delayedDeathLabelY = y - 14;
      this.delayedDeathAfterDecapitationField = new EditBox(this.font, left, y, buttonWidth, buttonHeight, DELAYED_DEATH_AFTER_DECAPITATION_LABEL) {
         @Override
         public void insertText(String text) {
            String before = this.getValue();
            super.insertText(text);
            if (!MobAmputationConfigScreen.this.isDecimalInput(this.getValue())) {
               this.setValue(before);
            }
         }
      };
      this.delayedDeathAfterDecapitationField.setValue(this.formatSeconds(this.delayedDeathAfterDecapitationSeconds));
      this.delayedDeathAfterDecapitationField.setTooltip(Tooltip.create(DELAYED_DEATH_AFTER_DECAPITATION_TOOLTIP));
      this.delayedDeathAfterDecapitationField.setResponder((value) -> this.updateDelayedDeathFieldState());
      this.addRenderableWidget(this.delayedDeathAfterDecapitationField);
      this.updateDelayedDeathFieldState();
      y += 36;
      int actionButtonWidth = 68;
      this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), (button) -> this.saveAndClose()).bounds(centerX - 106, y, actionButtonWidth, 20).build());
      this.addRenderableWidget(Button.builder(RESET_SETTINGS_LABEL, (button) -> this.resetSettings()).bounds(centerX - 34, y, actionButtonWidth, 20).build());
      this.addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), (button) -> this.onClose()).bounds(centerX + 38, y, actionButtonWidth, 20).build());
   }

   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
      this.extractBackground(graphics, mouseX, mouseY, partialTick);
      graphics.centeredText(this.font, this.title, this.width / 2, 20, 16777215);
      graphics.text(this.font, AMPUTATED_PART_LIFETIME_LABEL, this.lifetimeLabelX, this.lifetimeLabelY, 16777215, false);
      graphics.text(this.font, DELAYED_DEATH_AFTER_DECAPITATION_LABEL, this.delayedDeathLabelX, this.delayedDeathLabelY, 16777215, false);
      super.extractRenderState(graphics, mouseX, mouseY, partialTick);
   }

   public void onClose() {
      this.minecraft.gui.setScreen(this.parent);
   }

   private void saveAndClose() {
      this.updateLifetimeFieldState();
      this.amputatedPartLifetimeField.setValue(Integer.toString(this.amputatedPartLifetimeSeconds));
      this.updateDelayedDeathFieldState();
      this.delayedDeathAfterDecapitationField.setValue(this.formatSeconds(this.delayedDeathAfterDecapitationSeconds));
      Config.setAmputatedPartLifetimeSeconds(this.amputatedPartLifetimeSeconds);
      Config.CLIENT.infiniteBloodParticles.set(this.infiniteBloodParticles);
      Config.COMMON.enableArmAmputation.set(this.armAmputationEnabled);
      Config.COMMON.enableHeadAmputation.set(this.headAmputationEnabled);
      Config.COMMON.enableLegAmputation.set(this.legAmputationEnabled);
      Config.COMMON.enableAnimalDecapitation.set(this.animalDecapitationEnabled);
      Config.setHeadlessDeathDelaySeconds(this.delayedDeathAfterDecapitationSeconds);
      Config.CLIENT_SPEC.save();
      Config.COMMON_SPEC.save();
      Config.onCommonConfigReload();
      AmputationRuleConfig.reload();
      this.onClose();
   }

   private void resetSettings() {
      this.amputatedPartLifetimeSeconds = Config.getDefaultAmputatedPartLifetimeSeconds();
      this.infiniteBloodParticles = false;
      this.armAmputationEnabled = true;
      this.headAmputationEnabled = true;
      this.legAmputationEnabled = true;
      this.animalDecapitationEnabled = false;
      this.delayedDeathAfterDecapitationSeconds = Config.getDefaultHeadlessDeathDelaySeconds();
      this.init();
   }

   private CycleButton<Boolean> createToggle(int x, int y, int width, int height, Component label, Component tooltip, boolean initialValue, Consumer<Boolean> consumer) {
      CycleButton.Builder<Boolean> builder = CycleButton.builder(this::toggleValue, initialValue).withValues(new Boolean[]{Boolean.TRUE, Boolean.FALSE});
      if (tooltip != null) {
         builder = builder.withTooltip((value) -> Tooltip.create(tooltip));
      }

      return builder.create(x, y, width, height, label, (button, value) -> consumer.accept(value));
   }

   private Component toggleValue(boolean value) {
      return value ? TOGGLE_ON : TOGGLE_OFF;
   }

   private void updateLifetimeFieldState() {
      String value = this.amputatedPartLifetimeField.getValue();
      if (value.isBlank()) {
         this.amputatedPartLifetimeField.setTextColor(14737632);
      } else {
         try {
            int parsed = Integer.parseInt(value);
            if (parsed > 300) {
               this.amputatedPartLifetimeField.setValue(Integer.toString(300));
               parsed = 300;
            }

            this.amputatedPartLifetimeSeconds = Mth.clamp(parsed, 1, 300);
         } catch (NumberFormatException var3) {
            this.amputatedPartLifetimeSeconds = Config.getAmputatedPartLifetimeSeconds();
         }

         this.amputatedPartLifetimeField.setTextColor(14737632);
      }
   }

   private void updateDelayedDeathFieldState() {
      String value = this.delayedDeathAfterDecapitationField.getValue();
      if (value.isBlank()) {
         this.delayedDeathAfterDecapitationField.setTextColor(14737632);
      } else {
         try {
            double parsed = Double.parseDouble(value);
            if (parsed > (double)30.0F) {
               this.delayedDeathAfterDecapitationField.setValue(this.formatSeconds((double)30.0F));
               parsed = (double)30.0F;
            }

            this.delayedDeathAfterDecapitationSeconds = Mth.clamp(parsed, (double)0.0F, (double)30.0F);
         } catch (NumberFormatException var4) {
            this.delayedDeathAfterDecapitationSeconds = Config.getHeadlessDeathDelaySeconds();
         }

         this.delayedDeathAfterDecapitationField.setTextColor(14737632);
      }
   }

   private boolean isDecimalInput(String value) {
      if (value.isEmpty()) {
         return true;
      } else {
         boolean seenDecimal = false;

         for(int i = 0; i < value.length(); ++i) {
            char character = value.charAt(i);
            if (character == '.') {
               if (seenDecimal) {
                  return false;
               }

               seenDecimal = true;
            } else if (!Character.isDigit(character)) {
               return false;
            }
         }

         return true;
      }
   }

   private String formatSeconds(double seconds) {
      return Math.abs(seconds - Math.rint(seconds)) < 1.0E-6 ? Integer.toString((int)Math.rint(seconds)) : Double.toString(seconds);
   }

   static {
      TOGGLE_ON = CommonComponents.OPTION_ON.copy().withStyle(ChatFormatting.GREEN);
      TOGGLE_OFF = CommonComponents.OPTION_OFF.copy().withStyle(ChatFormatting.RED);
   }
}
