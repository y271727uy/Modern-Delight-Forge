package com.y271727uy.moderndelight;

import com.y271727uy.moderndelight.gen.ModBlockTagGenerator;
import com.y271727uy.moderndelight.gen.ModBlockLootGenerator;
import com.y271727uy.moderndelight.gen.ModAdvancementGenerator;
import com.y271727uy.moderndelight.gen.ModFluidTagGenerator;
import com.y271727uy.moderndelight.gen.ModItemTagGenerator;
import com.y271727uy.moderndelight.gen.ModLangCNGenerator;
import com.y271727uy.moderndelight.gen.ModLangGenerator;
import com.y271727uy.moderndelight.gen.ModModelGenerator;
import com.y271727uy.moderndelight.gen.ModRecipeGenerator;
import com.y271727uy.moderndelight.gen.ModWorldGenerator;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(modid = ModernDelightMain.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class ModernDelightDataGenerator {
	private ModernDelightDataGenerator() {
	}

	@SubscribeEvent
	public static void gatherData(GatherDataEvent event) {
		ModernDelightMain.LOGGER.info("Forge data generation hook registered for {}", ModernDelightMain.MOD_ID);
		event.getGenerator().addProvider(true, new ModModelGenerator());
		event.getGenerator().addProvider(true, new ModLangGenerator());
		event.getGenerator().addProvider(true, new ModLangCNGenerator());
		event.getGenerator().addProvider(true, new ModItemTagGenerator());
		event.getGenerator().addProvider(true, new ModFluidTagGenerator());
		event.getGenerator().addProvider(true, new ModBlockTagGenerator());
		event.getGenerator().addProvider(true, new ModBlockLootGenerator(event.getGenerator().getPackOutput()));
		event.getGenerator().addProvider(true, new ModAdvancementGenerator());
		event.getGenerator().addProvider(true, new ModWorldGenerator());
		event.getGenerator().addProvider(true, new ModRecipeGenerator(event.getGenerator().getPackOutput()));
	}
}
