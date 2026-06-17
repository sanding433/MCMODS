package com.roguelikepvp.client.mixin;

import com.roguelikepvp.client.world.RoguelikeFlatWorld;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldCreationUiState.class)
public class WorldCreationUiStateMixin {
	@Shadow
	private WorldCreationUiState.WorldTypeEntry worldType;

	@Inject(method = "<init>", at = @At("TAIL"))
	private void roguelikepvp$applyFlatAtInit(CallbackInfo ci) {
		roguelikepvp$applyFlat();
	}

	@Inject(method = "setWorldType", at = @At("HEAD"), cancellable = true)
	private void roguelikepvp$blockWorldTypeChange(WorldCreationUiState.WorldTypeEntry worldTypeEntry, CallbackInfo ci) {
		roguelikepvp$applyFlat();
		ci.cancel();
	}

	@Inject(method = "setSettings", at = @At("TAIL"))
	private void roguelikepvp$forceFlatOnSettingsChange(
			net.minecraft.client.gui.screens.worldselection.WorldCreationContext context,
			CallbackInfo ci
	) {
		roguelikepvp$applyFlat();
	}

	private void roguelikepvp$applyFlat() {
		WorldCreationUiState self = (WorldCreationUiState) (Object) this;
		Holder<WorldPreset> holder = RoguelikeFlatWorld.resolvePresetHolder(
				self.getSettings().worldgenLoadContext().registryOrThrow(Registries.WORLD_PRESET)
		);
		RoguelikeFlatWorld.applyDimensions(self);
		this.worldType = new WorldCreationUiState.WorldTypeEntry(holder);
	}
}
