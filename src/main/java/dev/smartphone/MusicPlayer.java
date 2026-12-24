package dev.smartphone;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

/** Играет звуки самой игры только у этого игрока; сервер о них не знает. */
final class MusicPlayer {
    record Track(String name, String id) {}

    static final Track[] TRACKS = {
            disc("13"), disc("cat"), disc("blocks"), disc("chirp"), disc("far"), disc("mall"),
            disc("mellohi"), disc("stal"), disc("strad"), disc("ward"), disc("11"), disc("wait"),
            disc("pigstep"), disc("otherside"), disc("5"), disc("relic"), disc("precipice"), disc("creator"),
            new Track("Фон: выживание", "music.game"),
            new Track("Фон: творческий", "music.creative"),
            new Track("Фон: меню", "music.menu")};

    private static SoundInstance sound;
    static int index = -1;

    private static Track disc(String name) {
        return new Track("Пластинка " + name, "music_disc." + name);
    }

    static void play(int i) {
        stop();
        index = Math.floorMod(i, TRACKS.length);
        Minecraft client = Minecraft.getInstance();
        client.getMusicManager().stopPlaying();
        sound = new SimpleSoundInstance(Identifier.withDefaultNamespace(TRACKS[index].id()),
                SoundSource.RECORDS, 1.0f, 1.0f, RandomSource.create(), false, 0,
                SoundInstance.Attenuation.NONE, 0, 0, 0, true);
        client.getSoundManager().play(sound);
    }

    static void stop() {
        if (sound != null) Minecraft.getInstance().getSoundManager().stop(sound);
        sound = null;
    }

    static boolean playing() {
        return sound != null && Minecraft.getInstance().getSoundManager().isActive(sound);
    }
}
