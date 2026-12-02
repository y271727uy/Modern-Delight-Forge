package com.y271727uy.moderndelight.compat.jade.provider;

import com.y271727uy.moderndelight.block.biogas.BiogasDigesterControllerBlockEntity;
import com.y271727uy.moderndelight.block.biogas.BiogasDigesterIOBlockEntity;
import com.y271727uy.moderndelight.block.biogas.GasCanisterBlockEntity;
import com.y271727uy.moderndelight.block.fermenter.IndustrialFermenterBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.AdvanceFurnaceBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.FreezerBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.OvenBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.gas_cooking.BakingTrayBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.gas_cooking.deep_frying.DeepFryerBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.ice_cream_maker.IceCreamMakerBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.juice_extractor.JuiceExtractorBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.steaming.BambooGrateBlockEntity;
import com.y271727uy.moderndelight.block.kitchenware.steaming.ElectricSteamerBlockEntity;
import com.y271727uy.moderndelight.block.power.TeslaCoilBlockEntity;
import com.y271727uy.moderndelight.block.power.alternator.ACDCConverterBlockEntity;
import com.y271727uy.moderndelight.block.power.alternator.PhotovoltaicGeneratorBlockEntity;
import com.y271727uy.moderndelight.block.power.alternator.thermal_power.SterlingEngineBlock;
import com.y271727uy.moderndelight.block.power.alternator.thermal_power.SterlingEngineBlockEntity;
import com.y271727uy.moderndelight.block.trawler.TrawlerBlockEntity;
import com.y271727uy.moderndelight.compat.jade.JadePlugin;
import com.y271727uy.moderndelight.util.block_util.power_util.ACGenerateAble;
import com.y271727uy.moderndelight.util.enums.BacteriaType;
import com.y271727uy.moderndelight.util.enums.CreamFlavor;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * Server side collects a list of tooltip lines (translation key + arguments) for the machine,
 * the client side turns them into components.
 */
