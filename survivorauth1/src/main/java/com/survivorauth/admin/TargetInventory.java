package com.survivorauth.admin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Os 36 espaços do inventário de outro jogador, para abrir num baú de 4 linhas.
 * As 3 primeiras linhas são a mochila e a última é a barra de atalhos, como na tela do jogador.
 * Funciona de qualquer distância e fecha sozinho se o dono sair ou morrer.
 */
final class TargetInventory implements Container {
    private static final int SIZE = 36;
    private final ServerPlayer target;
    private final Inventory inv;

    TargetInventory(ServerPlayer target) {
        this.target = target;
        this.inv = target.getInventory();
    }

    /** Posição na tela -> posição no Inventory (0-8 atalhos, 9-35 mochila). */
    private static int map(int slot) {
        return slot < 27 ? slot + 9 : slot - 27;
    }

    @Override
    public int getContainerSize() {
        return SIZE;
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < SIZE; i++) {
            if (!inv.getItem(i).isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return inv.getItem(map(slot));
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return inv.removeItem(map(slot), amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return inv.removeItemNoUpdate(map(slot));
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        inv.setItem(map(slot), stack);
    }

    @Override
    public void setChanged() {
        inv.setChanged();
    }

    @Override
    public boolean stillValid(Player viewer) {
        return target.isAlive() && !target.hasDisconnected();
    }

    @Override
    public void clearContent() {
        for (int i = 0; i < SIZE; i++) inv.setItem(i, ItemStack.EMPTY);
    }
}
