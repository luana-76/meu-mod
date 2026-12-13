package com.survivorauth.garden;

import java.util.ArrayList;
import java.util.List;

import com.survivorauth.config.GardenConfig;
import com.survivorauth.season.SeasonBridge;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Um slot de canteiro do DayZ: guarda água, adubo e a planta (crescimento, pragas, apodrecimento).
 *
 * Tudo avança só enquanto o chunk está carregado, em passos de 1 segundo (20 ticks). O visual vem do
 * blockstate (crop / stage / infested / wet), que este código mantém sincronizado.
 */
public class GardenSlotBlockEntity extends BlockEntity {
    /** "Cada canteiro precisa de uns 200 mL" (wiki do DayZ). */
    public static final int WATER_CAPACITY_ML = 200;
    private static final int STEP = 20;

    public enum Fertilizer { NONE, PLANT_MATERIAL, LIME }

    private double water;
    private Fertilizer fertilizer = Fertilizer.NONE;

    private Crop crop = Crop.NONE;
    private double growth;      // ticks de crescimento já acumulados
    private double required;    // ticks necessários para amadurecer (sorteado ao plantar)
    private long dryTicks;      // há quanto tempo está sem água
    private long ripeTicks;     // há quanto tempo está madura
    private boolean infested;   // com praga
    private boolean dead;       // chegou madura com praga: marrom, não dá nada
    private boolean spoiled;    // passou do ponto: apodreceu
    private long protectedUntil;

    private int tick;

    public GardenSlotBlockEntity(BlockPos pos, BlockState state) {
        super(GardenRegistry.GARDEN_SLOT_BE.get(), pos, state);
    }

    // ------------------------------------------------------------------ consultas

    public boolean hasCrop() { return crop != Crop.NONE; }
    public Crop crop() { return crop; }
    public Fertilizer fertilizer() { return fertilizer; }
    public int waterMl() { return (int) Math.round(water); }
    public int waterNeeded() { return WATER_CAPACITY_ML - waterMl(); }
    public boolean isInfested() { return infested && !dead; }
    /** Apodreceu sem ser colhida (a morta por praga não conta: ela não dá nada). */
    public boolean isSpoiled() { return spoiled && !dead; }

    /** Pronta para colher: madura, passada do ponto ou morta por praga (colher limpa o canteiro). */
    public boolean isHarvestable() { return crop != Crop.NONE && (growth >= required || dead || spoiled); }

    /** 0 broto, 1 muda, 2 crescendo, 3 quase pronta, 4 madura, 5 estragada/morta. */
    public int stage() {
        if (crop == Crop.NONE) return 0;
        if (dead || spoiled) return 5;
        if (growth >= required) return 4;
        double ratio = growth / required;
        if (ratio < 0.20) return 0;
        if (ratio < 0.45) return 1;
        if (ratio < 0.75) return 2;
        return 3;
    }

    // ------------------------------------------------------------------ ações do jogador

    public void plant(Crop crop, RandomSource random) {
        this.crop = crop;
        this.growth = 0;
        this.ripeTicks = 0;
        this.dryTicks = 0;
        this.infested = false;
        this.dead = false;
        this.spoiled = false;
        double variance = GardenConfig.GROWTH_VARIANCE_PERCENT.get() / 100.0;
        double factor = 1.0 + (random.nextDouble() * 2.0 - 1.0) * variance;
        this.required = Math.max(STEP, crop.growthMinutes() * 1200.0 * factor);
        changed();
    }

    /** Coloca até {@code ml} mL de água no slot; devolve quanto realmente entrou. */
    public int addWater(int ml) {
        int accepted = Math.max(0, Math.min(ml, waterNeeded()));
        water = Math.min(WATER_CAPACITY_ML, water + accepted);
        changed();
        return accepted;
    }

    /** Só dá para adubar uma vez por plantio e antes de a planta amadurecer. */
    public boolean canFertilize() {
        return fertilizer == Fertilizer.NONE && !(crop != Crop.NONE && isHarvestable());
    }

    public void fertilize(Fertilizer type) {
        this.fertilizer = type;
        changed();
    }

    /** Spray desinfetante diluído: cura a praga e protege por um tempo. */
    public void spray(long gameTime) {
        infested = false;
        protectedUntil = gameTime + (long) (GardenConfig.SPRAY_PROTECTION_MINUTES.get() * 1200.0);
        changed();
    }

    /** Colhe e limpa a planta. O adubo se perde; a água do solo continua. */
    public List<ItemStack> harvest() {
        List<ItemStack> drops = new ArrayList<>();
        if (crop != Crop.NONE) {
            if (spoiled && !dead) {
                // apodreceu: só sobra matéria vegetal
                drops.add(new ItemStack(GardenRegistry.PLANT_MATERIAL.get(), 1));
            } else if (!dead) {
                drops.add(new ItemStack(GardenRegistry.fruitOf(crop), crop.fruits));
                drops.add(new ItemStack(GardenRegistry.PLANT_MATERIAL.get(), crop.plantMaterial));
            }
            // morta por praga: não dá nada
        }
        clearPlant();
        changed();
        return drops;
    }

