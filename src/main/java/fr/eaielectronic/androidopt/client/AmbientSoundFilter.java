package fr.eaielectronic.androidopt.client;

import fr.eaielectronic.androidopt.AndroidOptMod;
import fr.eaielectronic.androidopt.config.Config;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

@EventBusSubscriber(modid = AndroidOptMod.MODID, value = Dist.CLIENT)
public final class AmbientSoundFilter {
    private AmbientSoundFilter() {}

    @SubscribeEvent
    public static void onPlay(PlaySoundEvent event) {
        var sound = event.getSound();
        if (sound == null || !Config.active() || !Config.AMBIENT_OFF.get()) return;
        SoundSource source = sound.getSource();
        if (source == SoundSource.AMBIENT || source == SoundSource.WEATHER) event.setSound(null);
    }
}
