package org.infernalstudios.advancement_based_spawning;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.infernalstudios.advancement_based_spawning.rules.AdvancementRule;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.NotNull;

public class AbsLoader extends SimpleJsonResourceReloadListener {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

	public AbsLoader() {
		super(GSON, "abs");
	}

	@Override
	protected void apply(Map<ResourceLocation, JsonElement> elements, @NotNull ResourceManager resourceManager, @NotNull ProfilerFiller profiler) {
		Abs.abs.clear();

		Map<ResourceLocation, AdvancementRule> abs = elements.values().stream().flatMap((element) -> element.getAsJsonObject().entrySet().stream())
				.sorted(Comparator.comparingInt((entry) -> entry.getValue().getAsJsonObject().has("priority") ? entry.getValue().getAsJsonObject().get("priority").getAsInt() : 1000))
				.map((entry) -> Map.entry(entry.getKey(), AdvancementRule.decode(entry.getValue().getAsJsonObject())))
				.sorted(Comparator.comparingInt(a -> a.getValue().getPriority()))
				.collect(Collectors.toMap((entry) -> ResourceLocation.parse(entry.getKey()), Map.Entry::getValue, AdvancementRule::handleMerge, LinkedHashMap::new));

		Abs.abs.putAll(abs);
	}
}