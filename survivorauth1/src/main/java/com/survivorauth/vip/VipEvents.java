package com.survivorauth.vip;

import java.util.UUID;

import com.survivorauth.SurvivorAuth;
import com.survivorauth.server.AuthService;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Faz o item VIP valer só para o dono: ele fica preso à conta de quem resgatou.
 * Item de outra pessoa não é pego do chão; se vier de um baú, some. VIP vencido perde os itens
 * (pode resgatar de novo com /vip kit depois de renovar). Criativo e espectador não são checados.
 */
@EventBusSubscriber(modid = SurvivorAuth.MODID)
public final class VipEvents {
    private static final String OWNER = "vip_owner";

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        VipCommands.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void onPickup(ItemEntityPickupEvent.Pre event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        ItemStack stack = event.getItemEntity().getItem();
        if (stack.getItem() instanceof VipExclusive exclusive && !allowed(player, stack, exclusive)) {
            event.setCanPickup(TriState.FALSE);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0) return;
        if (player.isCreative() || player.isSpectator() || AuthService.isPending(player)) return;

        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            check(player, inventory.getItem(slot));
        }
        check(player, player.containerMenu.getCarried()); // item preso no cursor
    }

    private static void check(ServerPlayer player, ItemStack stack) {
        if (!(stack.getItem() instanceof VipExclusive exclusive)) return;
        if (!allowed(player, stack, exclusive)) {
            Component name = stack.getHoverName().copy();
            stack.setCount(0);
            player.sendSystemMessage(Component.literal("Item exclusivo VIP removido: ")
                    .withStyle(ChatFormatting.RED).append(name));
        } else if (ownerOf(stack) == null) {
            bind(stack, player); // veio do criativo ou de /give
        }
    }

    private static boolean allowed(ServerPlayer player, ItemStack stack, VipExclusive exclusive) {
        VipRank rank = VipData.get(player.server).rankOf(player.getUUID());
        if (rank == null || exclusive.vipRank().compareTo(rank) > 0) return false;
        UUID owner = ownerOf(stack);
        return owner == null || owner.equals(player.getUUID());
    }

    private static UUID ownerOf(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.hasUUID(OWNER) ? tag.getUUID(OWNER) : null;
    }

    static void bind(ItemStack stack, ServerPlayer player) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putUUID(OWNER, player.getUUID()));
    }

    static boolean carries(ServerPlayer player, Item item) {
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (inventory.getItem(slot).is(item)) return true;
        }
        return false;
    }

    private VipEvents() {}
}
