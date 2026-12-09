package com.survivorauth.voice;

import java.util.Map;
import java.util.UUID;

import com.survivorauth.SurvivorAuth;
import com.survivorauth.net.Team;
import com.survivorauth.server.TeamVoiceCache;

import de.maxhenkel.voicechat.api.ForgeVoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;
import de.maxhenkel.voicechat.api.packets.MicrophonePacket;
import de.maxhenkel.voicechat.api.packets.StaticSoundPacket;

/**
 * Voz só do time: a fala de cada jogador é entregue apenas a quem é do mesmo time, em qualquer
 * distância. Outros times não ouvem nada. Quem ainda não fez login / não tem time não é ouvido.
 *
 * Precisa do mod Simple Voice Chat (servidor e clientes). Esta classe só é carregada pelo próprio
 * Simple Voice Chat; sem ele instalado o resto do mod funciona normalmente.
 */
@ForgeVoicechatPlugin
public class TeamVoicePlugin implements VoicechatPlugin {
    private VoicechatServerApi api;

    @Override
    public String getPluginId() {
        return SurvivorAuth.MODID + "_team_voice";
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        registration.registerEvent(MicrophonePacketEvent.class, this::onMicrophone);
    }

    private void onMicrophone(MicrophonePacketEvent event) {
        if (api == null) api = event.getVoicechat();

        // Cancela a entrega normal do Simple Voice Chat (proximidade/grupos): só o time ouve.
        event.cancel();

        VoicechatConnection sender = event.getSenderConnection();
        if (sender == null) return;

        UUID senderId = sender.getPlayer().getUuid();
        Team team = TeamVoiceCache.get(senderId);
        if (team == null) return; // sem time ou ainda sem login: ninguém ouve

        MicrophonePacket packet = event.getPacket();
        StaticSoundPacket sound = packet.staticSoundPacketBuilder().build();

        for (Map.Entry<UUID, Team> e : TeamVoiceCache.all().entrySet()) {
            if (e.getValue() != team || e.getKey().equals(senderId)) continue;
            VoicechatConnection target = api.getConnectionOf(e.getKey());
            if (target == null) continue; // colega sem o Simple Voice Chat instalado
            api.sendStaticSoundPacketTo(target, sound);
        }
    }
}
