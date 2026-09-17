package com.astryxion.mobamputation.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

public class BloodParticle extends TextureSheetParticle {
   private BloodParticle(ClientLevel level, double x, double y, double z, double motionX, double motionY, double motionZ, boolean green, SpriteSet sprites) {
      super(level, x, y, z);
      this.gravity = 0.06F;
      this.setColor(1.0F, green ? 1.0F : 0.0F, 0.0F);
      this.scale(1.2F);
      this.setSize(0.01F, 0.01F);
      this.xd = motionX * 1.2;
      this.yd = motionY * 1.2 + (double)(this.random.nextFloat() * 0.15F);
      this.zd = motionZ * 1.2;
      this.zd *= 0.4 / (double)(this.random.nextFloat() * 0.9F + 0.1F);
      this.xd *= 0.4 / (double)(this.random.nextFloat() * 0.9F + 0.1F);
      this.lifetime = (int)(200.0F + 20.0F / (this.random.nextFloat() * 0.9F + 0.1F));
      this.pickSprite(sprites);
   }

   public void tick() {
      if (this.age++ >= this.lifetime) {
         this.remove();
      } else {
         this.xo = this.x;
         this.yo = this.y;
         this.zo = this.z;
         if (this.xd != (double)0.0F && this.zd != (double)0.0F && !this.onGround) {
            this.yd -= (double)this.gravity;
            this.move(this.xd, this.yd, this.zd);
            this.xd *= (double)0.98F;
            this.yd *= (double)0.98F;
            this.zd *= (double)0.98F;
            if (this.onGround) {
               this.xd *= (double)0.7F;
               this.zd *= (double)0.7F;
               this.y += 0.2;
            }
         }

      }
   }

   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
   }

   public static class Provider implements ParticleProvider<SimpleParticleType> {
      private final SpriteSet sprites;
      private final boolean green;

      public Provider(SpriteSet sprites, boolean green) {
         this.sprites = sprites;
         this.green = green;
      }

      public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double motionX, double motionY, double motionZ) {
         return new BloodParticle(level, x, y, z, motionX, motionY, motionZ, this.green, this.sprites);
      }
   }
}
