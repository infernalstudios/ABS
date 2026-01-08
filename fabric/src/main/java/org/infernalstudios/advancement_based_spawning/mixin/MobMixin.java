package org.infernalstudios.advancement_based_spawning.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import org.infernalstudios.advancement_based_spawning.Abs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.jetbrains.annotations.Nullable;

@Mixin(Mob.class)
public class MobMixin {

    @Inject(method = "checkSpawnRules", at = @At("RETURN"), cancellable = true)
    private void abs$checkSpawnRules(LevelAccessor level, MobSpawnType reason, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) {
            if (Abs.shouldCancelSpawn(level, (Mob) (Object) this, reason)) {
                cir.setReturnValue(false);
            }
        }
    }

    @Inject(method = "finalizeSpawn", at = @At("HEAD"), cancellable = true)
    private void abs$finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag, CallbackInfoReturnable<SpawnGroupData> cir) {
        if (Abs.shouldCancelSpawn(level, (Mob) (Object) this, reason)) {
            ((Mob) (Object) this).discard();
            cir.setReturnValue(null);
        }
    }
}