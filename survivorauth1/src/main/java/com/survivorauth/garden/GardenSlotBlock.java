package com.survivorauth.garden;

import java.util.List;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Um slot de canteiro (terra cavada). Plantar, regar, adubar, pulverizar e colher acontecem clicando nele:
 *  - semente (ou batata inteira) -> planta
 *  - garrafa/cantil/panela/galão com água -> rega (200 mL por slot)
 *  - cal de jardim ou matéria vegetal -> adubo
 *  - spray desinfetante -> cura/protege contra praga
 *  - mão vazia -> colhe se estiver madura; senão mostra o estado
 */
public class GardenSlotBlock extends Block implements EntityBlock {
    public static final MapCodec<GardenSlotBlock> CODEC = simpleCodec(GardenSlotBlock::new);

    public static final EnumProperty<Crop> CROP = EnumProperty.create("crop", Crop.class);
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 5);
    public static final BooleanProperty INFESTED = BooleanProperty.create("infested");
    public static final BooleanProperty WET = BooleanProperty.create("wet");

    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 15, 16);

    public GardenSlotBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(CROP, Crop.NONE)
                .setValue(STAGE, 0)
                .setValue(INFESTED, false)
                .setValue(WET, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CROP, STAGE, INFESTED, WET);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    // ------------------------------------------------------------------ block entity

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GardenSlotBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != GardenRegistry.GARDEN_SLOT_BE.get()) return null;
        return (lvl, pos, st, be) -> ((GardenSlotBlockEntity) be).serverTick(lvl, pos, st);
    }

    // ------------------------------------------------------------------ interação com item na mão

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        Crop seedCrop = GardenRegistry.cropOfSeed(stack);
        QuantityItem quantity = stack.getItem() instanceof QuantityItem q ? q : null;
        boolean plantMaterial = stack.is(GardenRegistry.PLANT_MATERIAL.get());

        if (seedCrop == null && quantity == null && !plantMaterial) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) return ItemInteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof GardenSlotBlockEntity slot)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        boolean creative = player.getAbilities().instabuild;

        if (seedCrop != null) {
            if (slot.hasCrop()) {
                say(player, "survivorauth.garden.occupied");
            } else {
                slot.plant(seedCrop, level.random);
                if (!creative) stack.shrink(1);
                level.playSound(null, pos, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1.0F, 1.0F);
                player.displayClientMessage(Component.translatable("survivorauth.garden.planted",
                        Component.translatable("survivorauth.garden.crop." + seedCrop.getSerializedName())), true);
            }
        } else if (plantMaterial) {
            fertilize(player, level, pos, slot, stack, GardenSlotBlockEntity.Fertilizer.PLANT_MATERIAL, 1, creative);
        } else {
            switch (quantity.kind()) {
                case WATER -> water(player, level, pos, slot, stack, quantity, creative);
                case LIME -> fertilize(player, level, pos, slot, stack, GardenSlotBlockEntity.Fertilizer.LIME, 5, creative);
                case SPRAY -> spray(player, level, pos, slot, stack, quantity, creative);
            }
        }
        return ItemInteractionResult.CONSUME;
    }

    private static void water(Player player, Level level, BlockPos pos, GardenSlotBlockEntity slot,
                              ItemStack stack, QuantityItem item, boolean creative) {
        int have = item.get(stack);
        if (have <= 0 && !creative) {
            say(player, "survivorauth.garden.container_empty");
            return;
        }
        if (slot.waterNeeded() <= 0) {
            say(player, "survivorauth.garden.already_wet");
            return;
        }
        int used = slot.addWater(creative ? GardenSlotBlockEntity.WATER_CAPACITY_ML : Math.min(have, slot.waterNeeded()));
        if (!creative) item.set(stack, have - used);
        level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
        player.displayClientMessage(Component.translatable("survivorauth.garden.watered",
                slot.waterMl(), GardenSlotBlockEntity.WATER_CAPACITY_ML), true);
    }

    private static void fertilize(Player player, Level level, BlockPos pos, GardenSlotBlockEntity slot, ItemStack stack,
                                  GardenSlotBlockEntity.Fertilizer type, int cost, boolean creative) {
        if (type == GardenSlotBlockEntity.Fertilizer.LIME) {
            QuantityItem bag = (QuantityItem) stack.getItem();
            if (bag.get(stack) < cost && !creative) {
                say(player, "survivorauth.garden.container_empty");
                return;
            }
        }
        if (!slot.canFertilize()) {
            say(player, slot.fertilizer() != GardenSlotBlockEntity.Fertilizer.NONE
                    ? "survivorauth.garden.already_fertilized" : "survivorauth.garden.too_late");
            return;
        }
        slot.fertilize(type);
        if (!creative) {
            if (type == GardenSlotBlockEntity.Fertilizer.LIME) {
                QuantityItem bag = (QuantityItem) stack.getItem();
                bag.set(stack, bag.get(stack) - cost);
            } else {
                stack.shrink(cost);
            }
        }
        level.playSound(null, pos, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        say(player, "survivorauth.garden.fertilized");
    }

    private static void spray(Player player, Level level, BlockPos pos, GardenSlotBlockEntity slot,
                              ItemStack stack, QuantityItem item, boolean creative) {
        if (item.get(stack) <= 0 && !creative) {
            say(player, "survivorauth.garden.container_empty");
            return;
        }
        if (!slot.hasCrop()) {
            say(player, "survivorauth.garden.nothing_to_spray");
            return;
        }
        slot.spray(level.getGameTime());
        if (!creative) item.set(stack, item.get(stack) - 1);
        level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.6F, 1.6F);
        say(player, "survivorauth.garden.sprayed");
    }

    // ------------------------------------------------------------------ mão vazia: colher ou inspecionar

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof GardenSlotBlockEntity slot)) return InteractionResult.PASS;

        if (slot.isHarvestable()) {
            boolean rotten = slot.isSpoiled();
            Crop crop = slot.crop();
            List<ItemStack> drops = slot.harvest();
            if (drops.isEmpty()) {
                say(player, "survivorauth.garden.harvest_nothing");
            } else {
                int fruitCount = drops.get(0).getCount();
                for (ItemStack drop : drops) {
                    player.getInventory().add(drop);
                    if (!drop.isEmpty()) player.drop(drop, false);
                }
                level.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
                player.displayClientMessage(rotten
                        ? Component.translatable("survivorauth.garden.harvest_rotten")
                        : Component.translatable("survivorauth.garden.harvested", fruitCount,
                                Component.translatable("survivorauth.garden.crop." + crop.getSerializedName())), true);
            }
        } else {
            player.displayClientMessage(slot.statusMessage(), true);
        }
        return InteractionResult.CONSUME;
    }

    private static void say(Player player, String key) {
        player.displayClientMessage(Component.translatable(key), true);
    }
}
