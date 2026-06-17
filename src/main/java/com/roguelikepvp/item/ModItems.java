package com.roguelikepvp.item;

import com.roguelikepvp.RoguelikePvpMod;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class ModItems {
	public static final Item SCORE_TOKEN = register("score_token", new ScoreTokenItem(new Item.Properties()));
	public static final CreativeModeTab ROGUELIKE_PVP_GROUP = Registry.register(
			BuiltInRegistries.CREATIVE_MODE_TAB,
			new ResourceLocation(RoguelikePvpMod.MOD_ID, "roguelike_pvp"),
			FabricItemGroup.builder()
					.title(Component.translatable("itemGroup.roguelikepvp.roguelike_pvp"))
					.icon(() -> new ItemStack(SCORE_TOKEN))
					.displayItems((displayContext, entries) -> entries.accept(SCORE_TOKEN))
					.build()
	);

	public static void register() {
		// Items and creative tab are registered during static initialization.
	}

	private static Item register(String name, Item item) {
		return Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(RoguelikePvpMod.MOD_ID, name), item);
	}

	public static class ScoreTokenItem extends Item {
		public ScoreTokenItem(Properties properties) {
			super(properties);
		}

		@Override
		public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
			tooltip.add(Component.translatable("item.roguelikepvp.score_token.lore").withStyle(ChatFormatting.GRAY));
		}
	}
}