    private void clearPlant() {
        crop = Crop.NONE;
        growth = 0;
        required = 0;
        dryTicks = 0;
        ripeTicks = 0;
        infested = false;
        dead = false;
        spoiled = false;
        fertilizer = Fertilizer.NONE;
    }

    // ------------------------------------------------------------------ mensagem de status

    public Component statusMessage() {
        Component fert = Component.translatable("survivorauth.garden.fert." + fertilizer.name().toLowerCase());
        if (crop == Crop.NONE) {
            return Component.translatable("survivorauth.garden.status_empty", waterMl(), WATER_CAPACITY_ML, fert);
        }
        Component stageName = dead
                ? Component.translatable("survivorauth.garden.stage.dead")
                : Component.translatable("survivorauth.garden.stage." + stage());
        Component pests = isInfested()
                ? Component.translatable("survivorauth.garden.pests")
                : Component.empty();
        return Component.translatable("survivorauth.garden.status",
                Component.translatable("survivorauth.garden.crop." + crop.getSerializedName()),
                stageName, waterMl(), WATER_CAPACITY_ML, fert, pests);
    }

    // ------------------------------------------------------------------ tick (1x por segundo)

    public void serverTick(Level level, BlockPos pos, BlockState state) {
        tick += 1;
        if (tick < STEP) return;
        tick = 0;

        if (GardenConfig.RAIN_WATERS.get() && water < WATER_CAPACITY_ML && level.isRainingAt(pos.above())) {
            water = WATER_CAPACITY_ML;
        }

        if (crop != Crop.NONE && !dead && !spoiled) {
            if (growth < required) {
                if (water > 0) {
                    growth += STEP * SeasonBridge.gardenFactor(level) / fertilizerFactor();
                    dryTicks = 0;
                    water = Math.max(0, water - WATER_CAPACITY_ML * STEP / (GardenConfig.WATER_DRAIN_MINUTES.get() * 1200.0));
                    rollPests(level);
                } else {
                    dryTicks += STEP;
                    if (dryTicks >= GardenConfig.DRY_DEATH_MINUTES.get() * 1200.0) {
                        // secou: a planta some, o canteiro fica
                        clearPlant();
                        applyState(level, pos);
                        setChanged();
                        return;
                    }
                }
            }
            if (growth >= required) {
                if (infested) {
                    dead = true;
                } else {
                    ripeTicks += STEP;
                    if (ripeTicks >= GardenConfig.SPOIL_MINUTES.get() * 1200.0) spoiled = true;
                }
            }
        }

        applyState(level, pos);
        if (crop != Crop.NONE) setChanged();
    }

    private double fertilizerFactor() {
        return switch (fertilizer) {
            case NONE -> 1.0;
            case PLANT_MATERIAL -> GardenConfig.PLANT_MATERIAL_TIME_FACTOR.get();
            case LIME -> GardenConfig.LIME_TIME_FACTOR.get();
        };
    }

    private void rollPests(Level level) {
        if (infested || level.getGameTime() < protectedUntil) return;
        double perSecond = GardenConfig.PEST_CHANCE_PERCENT_PER_MINUTE.get() / 100.0 / 60.0;
        if (level.random.nextDouble() < perSecond) infested = true;
    }

    // ------------------------------------------------------------------ visual

    /** Copia o estado do slot para o blockstate (é ele que escolhe o modelo). */
    public void applyState(Level level, BlockPos pos) {
        BlockState current = level.getBlockState(pos);
        if (!(current.getBlock() instanceof GardenSlotBlock)) return;
        BlockState wanted = current
                .setValue(GardenSlotBlock.CROP, crop)
                .setValue(GardenSlotBlock.STAGE, stage())
                .setValue(GardenSlotBlock.INFESTED, isInfested())
                .setValue(GardenSlotBlock.WET, water > 0);
        if (wanted != current) level.setBlock(pos, wanted, Block.UPDATE_ALL);
    }

    private void changed() {
        setChanged();
        if (level != null && !level.isClientSide) applyState(level, worldPosition);
    }

    // ------------------------------------------------------------------ gravação

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putDouble("Water", water);
        tag.putString("Fertilizer", fertilizer.name());
        tag.putString("Crop", crop.getSerializedName());
        tag.putDouble("Growth", growth);
        tag.putDouble("Required", required);
        tag.putLong("DryTicks", dryTicks);
        tag.putLong("RipeTicks", ripeTicks);
        tag.putBoolean("Infested", infested);
        tag.putBoolean("Dead", dead);
        tag.putBoolean("Spoiled", spoiled);
        tag.putLong("ProtectedUntil", protectedUntil);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        water = tag.getDouble("Water");
        try {
            fertilizer = Fertilizer.valueOf(tag.getString("Fertilizer"));
        } catch (IllegalArgumentException e) {
            fertilizer = Fertilizer.NONE;
        }
        crop = Crop.byId(tag.getString("Crop"));
        growth = tag.getDouble("Growth");
        required = tag.getDouble("Required");
        dryTicks = tag.getLong("DryTicks");
        ripeTicks = tag.getLong("RipeTicks");
        infested = tag.getBoolean("Infested");
        dead = tag.getBoolean("Dead");
        spoiled = tag.getBoolean("Spoiled");
        protectedUntil = tag.getLong("ProtectedUntil");
    }
}
