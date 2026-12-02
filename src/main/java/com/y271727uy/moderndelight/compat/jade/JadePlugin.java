package com.y271727uy.moderndelight.compat.jade;

import com.y271727uy.moderndelight.ModernDelightMain;
import com.y271727uy.moderndelight.block.biogas.BiogasDigesterControllerBlock;
import com.y271727uy.moderndelight.block.biogas.BiogasDigesterControllerBlockEntity;
import com.y271727uy.moderndelight.block.biogas.BiogasDigesterIOBlock;
import com.y271727uy.moderndelight.block.biogas.BiogasDigesterIOBlockEntity;
import com.y271727uy.moderndelight.block.biogas.GasCanisterBlock;
import com.y271727uy.moderndelight.block.biogas.GasCanisterBlockEntity;
import com.y271727uy.moderndelight.block.fermenter.IndustrialFermenterBlock;
import com.y271727uy.moderndelight.block.fermenter.IndustrialFermenterBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.AdvanceFurnaceBlock;
import com.y271727uy.moderndelight.block.kitchenware.AdvanceFurnaceBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.FreezerBlock;
import com.y271727uy.moderndelight.block.kitchenware.FreezerBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.OvenBlock;
import com.y271727uy.moderndelight.block.kitchenware.OvenBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.gas_cooking.BakingTrayBlock;
import com.y271727uy.moderndelight.block.kitchenware.gas_cooking.BakingTrayBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.gas_cooking.deep_frying.DeepFryerBlock;
import com.y271727uy.moderndelight.block.kitchenware.gas_cooking.deep_frying.DeepFryerBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.ice_cream_maker.IceCreamMakerBlock;
import com.y271727uy.moderndelight.block.kitchenware.ice_cream_maker.IceCreamMakerBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.juice_extractor.JuiceExtractorBlock;
import com.y271727uy.moderndelight.block.kitchenware.juice_extractor.JuiceExtractorBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.steaming.BambooGrateBlock;
import com.y271727uy.moderndelight.block.kitchenware.steaming.BambooGrateBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.steaming.ElectricSteamerBlock;
import com.y271727uy.moderndelight.block.kitchenware.steaming.ElectricSteamerBlockEntity;
import com.y271727uy.moderndelight.block.power.TeslaCoilBlock;
import com.y271727uy.moderndelight.block.power.TeslaCoilBlockEntity;
import com.y271727uy.moderndelight.block.power.alternator.ACDCConverterBlock;
import com.y271727uy.moderndelight.block.power.alternator.ACDCConverterBlockEntity;
import com.y271727uy.moderndelight.block.power.alternator.PhotovoltaicGeneratorBlock;
import com.y271727uy.moderndelight.block.power.alternator.PhotovoltaicGeneratorBlockEntity;
import com.y271727uy.moderndelight.block.power.alternator.thermal_power.FaradayGeneratorBlock;
import com.y271727uy.moderndelight.block.power.alternator.thermal_power.FaradayGeneratorBlockEntity;
import com.y271727uy.moderndelight.block.power.alternator.thermal_power.SterlingEngineBlock;
import com.y271727uy.moderndelight.block.power.alternator.thermal_power.SterlingEngineBlockEntity;
import com.y271727uy.moderndelight.block.power.alternator.wind_power.WindTurbineControllerBlock;
import com.y271727uy.moderndelight.block.power.alternator.wind_power.WindTurbineControllerBlockEntity;
import com.y271727uy.moderndelight.block.trawler.TrawlerBlock;
import com.y271727uy.moderndelight.block.trawler.TrawlerBlockEntity;
import com.y271727uy.moderndelight.compat.jade.provider.MachineDetailsComponentProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

import java.util.List;

/** Jade integration; discovered by Jade through {@link WailaPlugin}, so it never loads without Jade. */
@WailaPlugin
public class JadePlugin implements IWailaPlugin {
    public static final ResourceLocation MACHINE_DETAILS = ResourceLocation.fromNamespaceAndPath(ModernDelightMain.MOD_ID, "machine_details");

    private record Target(Class<? extends Block> block, Class<? extends BlockEntity> blockEntity) {}

    private static final List<Target> TARGETS = List.of(
            new Target(TrawlerBlock.class, TrawlerBlockEntity.class),
            new Target(SterlingEngineBlock.class, SterlingEngineBlockEntity.class),
            new Target(FaradayGeneratorBlock.class, FaradayGeneratorBlockEntity.class),
            new Target(WindTurbineControllerBlock.class, WindTurbineControllerBlockEntity.class),
            new Target(JuiceExtractorBlock.class, JuiceExtractorBlockEntity.class),
            new Target(IndustrialFermenterBlock.class, IndustrialFermenterBlockEntity.class),
            new Target(ElectricSteamerBlock.class, ElectricSteamerBlockEntity.class),
            new Target(IceCreamMakerBlock.class, IceCreamMakerBlockEntity.class),
            new Target(FreezerBlock.class, FreezerBlockEntity.class),
            new Target(OvenBlock.class, OvenBlockEntity.class),
            new Target(AdvanceFurnaceBlock.class, AdvanceFurnaceBlockEntity.class),
            new Target(DeepFryerBlock.class, DeepFryerBlockEntity.class),
            new Target(BakingTrayBlock.class, BakingTrayBlockEntity.class),
            new Target(BambooGrateBlock.class, BambooGrateBlockEntity.class),
            new Target(GasCanisterBlock.class, GasCanisterBlockEntity.class),
            new Target(BiogasDigesterControllerBlock.class, BiogasDigesterControllerBlockEntity.class),
            new Target(BiogasDigesterIOBlock.class, BiogasDigesterIOBlockEntity.class),
            new Target(PhotovoltaicGeneratorBlock.class, PhotovoltaicGeneratorBlockEntity.class),
            new Target(ACDCConverterBlock.class, ACDCConverterBlockEntity.class),
            new Target(TeslaCoilBlock.class, TeslaCoilBlockEntity.class)
    );

    @Override
    public void register(IWailaCommonRegistration registration) {
        for (Target target : TARGETS) {
            registration.registerBlockDataProvider(MachineDetailsComponentProvider.INSTANCE, target.blockEntity());
        }
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        for (Target target : TARGETS) {
            registration.registerBlockComponent(MachineDetailsComponentProvider.INSTANCE, target.block());
        }
    }
}
