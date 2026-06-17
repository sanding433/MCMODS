package com.roguelikepvp.client.mixin;

import com.roguelikepvp.client.world.RoguelikeFlatWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreateWorldScreen.class)
public class CreateWorldScreenMixin {
	@Inject(method = "openFresh", at = @At("TAIL"))
	private static void roguelikepvp$forceFlatAfterOpen(Minecraft client, Screen parent, CallbackInfo ci) {
		if (client.screen instanceof CreateWorldScreen screen) {
			RoguelikeFlatWorld.applyDimensions(screen.getUiState());
		}
	}

	@Inject(method = "onCreate", at = @At("HEAD"))
	private void roguelikepvp$forceFlatBeforeCreate(CallbackInfo ci) {
		CreateWorldScreen screen = (CreateWorldScreen) (Object) this;
		RoguelikeFlatWorld.applyDimensions(screen.getUiState());
	}
}
