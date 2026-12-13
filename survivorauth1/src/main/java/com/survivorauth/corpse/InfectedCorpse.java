package com.survivorauth.corpse;

import java.util.ArrayList;
import java.util.List;

import com.survivorauth.SurvivorAuth;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

/**
 * ZMB-05/06: quem morre vira um zumbi "Infectado" no local da morte, com TODOS os itens do inventário.
 *  - O zumbi se equipa com a melhor arma corpo a corpo e a melhor peça de armadura de cada slot
 *    (qualquer item, inclusive os deste mod; o resto do inventário fica guardado nele).
 *  - Ao morrer, o zumbi larga tudo de novo: o que vestia, o que segurava e o resto que carregava.
 * Substitui o antigo zs:zumbi/morto/criar do datapack (que só pegava uma arma e a armadura comum do chão).
 */
@EventBusSubscriber(modid = SurvivorAuth.MODID)
public final class InfectedCorpse {
    public static final String TAG = "zs_corpo_infectado";
    private static final String LOOT = "zs_corpo_itens";

    /** O jogador morreu: os drops dele viram o inventário de um zumbi. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onPlayerDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!(player.level() instanceof ServerLevel level)) return;

        List<ItemStack> items = new ArrayList<>();
        for (ItemEntity drop : event.getDrops()) {
            ItemStack stack = drop.getItem();
            if (!stack.isEmpty()) items.add(stack.copy());
        }
        if (items.isEmpty()) return; // nada para carregar: o zumbi do datapack não é mais usado, então não cria

        Zombie zombie = EntityType.ZOMBIE.create(level);
        if (zombie == null) return;
        zombie.moveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), 0F);
        zombie.setCustomName(Component.literal("Infectado").withStyle(ChatFormatting.DARK_GREEN));
        zombie.setPersistenceRequired();
        zombie.addTag(TAG);

        equip(zombie, items);

        // Tudo (inclusive o que ele veste) é largado por este mod; a chance de drop vanilla vai a zero para não duplicar.
        ListTag saved = new ListTag();
        for (ItemStack stack : items) saved.add(stack.save(level.registryAccess()));
        for (EquipmentSlot slot : EquipmentSlot.values()) zombie.setDropChance(slot, 0F);
        zombie.getPersistentData().put(LOOT, saved);

        event.getDrops().clear();
        level.addFreshEntity(zombie);
    }

    /** O zumbi infectado morreu: larga tudo o que o jogador tinha. */
    @SubscribeEvent
    public static void onZombieDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Zombie zombie) || !zombie.getTags().contains(TAG)) return;
        if (!(zombie.level() instanceof ServerLevel level)) return;
        CompoundTag data = zombie.getPersistentData();
        if (!data.contains(LOOT)) return;

        ListTag saved = data.getList(LOOT, Tag.TAG_COMPOUND);
        data.remove(LOOT); // garante que não larga duas vezes
        for (int i = 0; i < saved.size(); i++) {
            ItemStack stack = ItemStack.parse(level.registryAccess(), saved.getCompound(i)).orElse(ItemStack.EMPTY);
            if (stack.isEmpty()) continue;
            event.getDrops().add(new ItemEntity(level, zombie.getX(), zombie.getY() + 0.3D, zombie.getZ(), stack));
        }
    }

    // ------------------------------------------------------------------ equipar

    /** Tira da lista o que o zumbi vai vestir/segurar e coloca nos slots dele (a lista continua sem esses itens). */
    private static void equip(Zombie zombie, List<ItemStack> items) {
        // melhor arma corpo a corpo: maior dano de ataque na mão principal (só itens com dano de ataque, não vale pá de comida)
        ItemStack bestWeapon = ItemStack.EMPTY;
        double bestDamage = 0D;
        for (ItemStack stack : items) {
            double damage = attackDamage(stack);
            if (damage > bestDamage) {
                bestDamage = damage;
                bestWeapon = stack;
            }
        }
        if (!bestWeapon.isEmpty()) {
            zombie.setItemSlot(EquipmentSlot.MAINHAND, bestWeapon.copy());
        }

        // melhor peça de armadura por slot: maior defesa
        for (EquipmentSlot slot : new EquipmentSlot[] { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET }) {
            ItemStack best = ItemStack.EMPTY;
            int bestDefense = -1;
            for (ItemStack stack : items) {
                if (!(stack.getItem() instanceof ArmorItem armor) || armor.getEquipmentSlot() != slot) continue;
                int defense = armor.getDefense();
                if (defense > bestDefense) {
                    bestDefense = defense;
                    best = stack;
                }
            }
            if (!best.isEmpty()) zombie.setItemSlot(slot, best.copy());
        }
    }

    private static double attackDamage(ItemStack stack) {
        ItemAttributeModifiers modifiers = stack.getAttributeModifiers();
        double total = 0D;
        for (ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
            if (entry.attribute().is(Attributes.ATTACK_DAMAGE) && entry.slot() == EquipmentSlotGroup.MAINHAND) {
                total += entry.modifier().amount();
            }
        }
        return total;
    }

    private InfectedCorpse() {}
}
