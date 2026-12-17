package com.trainguy9512.locomotion.mixin.game;

import com.trainguy9512.locomotion.sound.LocomotionSounds;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundManager.class)
public abstract class MixinSoundManager {

    @Shadow
    @Nullable
    public abstract WeighedSoundEvents getSoundEvent(Identifier location);

    @Inject(method = "play", at = @At("HEAD"), cancellable = true)
    private void locomotion$suppressDuplicateNoDamageSound(SoundInstance sound, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
        if (!LocomotionSounds.isEnabled() || sound == null) {
            return;
        }
        Identifier id = sound.getIdentifier();
        if ("minecraft".equals(id.getNamespace())
                && "entity.player.attack.nodamage".equals(id.getPath())
                && LocomotionSounds.wasSwingPlayedRecently()) {
            cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
        }
    }

    @Inject(method = "getSoundEvent", at = @At("HEAD"), cancellable = true)
    private void locomotion$remapVanillaCombatSounds(Identifier location, CallbackInfoReturnable<WeighedSoundEvents> cir) {
        Identifier remapped = LocomotionSounds.remapVanillaSound(location);
        if (remapped != null) {
            WeighedSoundEvents events = this.getSoundEvent(remapped);
            if (events != null) {
                cir.setReturnValue(events);
            }
        }
    }
}
