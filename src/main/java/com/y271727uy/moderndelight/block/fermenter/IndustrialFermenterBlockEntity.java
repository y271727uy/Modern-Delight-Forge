package com.y271727uy.moderndelight.block.fermenter;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.capability.IFluidHandler;
import com.y271727uy.moderndelight.advancement.ModCriteria;
import com.y271727uy.moderndelight.block.ModBlockEntities;
import com.y271727uy.moderndelight.block.ModBlocks;
import com.y271727uy.moderndelight.fluid.ModFluid;
import com.y271727uy.moderndelight.fluid.custom.AlcoholFluid;
import com.y271727uy.moderndelight.fluid.custom.VinegarFluid;
import com.y271727uy.moderndelight.item.ModItems;
import com.y271727uy.moderndelight.item.tools.FermentationTankItem;
import com.y271727uy.moderndelight.networking.packet.ItemStackSyncS2CPacket;
import com.y271727uy.moderndelight.recipe.custom.FermentingRecipe;
import com.y271727uy.moderndelight.screen.custom.IndustrialFermenterScreenHandler;
import com.y271727uy.moderndelight.util.FluidStack;
import com.y271727uy.moderndelight.util.TemperatureUtil;
import com.y271727uy.moderndelight.util.block_util.FluidStorageAble;
import com.y271727uy.moderndelight.util.block_util.ImplementedInventory;
import com.y271727uy.moderndelight.util.block_util.power_util.ACConsumer;
import com.y271727uy.moderndelight.util.enums.BacteriaType;
import com.y271727uy.moderndelight.util.fluid.FluidConstants;
import com.y271727uy.moderndelight.util.fluid.FluidVariant;
import com.y271727uy.moderndelight.util.fluid.SingleVariantStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import javax.annotation.Nullable;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.List;
import java.util.Map;
import net.minecraft.world.Container;

