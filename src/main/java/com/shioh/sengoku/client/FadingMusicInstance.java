package com.shioh.sengoku.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

@Environment(EnvType.CLIENT)
public class FadingMusicInstance extends AbstractTickableSoundInstance {
   private float targetVolume;
   private float volumeStep;

   protected FadingMusicInstance(SoundEvent event, float initialVolume) {
      super(event, SoundSource.MUSIC, RandomSource.create());
      this.volume = initialVolume;
      this.targetVolume = initialVolume;
      this.volumeStep = 0.0F;
      this.looping = false;
      this.delay = 0;
      this.relative = true;
   }

   public static FadingMusicInstance forMusic(SoundEvent event, float volume) {
      return new FadingMusicInstance(event, volume);
   }

   public void setTargetVolume(float target, int ticks) {
      this.targetVolume = Math.max(0.01F, Math.min(1.0F, target));
      if (ticks > 0) {
         this.volumeStep = (this.targetVolume - this.volume) / ticks;
      } else {
         this.volume = this.targetVolume;
         this.volumeStep = 0.0F;
      }
   }

   public boolean isPlaying() {
      return !this.isStopped();
   }

   public boolean hasStopped() {
      return this.isStopped();
   }

   public void tick() {
      if (this.volumeStep != 0.0F) {
         float newVol = this.volume + this.volumeStep;
         if ((!(this.volumeStep > 0.0F) || !(newVol >= this.targetVolume)) && (!(this.volumeStep < 0.0F) || !(newVol <= this.targetVolume))) {
            this.volume = newVol;
         } else {
            this.volume = this.targetVolume;
            this.volumeStep = 0.0F;
         }
      }
   }
}
