package org.infernalstudios.advancement_based_spawning;

import java.util.HashMap;
import java.util.Map;

import org.infernalstudios.advancement_based_spawning.rules.AdvancementRule;
import org.infernalstudios.advancement_based_spawning.rules.SpawningRules;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.advancements.Advancement;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;

public class Abs {
	public static final String MODID = "advancement_based_spawning";
	public static Map<ResourceLocation, AdvancementRule> abs = new HashMap<>();
	public static final Logger LOGGER = LogUtils.getLogger();

	public static boolean shouldCancelSpawn(LevelAccessor level, Entity entity, MobSpawnType spawnReason) {
		Player nearestPlayer = level.getNearestPlayer(TargetingConditions.forNonCombat().range(64.0D), entity.position().x, entity.position().y, entity.position().z);

		if (nearestPlayer instanceof ServerPlayer serverPlayer) {
			AdvancementRule removedRule = null;
			boolean wantsToDeny = false;

			for (ResourceLocation advancement : abs.keySet()) {
				AdvancementRule advancementRule = abs.get(advancement);
				SpawningRules rules = hasAdvancement(serverPlayer, advancement) ? advancementRule.getWith() : advancementRule.getWithout();

				if (rules.getExcluded().getTypes().contains(spawnReason)) {
					// Updated to use BuiltInRegistries for 1.20.1
					if (rules.getExcluded().getEntities().contains(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()))) {
						wantsToDeny = true;

						if (removedRule != null) {
							removedRule = AdvancementRule.handleMerge(advancementRule, removedRule);
						} else {
							removedRule = advancementRule;
						}
					}
				}
			}

			for (ResourceLocation advancement : abs.keySet()) {
				AdvancementRule advancementRule = abs.get(advancement);
				SpawningRules rules = hasAdvancement(serverPlayer, advancement) ? advancementRule.getWith() : advancementRule.getWithout();

				if (rules.getIncluded().getTypes().contains(spawnReason)) {
					if (rules.getIncluded().getEntities().contains(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()))) {
						if (removedRule != null) {
							if (advancementRule.getPriority() > removedRule.getPriority()) {
								wantsToDeny = false;
							}
						}
					}
				}
			}

			return wantsToDeny;
		}
		return false;
	}

	private static boolean hasAdvancement(ServerPlayer serverPlayer, ResourceLocation adv) {
		Advancement advancement = serverPlayer.getServer().getAdvancements().getAdvancement(adv);
		return advancement != null && serverPlayer.getAdvancements().getOrStartProgress(advancement).isDone();
	}
}