public enum MachineDetailsComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    private static final String DATA_KEY = "MachineDetails";
    private static final String PREFIX = "moderndelight.jade.tooltip.";

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        ListTag details = accessor.getServerData().getListOrEmpty(DATA_KEY);
        for (int i = 0; i < details.size(); i++) {
            CompoundTag detail = details.getCompoundOrEmpty(i);
            String key = detail.getStringOr("Key", "");
            Component line;
            if (detail.getBooleanOr("Direct", false)) {
                line = Component.translatable(key).withStyle(detail.getBooleanOr("Positive", false)
                        ? ChatFormatting.GREEN : ChatFormatting.RED);
            } else if (detail.getString("Text").isPresent()) {
                line = Component.translatable(key, Component.translatable(detail.getStringOr("Text", "")));
            } else if (detail.getString("Argument").isPresent()) {
                line = Component.translatable(key, Component.translatable(detail.getStringOr("Argument", "")), detail.getLongOr("Value", 0L));
            } else if (detail.contains("Max")) {
                line = Component.translatable(key, detail.getLongOr("Value", 0L), detail.getLongOr("Max", 0L));
            } else {
                line = Component.translatable(key, detail.getLongOr("Value", 0L));
            }
            tooltip.add(line);
        }
    }

    @Override
    public Identifier getUid() {
        return JadePlugin.MACHINE_DETAILS;
    }

    /** Server half: since Jade for 1.21.6 data and component providers must be separate objects. */
    public enum Server implements IServerDataProvider<BlockAccessor> {
        INSTANCE;

        @Override
        public Identifier getUid() {
            return JadePlugin.MACHINE_DETAILS;
        }

        @Override
        public void appendServerData(CompoundTag data, BlockAccessor accessor) {
            BlockEntity entity = accessor.getBlockEntity();
            ListTag details = new ListTag();

            if (entity instanceof TrawlerBlockEntity trawler) {
                add(details, "trawler.trawler_interval", (trawler.getIntervalTick() - trawler.getFishingTicker()) / 20);
            } else if (entity instanceof SterlingEngineBlockEntity engine) {
                BlockState state = engine.getBlockState();
                boolean quiet = state.getValue(SterlingEngineBlock.SMALL_SOUND);
                boolean working = state.getValue(SterlingEngineBlock.IS_WORKING);
                addStatus(details, quiet ? "sterling_engine.has_sponge" : "sterling_engine.no_sponge", quiet);
                addStatus(details, working ? "sterling_engine.working" : "sterling_engine.not_working", working);
            } else if (entity instanceof JuiceExtractorBlockEntity juicer) {
                addPowered(details, juicer.getCachedPower() > 0);
                if (juicer.getProgress() > 0) {
                    add(details, "juice_extractor.time", juicer.getProgress() / 20);
                }
            } else if (entity instanceof IndustrialFermenterBlockEntity fermenter) {
                BacteriaType dominate = fermenter.getDominantBacteria();
                addPowered(details, fermenter.isPowered());
                if (dominate != null) {
                    add(details, "industrial_fermenter.dominate", dominate.getTranslationKey());
                }
                add(details, "industrial_fermenter.temperature", fermenter.getRealTemperature());
                if (fermenter.getMaxProgress() > 0) {
                    add(details, "industrial_fermenter.progress", fermenter.getMaxProgress() - fermenter.getProgress());
                }
            } else if (entity instanceof ElectricSteamerBlockEntity steamer) {
                add(details, "electric_steamer.steam", steamer.getSteam(), 1000);
                add(details, "electric_steamer.active_slots", steamer.getActiveCookingSlots());
            } else if (entity instanceof IceCreamMakerBlockEntity iceCreamMaker) {
                addPowered(details, iceCreamMaker.isPowered());
                if (iceCreamMaker.getProgress() > 0) {
                    add(details, "ice_cream_maker.progress", iceCreamMaker.getProgress());
                }
                for (int i = 0; i < 3; i++) {
                    CreamFlavor flavor = iceCreamMaker.getSelectedFlavor(i);
                    if (flavor != CreamFlavor.NULL) {
                        add(details, "ice_cream_maker.flavor", iceCreamMaker.getSelectedFlavorAmount(i), flavor.getTranslationKey());
                    }
                }
            } else if (entity instanceof FreezerBlockEntity freezer) {
                addPowered(details, freezer.isPowered());
                add(details, "freezer.cooling_time", freezer.getCoolTime() / 20);
                if (freezer.getProgress() > 0) {
                    add(details, "freezer.progress", freezer.getMaxProgress() - (freezer.getProgress() / 20));
                }
            } else if (entity instanceof OvenBlockEntity oven) {
                if (oven.getBurnTime() > 0) {
                    add(details, "oven.fuel_time", oven.getBurnTime() / 20);
                }
                if (oven.getProgress() > 0) {
                    add(details, "oven.progress", (oven.getMaxProgress() / 20) - (oven.getProgress() / 20));
                }
            } else if (entity instanceof AdvanceFurnaceBlockEntity furnace) {
                add(details, "advance_furnace.active_slots", furnace.getActiveCookingSlots());
                if (furnace.getBurnTime() > 0) {
                    add(details, "advance_furnace.fuel_time", furnace.getBurnTime() / 20);
                }
            } else if (entity instanceof DeepFryerBlockEntity fryer) {
                add(details, "deep_fryer.heated", PREFIX + (fryer.isHeated() ? "deep_fryer.running" : "deep_fryer.stopped"));
                add(details, "deep_fryer.active_slots", fryer.getActiveCookingSlots());
            } else if (entity instanceof BakingTrayBlockEntity tray) {
                add(details, "baking_tray.stir_fry", tray.getStirFryTimes(), 5);
                add(details, "baking_tray.heat_source", PREFIX + (tray.isHeated() ? "baking_tray.heated" : "baking_tray.cold"));
            } else if (entity instanceof BambooGrateBlockEntity grate) {
                add(details, "bamboo_grate.heat", PREFIX + (grate.isHeated() ? "bamboo_grate.heated" : "bamboo_grate.cold"));
                add(details, "bamboo_grate.cover", PREFIX + (grate.isCovered() ? "bamboo_grate.covered" : "bamboo_grate.uncovered"));
                add(details, "bamboo_grate.layer", grate.getCurrentLayer(), 3);
                add(details, "bamboo_grate.active_slots", grate.getActiveCookingSlots());
            } else if (entity instanceof GasCanisterBlockEntity canister) {
                addStatus(details, canister.fluidIsGas() ? "gas_canister.gas" : "gas_canister.not_gas", !canister.fluidIsGas());
            } else if (entity instanceof BiogasDigesterControllerBlockEntity digester) {
                if (digester.isChecked()) {
                    add(details, "biogas_digester_controller.gas", digester.getGasValue(), digester.getMaxGasValue());
                    add(details, "biogas_digester_controller.volume", digester.getCurrentSize());
                }
                addStructure(details, digester.isChecked());
            } else if (entity instanceof BiogasDigesterIOBlockEntity io) {
                addStructure(details, io.isChecked());
                if (io.isChecked()) {
                    add(details, "biogas_digester_io.gas", io.getGasValue());
                    if (io.isCrafting()) {
                        add(details, "biogas_digester_io.progress", (io.getMaxProgress() / 20) - (io.getProgress() / 20));
                    }
                }
            } else if (entity instanceof PhotovoltaicGeneratorBlockEntity generator) {
                add(details, "dc_generator.power", generator.getEfficiency());
            } else if (entity instanceof ACDCConverterBlockEntity converter) {
                add(details, "ac_dc_converter.mode", PREFIX + (converter.getIsACMode() ? "ac_dc_converter.mode_ac" : "ac_dc_converter.mode_dc"));
                add(details, "ac_dc_converter.speed", converter.getWorkSpeed(), converter.getMaxWorkSpeed());
            } else if (entity instanceof TeslaCoilBlockEntity coil) {
                add(details, "tesla_coil.efficiency", coil.getEfficiency());
                add(details, "tesla_coil.devices", coil.getAvailableDevices());
            }

            if (entity instanceof ACGenerateAble generator) {
                add(details, "ac_generator.power", generator.getEfficiency());
            }

            if (!details.isEmpty()) {
                data.put(DATA_KEY, details);
            }
        }

        private static CompoundTag detail(String key) {
            CompoundTag detail = new CompoundTag();
            detail.putString("Key", PREFIX + key);
            return detail;
        }

        private static void add(ListTag details, String key, long value) {
            CompoundTag detail = detail(key);
            detail.putLong("Value", value);
            details.add(detail);
        }

        private static void add(ListTag details, String key, long value, long max) {
            CompoundTag detail = detail(key);
            detail.putLong("Value", value);
            detail.putLong("Max", max);
            details.add(detail);
        }

        private static void add(ListTag details, String key, long value, String argument) {
            CompoundTag detail = detail(key);
            detail.putLong("Value", value);
            detail.putString("Argument", argument);
            details.add(detail);
        }

        /** {@code text} is a translation key used as the single argument. */
        private static void add(ListTag details, String key, String text) {
            CompoundTag detail = detail(key);
            detail.putString("Text", text);
            details.add(detail);
        }

        private static void addStatus(ListTag details, String key, boolean positive) {
            CompoundTag detail = detail(key);
            detail.putBoolean("Direct", true);
            detail.putBoolean("Positive", positive);
            details.add(detail);
        }

        private static void addPowered(ListTag details, boolean powered) {
            addStatus(details, powered ? "ac_device.powered" : "ac_device.not_powered", powered);
        }

        private static void addStructure(ListTag details, boolean valid) {
            add(details, "biogas_digester_controller.structure",
                    PREFIX + (valid ? "biogas_digester_controller.valid" : "biogas_digester_controller.invalid"));
        }
    }
}
