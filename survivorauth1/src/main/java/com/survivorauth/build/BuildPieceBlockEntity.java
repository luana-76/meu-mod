package com.survivorauth.build;

import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Estado de uma peça: vida, marteladas dadas, se já foi concluída alguma vez e quem a construiu.
 * Tudo roda no servidor; o visual vem do blockstate (tier / stage), que o BuildActions mantém sincronizado.
 */
public class BuildPieceBlockEntity extends BlockEntity {
    private int hp = 1;
    private int progress;
    /** Já ficou pronta alguma vez. Só peça "built" sustenta as outras (inclusive durante uma melhoria para metal). */
    private boolean built;
    private UUID owner;

    public BuildPieceBlockEntity(BlockPos pos, BlockState state) {
        super(BuildRegistry.PIECE_BE.get(), pos, state);
    }

    public int hp() { return hp; }
    public int progress() { return progress; }
    public boolean isBuilt() { return built; }
    public UUID owner() { return owner; }

    public boolean isOwner(Player player) {
        return owner != null && owner.equals(player.getUUID());
    }

    /** Peça recém-posicionada pela planta: só a estrutura, sem nada gasto. */
    public void initFrame(UUID owner, int frameHp) {
        this.owner = owner;
        this.hp = frameHp;
        this.progress = 0;
        this.built = false;
        setChanged();
    }

    public void setProgress(int progress) {
        this.progress = progress;
        setChanged();
    }

    /** Última martelada: vida cheia e a peça passa a sustentar as outras. */
    public void finish(int maxHp) {
        this.built = true;
        this.hp = maxHp;
        setChanged();
    }

    /** Começa a melhoria para metal: volta a ser estrutura (vida baixa), mas continua sustentando o que está em cima. */
    public void startUpgrade(int frameHp) {
        this.progress = 0;
        this.hp = frameHp;
        setChanged();
    }

    public void setHp(int hp) {
        this.hp = hp;
        setChanged();
    }

    // ------------------------------------------------------------------ persistência

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("hp", hp);
        tag.putInt("progress", progress);
        tag.putBoolean("built", built);
        if (owner != null) tag.putUUID("owner", owner);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        hp = tag.getInt("hp");
        progress = tag.getInt("progress");
        built = tag.getBoolean("built");
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
    }
}
