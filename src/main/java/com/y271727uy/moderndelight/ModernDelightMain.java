package com.y271727uy.moderndelight;
import java.util.Optional;

import com.y271727uy.moderndelight.advancement.ModCriteria;
import com.y271727uy.moderndelight.block.ModBlockEntities;
import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.block.biogas.GasCanisterBlock;
import com.y271727uy.moderndelight.block.biogas.GasCanisterBlockEntity;
import com.y271727uy.moderndelight.effects.ModEffectsAndPotions;
import com.y271727uy.moderndelight.enchantment.ModEnchantments;
import com.y271727uy.moderndelight.entity.ModEntities;
import com.y271727uy.moderndelight.entity.custom.ButterEntity;
import com.y271727uy.moderndelight.entity.custom.CherryBombEntity;
import com.y271727uy.moderndelight.fluid.ModFluid;
import com.y271727uy.moderndelight.fluid.ModFluidTypes;
import com.y271727uy.moderndelight.item.ModItemGroups;
import com.y271727uy.moderndelight.item.ModItems;
import com.y271727uy.moderndelight.networking.NetworkHandler;
import com.y271727uy.moderndelight.recipe.ModRecipes;
import com.y271727uy.moderndelight.screen.ModScreenHandlers;
import com.y271727uy.moderndelight.sound.ModSounds;
import com.y271727uy.moderndelight.util.ModConfig;
import com.y271727uy.moderndelight.util.registry_util.ModBrewingRecipe;
import com.y271727uy.moderndelight.util.registry_util.ModCompostingChances;
import com.y271727uy.moderndelight.util.registry_util.ModFuels;
import com.y271727uy.moderndelight.util.registry_util.ModLootTableModifies;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(ModernDelightMain.MOD_ID)
public class ModernDelightMain {

	public static final String MOD_ID = "moderndelight";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static IEventBus EVENT_BUS;

	public ModernDelightMain(IEventBus modEventBus, ModContainer container) {
		EVENT_BUS = modEventBus;

		// Register all mod components
		ModFluidTypes.FLUID_TYPES.register(EVENT_BUS);
		ModFluid.registerModFluid(EVENT_BUS);
		// Block items first: ModItems uses them (e.g. wooden plate / clay pot) as crafting remainders.
		ModBlocks.register(EVENT_BUS);
		ModItems.registerModItems();
		ModCriteria.register(EVENT_BUS);
		ModItemGroups.registerCreativeModeTabs();
		ModBlockEntities.register(EVENT_BUS);
		ModEntities.registerModEntities(EVENT_BUS);
		ModSounds.registerModSounds();
		ModScreenHandlers.registerScreenHandlers();
		ModRecipes.register(EVENT_BUS);
		ModEnchantments.registerModEnchantments();
		ModEffectsAndPotions.register(EVENT_BUS);
		NetworkHandler.registerC2SPacket();
		
		// Register config
		ModConfig.register(container);
		
		// Register common events
		NeoForge.EVENT_BUS.register(this);
		
		// Register dispenser behaviors in FMLCommonSetupEvent (after all registrations are complete)
		EVENT_BUS.addListener(this::commonSetup);
	}
	
	@SubscribeEvent
	public void onServerAboutToStart(ServerAboutToStartEvent event) {
		// Try to register dispenser behaviors when server is about to start
		registerDispenserBehaviors();
	}
	
	private void commonSetup(final FMLCommonSetupEvent event) {
		event.enqueueWork(this::registerDispenserBehaviors);
	}
	
	private void registerDispenserBehaviors() {
		// Check if registry objects are present before registering
		if (!ModItems.BUTTER.isBound() || !ModItems.CHERRY_BOMB.isBound() || !ModBlocks.GAS_CANISTER_ITEM.isBound()) {
			LOGGER.warn("Registry objects not present, skipping dispenser behavior registration");
			return;
		}
		
		try {
			DispenserBlock.registerBehavior(ModItems.BUTTER.get(), new net.minecraft.core.dispenser.DefaultDispenseItemBehavior() {
				protected ItemStack execute(net.minecraft.core.dispenser.BlockSource source, ItemStack stack) {
					Level level = source.level();
					Position position = source.center();
					Projectile projectile = new ButterEntity(level, position.x(), position.y(), position.z());
					Direction direction = source.state().getValue(DispenserBlock.FACING);
					projectile.shoot(direction.getStepX(), direction.getStepY() + 0.1F, direction.getStepZ(), 1.1F, 6.0F);
					level.addFreshEntity(projectile);
					stack.shrink(1);
					return stack;
				}
			});
			
			DispenserBlock.registerBehavior(ModItems.CHERRY_BOMB.get(), new net.minecraft.core.dispenser.DefaultDispenseItemBehavior() {
				protected ItemStack execute(net.minecraft.core.dispenser.BlockSource source, ItemStack stack) {
					Level level = source.level();
					Position position = source.center();
					Projectile projectile = new CherryBombEntity(level, position.x(), position.y(), position.z());
					Direction direction = source.state().getValue(DispenserBlock.FACING);
					projectile.shoot(direction.getStepX(), direction.getStepY() + 0.1F, direction.getStepZ(), 1.1F, 6.0F);
					level.addFreshEntity(projectile);
					stack.shrink(1);
					return stack;
				}
			});
			
			DispenserBlock.registerBehavior(ModBlocks.GAS_CANISTER_ITEM.get(), new net.minecraft.core.dispenser.DefaultDispenseItemBehavior() {
				protected ItemStack execute(net.minecraft.core.dispenser.BlockSource source, ItemStack stack) {
					Level world = source.level();
					Direction dispenserFacing = source.state().getValue(DispenserBlock.FACING);
					BlockPos pos = source.pos().relative(dispenserFacing);
					
					if (world.isEmptyBlock(pos)) {
						if (dispenserFacing == Direction.UP || dispenserFacing == Direction.DOWN) {
							world.setBlock(pos, ModBlocks.GAS_CANISTER.get().defaultBlockState(), 3);
						} else {
							world.setBlock(pos, ModBlocks.GAS_CANISTER.get().defaultBlockState().setValue(GasCanisterBlock.FACING, dispenserFacing), 3);
						}
						
						if (world.getBlockEntity(pos) instanceof GasCanisterBlockEntity blockEntity) {
							CompoundTag nbtCompound = Optional.ofNullable(stack.get(net.minecraft.core.component.DataComponents.BLOCK_ENTITY_DATA)).map(d -> d.copyTagWithoutId()).orElse(null);
							if (nbtCompound != null) {
								com.y271727uy.moderndelight.util.ItemNbt.loadBlockEntity(blockEntity, nbtCompound, world.registryAccess());
							}
						}
						stack.shrink(1);
					}
					return stack;
				}
			});
		} catch (Exception e) {
			LOGGER.error("Failed to register dispenser behaviors", e);
		}
	}
}
