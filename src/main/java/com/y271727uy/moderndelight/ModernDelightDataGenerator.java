package com.y271727uy.moderndelight;

import com.y271727uy.moderndelight.gen.ModBlockTagGenerator;
import com.y271727uy.moderndelight.gen.ModBlockLootGenerator;
import com.y271727uy.moderndelight.gen.ModRecipeGenerator;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ModernDelightMain.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModernDelightDataGenerator {
	private ModernDelightDataGenerator() {
	}

	@SubscribeEvent
	public static void gatherData(GatherDataEvent event) {
		ModernDelightMain.LOGGER.info("Forge data generation hook registered for {}", ModernDelightMain.MOD_ID);
		// Most data lives in src/generated/resources (synced from upstream); these only fill gaps there.
		event.getGenerator().addProvider(event.includeServer(), new ModBlockTagGenerator());
		event.getGenerator().addProvider(event.includeServer(), new ModBlockLootGenerator(event.getGenerator().getPackOutput()));
		event.getGenerator().addProvider(event.includeServer(), new ModRecipeGenerator(event.getGenerator().getPackOutput()));
	}
}