public class IndustrialFermenterBlockEntity extends BlockEntity implements GeoBlockEntity, MenuProvider,
        ImplementedInventory, WorldlyContainer, ACConsumer, FluidStorageAble {

    public static final int MAX_CFU = Short.MAX_VALUE * 5;
    public static final int CFU_SATURATION_THRESHOLD = 50000;
    public static final int MIN_DOMINANT_CFU = 1000;
    public static final int MIN_AUXILIARY_CFU = 100;
    public static final long MAX_FLUID_LEVEL = 5 * FluidConstants.BUCKET;

    public static final int INPUT_SLOT_1 = 0;
    public static final int INPUT_SLOT_2 = 1;
    public static final int INPUT_SLOT_3 = 2;
    public static final int INPUT_SLOT_4 = 3;
    public static final int OUTPUT_SLOT = 4;
    public static final int BUCKET_INPUT_SLOT = 5;
    public static final int BUCKET_OUTPUT_SLOT = 6;

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
    private static final RawAnimation RUNNING = RawAnimation.begin().thenLoop("running");
    private static final RawAnimation OPEN = RawAnimation.begin().thenPlayAndHold("open");
    private static final RawAnimation CLOSE = RawAnimation.begin().thenPlayAndHold("close");

    private final AnimatableInstanceCache cache = new SingletonAnimatableInstanceCache(this);
    protected final ContainerData propertyDelegate;

    private int cachedPower = 0;
    private int closingAnimationTick = 0;
    private int temperature = 25;
    private double efficiency = 1;
    private double spawnMiscBacteriaRate = 0.01;
    private int progress = 0;
    private int maxProgress = 0;
    private int temperatureFix = 0;
    private int[] bacteriaCFUs = new int[BacteriaType.values().length];
    private int cachedQuality = 0;
    private int ticker = 100;
    private int noPowerTicker = 10;

    public final SingleVariantStorage<FluidVariant> fluidStorage = new SingleVariantStorage<>() {
        @Override
        protected FluidVariant getBlankVariant() {
            return FluidVariant.blank();
        }

        @Override
        protected long getCapacity(FluidVariant variant) {
            return MAX_FLUID_LEVEL;
        }

        @Override
        protected void onFinalCommit() {
            setChanged();
        }
    };
    private final NonNullList<ItemStack> itemStorage = NonNullList.withSize(7, ItemStack.EMPTY);

    /** Recipe view of the four input slots; empty slots read as barriers so "empty" ingredients can match them. */
    private final SimpleContainer recipeInput = new SimpleContainer(4) {
        private static final ItemStack BARRIER = Items.BARRIER.getDefaultInstance();

        @Override
        public ItemStack getItem(int slot) {
            return itemStorage.get(slot).isEmpty() ? BARRIER : itemStorage.get(slot);
        }
    };

    public IndustrialFermenterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.INDUSTRIAL_FERMENTER_BLOCK_ENTITY.get(), pos, state);
        this.propertyDelegate = new ContainerData() {
            @Override
            public int get(int index) {
                IndustrialFermenterBlockEntity be = IndustrialFermenterBlockEntity.this;
                return switch (index) {
                    case 0 -> be.progress;
                    case 1 -> be.maxProgress;
                    case 2 -> be.temperature;
                    case 3 -> be.temperatureFix;
                    case 4 -> be.noPowerTicker == 0 ? 0 : 1;
                    case 5 -> (int) (be.efficiency * 100.0);
                    case 6 -> be.level != null ? be.getLightLevel(be.level) : 15;
                    case 7, 8, 9, 10, 11 -> be.bacteriaCFUs[index - 7] / 10;
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
            }

            @Override
            public int getCount() {
                return 12;
            }
        };
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, state -> {
            Level level = state.getAnimatable().getLevel();
            BlockState cached = state.getAnimatable().getBlockState();
            if (level != null && cached.getBlock() instanceof IndustrialFermenterBlock) {
                if (cached.getValue(IndustrialFermenterBlock.IS_OPENING)) {
                    return state.setAndContinue(OPEN);
                }
                if (cached.getValue(IndustrialFermenterBlock.IS_CLOSING)) {
                    return state.setAndContinue(CLOSE);
                }
                if (cached.getValue(IndustrialFermenterBlock.IS_RUNNING)) {
                    return state.setAndContinue(RUNNING);
                }
            }
            return state.setAndContinue(IDLE);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, IndustrialFermenterBlockEntity be) {
        if (level.isClientSide) return;
        tickAnimation(level, pos, state, be);
        tickPower(be);
        tickTemperature(level, pos, be);
        tickFluidIO(level, pos, be);
        if (be.ticker % 20 == 0) {
            tickFermentation(level, pos, be);
        }
    }

    private static void tickFermentation(Level level, BlockPos pos, IndustrialFermenterBlockEntity be) {
        be.updateBacteriaGrowth(level);
        List<FermentingRecipe> matches = level.getRecipeManager().getRecipesFor(FermentingRecipe.Type.INSTANCE, be.recipeInput, level);
        if (matches.isEmpty()) {
            be.reset(level);
            return;
        }
        FermentingRecipe bestRecipe = null;
        double bestScore = -1;
        BacteriaType currentDominant = be.getDominantBacteria();
        for (FermentingRecipe recipe : matches) {
            if (recipe.getMinFluidAmount() > be.fluidStorage.amount) continue;
            if (recipe.getInputFluid() != Fluids.EMPTY && !recipe.getInputFluid().equals(be.fluidStorage.variant.getFluid())) continue;
            BacteriaType required = recipe.getBacteria_input();
            BacteriaType outputBacteria = recipe.getBacteria_output();
            if ((required != null && currentDominant != required) || currentDominant == outputBacteria) continue;
            double score = 0.0;
            double tempDiff = Math.abs(be.getRealTemperature() - recipe.getTemperature());
            double lightDiff = Math.abs(be.getLightLevel(level) - recipe.getLuminosity());
            score -= tempDiff * 0.1 + lightDiff * 0.5;
            // Prefer shorter recipes
            score += 50.0 / (recipe.getTime() + 1);
            if (score > bestScore) {
                bestScore = score;
                bestRecipe = recipe;
            }
        }
        if (bestRecipe == null) {
            be.reset(level);
            return;
        }
        double efficiency = be.calculateEfficiency(level, bestRecipe, currentDominant);
        be.setRunning(level, be.noPowerTicker > 0);
        if (be.noPowerTicker > 0) {
            efficiency *= 3.0;
        }
        be.efficiency = efficiency;
        be.maxProgress = (int) (bestRecipe.getTime() / efficiency);
        be.progress += 1;
        int quality = be.determineQuality(level, currentDominant);
        if (be.progress >= be.maxProgress) {
            be.completeFermentation(level, pos, bestRecipe, quality, currentDominant);
            be.reset(level);
        }
    }

    private void setRunning(Level level, boolean running) {
        BlockState state = level.getBlockState(worldPosition);
        if (state.getBlock() instanceof IndustrialFermenterBlock && state.getValue(IndustrialFermenterBlock.IS_RUNNING) != running) {
            level.setBlock(worldPosition, state.setValue(IndustrialFermenterBlock.IS_RUNNING, running), 3);
        }
    }

    private static void tickFluidIO(Level level, BlockPos pos, IndustrialFermenterBlockEntity be) {
        Fluid fluid = null;
        Item bucketInput = be.getItem(BUCKET_INPUT_SLOT).getItem();
        if (bucketInput == Items.BUCKET
                && be.fluidStorage.amount >= FluidConstants.BUCKET
                && be.getItem(BUCKET_OUTPUT_SLOT).isEmpty()) {
            ItemStack bucket = be.fluidStorage.variant.getFluid().getBucket().getDefaultInstance();
            if (bucket.isEmpty()) {
                return;
            }
            be.getItem(BUCKET_INPUT_SLOT).shrink(1);
            bucket.getOrCreateTag().putInt("ferment_quality", be.cachedQuality);
            be.setItem(BUCKET_OUTPUT_SLOT, bucket);
            be.fluidStorage.amount -= FluidConstants.BUCKET;
            if (be.fluidStorage.amount == 0) {
                be.fluidStorage.variant = FluidVariant.blank();
            }
            be.setChanged();
        } else if (bucketInput == ModItems.FERMENTATION_TANK.get()) {
            ItemStack tank = be.getItem(BUCKET_INPUT_SLOT).copy();
            FluidStack tankFluid = FermentationTankItem.getFluidStack(tank);
            Map<BacteriaType, Integer> bacteriaMap = FermentationTankItem.getBacteriaMap(tank);
            if (!tankFluid.getFluidVariant().isBlank() && be.fluidStorage.variant.isBlank()) {
                be.getItem(BUCKET_INPUT_SLOT).shrink(1);
                be.fluidStorage.variant = tankFluid.getFluidVariant();
                be.fluidStorage.amount = tankFluid.getAmount();
                if (bacteriaMap != null) {
                    for (Map.Entry<BacteriaType, Integer> entry : bacteriaMap.entrySet()) {
                        be.setCFU(entry.getKey(), be.getCFU(entry.getKey()) + entry.getValue());
                    }
                }
                FermentationTankItem.resetBacteria(tank);
                FermentationTankItem.setFluidStack(tank, new FluidStack(FluidVariant.blank(), 0));
                be.spawnTankItem(level, tank);
                be.setChanged();
            } else if (tankFluid.getFluidVariant().isBlank() && !be.fluidStorage.variant.isBlank()) {
                be.getItem(BUCKET_INPUT_SLOT).shrink(1);
                FermentationTankItem.setFluidStack(tank, new FluidStack(be.fluidStorage.variant, be.fluidStorage.amount));
                FermentationTankItem.setBacteria(tank, be.bacteriaCFUs.clone());
                be.fluidStorage.variant = FluidVariant.blank();
                be.fluidStorage.amount = 0;
                be.bacteriaCFUs = new int[be.bacteriaCFUs.length];
                be.reset(level);
                be.spawnTankItem(level, tank);
                be.setChanged();
            }
        } else if (bucketInput == Items.MILK_BUCKET) {
            fluid = ModFluid.STILL_MILK.get();
        } else if (bucketInput instanceof BucketItem bucketItem) {
            fluid = bucketItem.getFluid();
        }
        if (fluid != null && fluid != Fluids.EMPTY) {
            boolean sameFluid = fluid == be.fluidStorage.variant.getFluid()
                    && be.fluidStorage.amount <= MAX_FLUID_LEVEL - FluidConstants.BUCKET;
            if (sameFluid || be.fluidStorage.variant.isBlank()) {
                CompoundTag nbt = be.getItem(BUCKET_INPUT_SLOT).getTag();
                int quality = nbt != null && nbt.contains("ferment_quality") ? nbt.getInt("ferment_quality") : 0;
                be.cachedQuality = (quality + be.cachedQuality) / 2;
                be.fluidStorage.variant = FluidVariant.of(fluid);
                be.fluidStorage.amount += FluidConstants.BUCKET;
                be.getItem(BUCKET_INPUT_SLOT).shrink(1);
                ItemStack output = be.getItem(BUCKET_OUTPUT_SLOT);
                if (output.isEmpty()) {
                    be.setItem(BUCKET_OUTPUT_SLOT, Items.BUCKET.getDefaultInstance());
                } else if (output.is(Items.BUCKET) && output.getCount() < output.getMaxStackSize()) {
                    output.grow(1);
                } else {
                    Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), Items.BUCKET.getDefaultInstance());
                }
                be.setChanged();
            }
        }
    }

    private static void tickTemperature(Level level, BlockPos pos, IndustrialFermenterBlockEntity be) {
        if (be.ticker > 0) {
            be.ticker--;
        } else {
            be.temperature = TemperatureUtil.getTemperature(pos, level);
            be.ticker = 100;
        }
    }

    private static void tickPower(IndustrialFermenterBlockEntity be) {
        if (be.isPowered()) {
            be.cachedPower--;
            be.noPowerTicker = 10;
        } else if (be.noPowerTicker > 0) {
            be.noPowerTicker--;
        } else if (be.temperatureFix != 0 && be.ticker % 20 == 0) {
            be.temperatureFix += (be.temperatureFix > 0) ? -1 : 1;
        }
    }

    public boolean isPowered() {
        return cachedPower > 0;
    }

    private static void tickAnimation(Level level, BlockPos pos, BlockState state, IndustrialFermenterBlockEntity be) {
        if (be.closingAnimationTick > 0) {
            be.closingAnimationTick--;
            if (be.closingAnimationTick == 0) {
                level.setBlock(pos, state.setValue(IndustrialFermenterBlock.IS_CLOSING, false), 3);
            }
        }
    }

    private void spawnTankItem(Level level, ItemStack tank) {
        if (getItem(BUCKET_OUTPUT_SLOT).isEmpty()) {
            setItem(BUCKET_OUTPUT_SLOT, tank);
        } else {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), tank);
        }
    }

    private void reset(Level level) {
        maxProgress = 0;
        progress = 0;
        spawnMiscBacteriaRate = 0.01;
        setRunning(level, false);
        setChanged();
    }

    private void completeFermentation(Level level, BlockPos pos, FermentingRecipe recipe, int quality, BacteriaType dominant) {
        Fluid result = recipe.getOutputFluid();
        if (result == Fluids.EMPTY) {
            if (recipe.getInputFluid() != Fluids.EMPTY) {
                if (recipe.getMinFluidAmount() != 0) {
                    fluidStorage.amount -= recipe.getMinFluidAmount();
                    if (fluidStorage.amount <= 0) {
                        fluidStorage.amount = 0;
                        fluidStorage.variant = FluidVariant.blank();
                    }
                } else {
                    fluidStorage.variant = FluidVariant.blank();
                    fluidStorage.amount = 0;
                }
            }
        } else {
            fluidStorage.variant = FluidVariant.of(result);
        }
        setRunning(level, false);
        // Consume inputs
        for (int i = 0; i < 4; i++) {
            ItemStack input = getItem(i);
            if (input.isEmpty() || input.is(Items.BARRIER)) continue;
            ItemStack remainder = input.getCraftingRemainingItem().copy();
            input.shrink(1);
            if (!remainder.isEmpty()) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), remainder);
            }
        }
        // Produce output
        ItemStack resultItem = recipe.getResultItem(level.registryAccess()).copy();
        if (!resultItem.is(Items.BARRIER)) {
            resultItem.getOrCreateTag().putInt("ferment_quality", quality);
            ItemStack output = getItem(OUTPUT_SLOT);
            if (output.isEmpty()) {
                setItem(OUTPUT_SLOT, resultItem);
            } else if (ItemStack.isSameItemSameTags(output, resultItem)
                    && output.getCount() + resultItem.getCount() <= resultItem.getMaxStackSize()) {
                output.grow(resultItem.getCount());
            } else {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), resultItem);
            }
        }
        BacteriaType bacteriaOut = recipe.getBacteria_output();
        if (bacteriaOut != null) {
            setCFU(bacteriaOut, getCFU(bacteriaOut) + recipe.getBacteria_output_amount());
        }
        // A finished batch consumes part of the dominant culture
        if (dominant != null) {
            setCFU(dominant, (int) (getCFU(dominant) * 0.8));
        }
        Player nearbyPlayer = level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 16.0, false);
        if (nearbyPlayer instanceof ServerPlayer serverPlayer) {
            ModCriteria.FERMENT.trigger(serverPlayer, recipe.getOutputFluid(), resultItem);
        }
        setChanged();
    }

    private int determineQuality(Level level, BacteriaType dominant) {
        int light = getLightLevel(level);
        int realTemp = getRealTemperature();
        int quality = 1;
        if (dominant != BacteriaType.ESCHERICHIA && getCFU(BacteriaType.ESCHERICHIA) >= 300) quality -= 2;
        if (dominant != BacteriaType.MUCOR && getCFU(BacteriaType.MUCOR) >= 500) quality -= 1;
        if (dominant != BacteriaType.ACETOBACTER && getCFU(BacteriaType.ACETOBACTER) >= MIN_DOMINANT_CFU) quality -= 1;
        if (dominant != null) {
            int cfu = getCFU(dominant);
            int acetobacterCFU = getCFU(BacteriaType.ACETOBACTER);
            int yeastCFU = getCFU(BacteriaType.YEAST);
            switch (dominant) {
                case YEAST -> {
                    if (acetobacterCFU >= MIN_AUXILIARY_CFU && acetobacterCFU < MIN_DOMINANT_CFU) quality += 1;
                    if (cfu > 30000) quality -= 1;
                    if (realTemp > 35 || light > 7) {
                        quality -= 1;
                        spawnMiscBacteriaRate = Math.min(1.0, spawnMiscBacteriaRate + 0.01);
                    }
                }
                case LACTOBACILLUS -> {
                    if (yeastCFU >= MIN_AUXILIARY_CFU) quality += 1;
                    if (cfu > 20000) quality -= 1;
                    if (realTemp >= 40 || light >= 7) {
                        quality -= 1;
                        spawnMiscBacteriaRate = Math.min(1.0, spawnMiscBacteriaRate + 0.01);
                    }
                }
                case ESCHERICHIA -> quality += dominant.isInBestCFU(cfu) ? 2 : -2;
                case MUCOR -> {
                    if (cfu > 10000) quality -= 1;
                }
                default -> {
                }
            }
            if (!dominant.isInBestCFU(cfu)) {
                quality -= 1;
            }
        }
        quality = quality < 0 ? -1 : Math.min(quality, 2);
        cachedQuality = quality;
        return quality;
    }

    private int getCFU(BacteriaType type) {
        return bacteriaCFUs[type.getRawID()];
    }

    private void setCFU(BacteriaType type, int value) {
        bacteriaCFUs[type.getRawID()] = value;
    }

    private BacteriaType getSecondaryBacteria() {
        int max = 0;
        BacteriaType maxResult = null;
        BacteriaType secondResult = null;
        for (int i = 0; i < bacteriaCFUs.length; i++) {
            int cfu = bacteriaCFUs[i];
            if (cfu > max && cfu >= MIN_DOMINANT_CFU) {
                max = cfu;
                secondResult = maxResult;
                maxResult = BacteriaType.getBacteriaFromRawID(i);
            }
        }
        return secondResult;
    }

    public BacteriaType getDominantBacteria() {
        int max = 0;
        BacteriaType maxResult = null;
        for (int i = 0; i < bacteriaCFUs.length; i++) {
            int cfu = bacteriaCFUs[i];
            if (cfu > max && cfu >= MIN_DOMINANT_CFU) {
                max = cfu;
                maxResult = BacteriaType.getBacteriaFromRawID(i);
            }
        }
        return maxResult;
    }

    private double calculateEfficiency(Level level, FermentingRecipe recipe, BacteriaType dominant) {
        double base = 1.0;
        Fluid outputFluid = recipe.getOutputFluid();
        int deltaTemp = Math.abs(getRealTemperature() - recipe.getTemperature());
        base *= (30.0 / (30.0 + deltaTemp));
        int deltaLight = Math.abs(getLightLevel(level) - recipe.getLuminosity());
        base *= (9.0 / (9.0 + deltaLight));
        if (dominant != null) {
            int cfu = getCFU(dominant);
            if (dominant.isInBestCFU(cfu)) {
                switch (dominant) {
                    case ACETOBACTER -> {
                        if (outputFluid instanceof VinegarFluid) base *= 2.0;
                    }
                    case YEAST -> {
                        if (outputFluid instanceof AlcoholFluid) base *= 1.5;
                    }
                    case MUCOR -> base *= 1.3;
                    case LACTOBACILLUS -> {
                        int yeastCFU = getCFU(BacteriaType.YEAST);
                        if (yeastCFU >= MIN_AUXILIARY_CFU && yeastCFU <= cfu / 2) {
                            base *= 1.3;
                        }
                    }
                    default -> {
                    }
                }
            }
            // Antagonism penalty
            BacteriaType secondaryBacteria = getSecondaryBacteria();
            if (secondaryBacteria != null && getCFU(secondaryBacteria) > cfu / 2) {
                base *= 0.5;
            }
        }
        // E. coli invasion penalty
        int ecoliCFU = getCFU(BacteriaType.ESCHERICHIA);
        if (dominant != null && dominant != BacteriaType.ESCHERICHIA && ecoliCFU >= 300 && ecoliCFU >= getCFU(dominant) * 0.3) {
            base *= 0.5;
        }
        return base;
    }

    private int getLightLevel(Level level) {
        return level.getMaxLocalRawBrightness(worldPosition);
    }

    private void updateBacteriaGrowth(Level level) {
        for (BacteriaType type : BacteriaType.values()) {
            int cfu = getCFU(type);
            if (cfu == 0) continue;
            int actualTemp = getRealTemperature();
            int deltaTemperature = Math.abs(actualTemp - type.getOptimalTemp());
            boolean suitableTemp = deltaTemperature <= type.getTolerance();
            boolean suitableLight = BacteriaType.checkLight(level, worldPosition, type);
            if (suitableTemp && suitableLight && !fluidStorage.variant.isBlank()) {
                double growthFactor = getGrowthFactor(type, actualTemp, deltaTemperature);
                if (cfu > CFU_SATURATION_THRESHOLD) {
                    // Logistic growth: slows down as the population approaches its cap
                    double carryingCapacityFactor = 1.0 - (double) cfu / MAX_CFU;
                    double delta = 0.02 * cfu * carryingCapacityFactor * growthFactor;
                    delta += delta * (level.random.nextDouble() - 0.5) * 0.1;
                    setCFU(type, Math.max(0, Math.min((int) (cfu + delta), MAX_CFU)));
                } else {
                    setCFU(type, (int) (cfu + cfu * 0.02 * growthFactor));
                }
            } else {
                setCFU(type, Math.max((int) (cfu - cfu * 0.01), 0));
            }
        }
        if (level.random.nextDouble() < spawnMiscBacteriaRate && getRealTemperature() >= 30
                && getLightLevel(level) >= 7 && getCFU(BacteriaType.ACETOBACTER) < MIN_DOMINANT_CFU) {
            setCFU(BacteriaType.ACETOBACTER, getCFU(BacteriaType.ACETOBACTER) + MIN_AUXILIARY_CFU);
        }
        if (level.random.nextDouble() < spawnMiscBacteriaRate && getCFU(BacteriaType.ESCHERICHIA) < MIN_DOMINANT_CFU) {
            setCFU(BacteriaType.ESCHERICHIA, getCFU(BacteriaType.ESCHERICHIA) + MIN_AUXILIARY_CFU);
        }
    }

    private double getGrowthFactor(BacteriaType type, int actualTemp, int deltaTemperature) {
        double growthFactor;
        if (actualTemp == type.getOptimalTemp()) growthFactor = 2.0;
        else if (deltaTemperature <= type.getTolerance() / 2) growthFactor = 1.5;
        else growthFactor = 0.3;
        BacteriaType dominant = getDominantBacteria();
        if (dominant == BacteriaType.LACTOBACILLUS && dominant != type) {
            growthFactor *= 0.7;
        }
        if (dominant != null && dominant != type) {
            growthFactor *= type == BacteriaType.ESCHERICHIA ? 0.6 : 0.2;
        }
        return growthFactor;
    }

    @Override
    protected void saveAdditional(CompoundTag nbt) {
        super.saveAdditional(nbt);
        ContainerHelper.saveAllItems(nbt, itemStorage);
        nbt.putLong("industrial_fermenter.fluid_amount", fluidStorage.amount);
        nbt.put("industrial_fermenter.fluid_variant", fluidStorage.variant.toNbt());
        nbt.putInt("industrial_fermenter.temperatureFix", temperatureFix);
        nbt.putInt("industrial_fermenter.cachedPower", cachedPower);
        nbt.putInt("industrial_fermenter.progress", progress);
        nbt.putInt("industrial_fermenter.max_progress", maxProgress);
        nbt.putInt("industrial_fermenter.closingAnimationTick", closingAnimationTick);
        nbt.putIntArray("industrial_fermenter.bacteria_cfus", bacteriaCFUs);
        nbt.putInt("industrial_fermenter.cached_quality", cachedQuality);
    }

    @Override
    public void load(CompoundTag nbt) {
        super.load(nbt);
        itemStorage.clear();
        ContainerHelper.loadAllItems(nbt, itemStorage);
        CompoundTag fluidNbt = nbt.getCompound("industrial_fermenter.fluid_variant");
        if (!fluidNbt.isEmpty()) {
            fluidStorage.variant = FluidVariant.fromNbt(fluidNbt);
            fluidStorage.amount = nbt.getLong("industrial_fermenter.fluid_amount");
        } else {
            fluidStorage.variant = FluidVariant.blank();
            fluidStorage.amount = 0;
        }
        temperatureFix = nbt.getInt("industrial_fermenter.temperatureFix");
        cachedPower = nbt.getInt("industrial_fermenter.cachedPower");
        progress = nbt.getInt("industrial_fermenter.progress");
        maxProgress = nbt.getInt("industrial_fermenter.max_progress");
        closingAnimationTick = nbt.getInt("industrial_fermenter.closingAnimationTick");
        int[] tempCFU = nbt.getIntArray("industrial_fermenter.bacteria_cfus");
        bacteriaCFUs = tempCFU.length != BacteriaType.values().length ? new int[BacteriaType.values().length] : tempCFU.clone();
        cachedQuality = nbt.getInt("industrial_fermenter.cached_quality");
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void setChanged() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            ItemStackSyncS2CPacket.send(worldPosition, getItems(), level);
            sendFluidPacket(level, worldPosition);
        }
        super.setChanged();
    }

    @Override
    public NonNullList<ItemStack> getItems() {
        return itemStorage;
    }

    @Override
    public long getConsumedValue() {
        return 30 + Math.abs(temperatureFix);
    }

    @Override
    public boolean isWorking() {
        return true;
    }

    @Override
    public void energize() {
        cachedPower = 60;
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        if (side == Direction.DOWN) {
            return new int[]{OUTPUT_SLOT, BUCKET_OUTPUT_SLOT};
        }
        return new int[]{INPUT_SLOT_1, INPUT_SLOT_2, INPUT_SLOT_3, INPUT_SLOT_4, BUCKET_INPUT_SLOT};
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction dir) {
        if (dir == Direction.DOWN) {
            return false;
        }
        if (slot == BUCKET_INPUT_SLOT) {
            return stack.getItem() instanceof BucketItem || stack.is(Items.MILK_BUCKET);
        }
        return slot >= INPUT_SLOT_1 && slot <= INPUT_SLOT_4;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction dir) {
        return (slot == OUTPUT_SLOT || slot == BUCKET_OUTPUT_SLOT) && dir == Direction.DOWN;
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public Component getDisplayName() {
        return ModBlocks.INDUSTRIAL_FERMENTER.get().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
        return new IndustrialFermenterScreenHandler(syncId, playerInventory, this, this.propertyDelegate);
    }

    @Override
    public SingleVariantStorage<FluidVariant> getFluidStorage() {
        return fluidStorage;
    }

    public FluidStack getFluidStackCopy() {
        return new FluidStack(fluidStorage.variant, fluidStorage.amount);
    }

    public void reduceFix() {
        if (temperatureFix > -30) {
            temperatureFix--;
        }
    }

    public void addFix() {
        if (temperatureFix < 30) {
            temperatureFix++;
        }
    }

    public void setOpening() {
        if (level == null || level.isClientSide) return;
        level.playSound(null, worldPosition, SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 1.0F, 1.0F);
        BlockState state = level.getBlockState(worldPosition);
        level.setBlock(worldPosition, state.setValue(IndustrialFermenterBlock.IS_CLOSING, false)
                .setValue(IndustrialFermenterBlock.IS_OPENING, true), 3);
        setChanged();
    }

    public void setClosing() {
        if (level == null || level.isClientSide) return;
        level.playSound(null, worldPosition, SoundEvents.CHEST_CLOSE, SoundSource.BLOCKS, 1.0F, 1.0F);
        BlockState state = level.getBlockState(worldPosition);
        level.setBlock(worldPosition, state.setValue(IndustrialFermenterBlock.IS_OPENING, false)
                .setValue(IndustrialFermenterBlock.IS_CLOSING, true), 3);
        closingAnimationTick = 40;
        setChanged();
    }

    public int getRealTemperature() {
        return temperature + temperatureFix;
    }

    public int getProgress() {
        return progress;
    }

    public int getMaxProgress() {
        return maxProgress;
    }

    /** Empties the tank (shift + right click on the fluid gauge). */
    public void clear() {
        fluidStorage.amount = 0;
        fluidStorage.variant = FluidVariant.blank();
        setChanged();
    }

    private LazyOptional<IFluidHandler> fluidHandler = LazyOptional.of(() -> fluidStorage);

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
        if (capability == ForgeCapabilities.FLUID_HANDLER) {
            return fluidHandler.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        fluidHandler.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        fluidHandler = LazyOptional.of(() -> fluidStorage);
    }
}
