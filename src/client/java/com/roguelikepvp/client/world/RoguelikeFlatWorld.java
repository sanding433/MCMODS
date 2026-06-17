package com.roguelikepvp.client.world;

import com.roguelikepvp.RoguelikePvpMod;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

public final class RoguelikeFlatWorld {
	public static final ResourceKey<WorldPreset> PRESET = ResourceKey.create(
			Registries.WORLD_PRESET,
			new ResourceLocation(RoguelikePvpMod.MOD_ID, "flat")
	);

	private RoguelikeFlatWorld() {
	}

	public static WorldDimensions createFlatDimensions(RegistryAccess registryAccess) {
		Holder<WorldPreset> holder = resolvePresetHolder(registryAccess.registryOrThrow(Registries.WORLD_PRESET));
		return holder.value().createWorldDimensions();
	}

	public static Holder<WorldPreset> resolvePresetHolder(Registry<WorldPreset> registry) {
		return registry.getHolder(PRESET)
				.or(() -> registry.getHolder(WorldPresets.FLAT))
				.orElseThrow(() -> new IllegalStateException("No superflat preset available in registry"));
	}

	public static void applyDimensions(WorldCreationUiState uiState) {
		Registry<WorldPreset> registry = uiState.getSettings().worldgenLoadContext().registryOrThrow(Registries.WORLD_PRESET);
		Holder<WorldPreset> holder = resolvePresetHolder(registry);
		uiState.updateDimensions((ignored, current) -> holder.value().createWorldDimensions());
	}
}
