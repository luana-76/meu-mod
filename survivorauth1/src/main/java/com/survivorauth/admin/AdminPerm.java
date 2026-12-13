package com.survivorauth.admin;

/**
 * Permissões que um grupo de admin pode ter, uma por ferramenta (como no VPP Admin Tools).
 * O id é o que aparece nos comandos: /admin permissoes permitir moderador jogador.curar
 */
public enum AdminPerm {
    CURAR("jogador.curar", "Curar jogador (vida, fome, sede, sangramento, perna, infecção)"),
    MATAR("jogador.matar", "Matar jogador"),
    CONGELAR("jogador.congelar", "Congelar e descongelar jogador"),
    INVENTARIO("jogador.inventario", "Abrir e mexer no inventário de outro jogador"),
    EXPULSAR("jogador.expulsar", "Expulsar (kick)"),
    BANIR("jogador.banir", "Banir (com ou sem prazo) e desbanir"),
    IR("teleporte.ir", "Teleportar-se até um jogador ou coordenada"),
    TRAZER("teleporte.trazer", "Puxar jogador até você"),
    DEUS("admin.deus", "Modo deus (não leva dano)"),
    INVISIVEL("admin.invisivel", "Ficar invisível"),
    ESPECTAR("admin.espectar", "Câmera livre / observar jogador e voltar ao ponto de origem"),
    DAR_ITEM("itens.dar", "Criar itens"),
    CLIMA("servidor.clima", "Mudar clima e hora"),
    ANUNCIAR("servidor.anunciar", "Anúncio para todos"),
    CONTAS("servidor.contas", "Comandos /sauth (contas de login e times)"),
    VIP("servidor.vip", "Dar e remover VIP"),
    VEICULOS("servidor.veiculos", "Criar carros abandonados e ajustar a contagem global"),
    LOGS("servidor.logs", "Ver o registro de ações de admin e receber os avisos");

    public final String id;
    public final String description;

    AdminPerm(String id, String description) {
        this.id = id;
        this.description = description;
    }

    public static AdminPerm byId(String id) {
        for (AdminPerm p : values()) {
            if (p.id.equalsIgnoreCase(id)) return p;
        }
        return null;
    }
}
