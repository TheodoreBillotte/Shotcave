package fr.ninesliced.shotcave.sound;

import fr.ninesliced.shotcave.api.object.sounds.ISoundPlayer;
import fr.ninesliced.shotcave.tool.GameUtil;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.Random;

public class SoundPlayer implements ISoundPlayer {
    private final Sound sound;
    final double volume;
    final double pitch;
    final double randomOffset;

    public SoundPlayer() {
        this.sound = Sound.ENTITY_CAT_AMBIENT;
        this.volume = 1.0;
        this.pitch = 1.0;
        this.randomOffset = 0.0;
    }

    public SoundPlayer(Sound sound, double volume, double pitch, double randomOffset) {
        this.sound = sound;
        this.volume = volume;
        this.pitch = pitch;
        this.randomOffset = randomOffset;
    }

    public SoundPlayer(Sound sound) {
        this.sound = sound;
        this.volume = 1.0;
        this.pitch = 1.0;
        this.randomOffset = 0.0;
    }

    public SoundPlayer(String soundName, double volume, double pitch, double randomOffset) {
        this.sound = GameUtil.getSound(soundName.toUpperCase());
        this.volume = volume;
        this.pitch = pitch;
        this.randomOffset = randomOffset;
    }

    public SoundPlayer(String soundName) {
        this.sound = GameUtil.getSound(soundName.toUpperCase());
        this.volume = 1.0;
        this.pitch = 1.0;
        this.randomOffset = 0.0;
    }

    public SoundPlayer(ConfigurationSection configSection) {
        if (configSection == null) {
            this.sound = Sound.ENTITY_CAT_AMBIENT;
            this.volume = 1.0f;
            this.pitch = 1.0f;
            this.randomOffset = 0.0f;
        } else {
            this.sound = GameUtil.getSound(configSection.getString("name", "ENTITY_CAT_AMBIENT").toUpperCase());
            this.volume = configSection.getDouble("volume", 1.0);
            this.pitch = configSection.getDouble("pitch", 1.0);
            this.randomOffset = configSection.getDouble("random-offset", 0.0);
        }

    }

    public SoundPlayer(ConfigurationSection configSection, String defName, double defVolume, double defPitch, double defRandomOffset) {
        this.sound = GameUtil.getSound(configSection.getString("name", defName).toUpperCase());
        this.volume = configSection.getDouble("volume", defVolume);
        this.pitch = configSection.getDouble("pitch", defPitch);
        this.randomOffset = configSection.getDouble("random-offset", defRandomOffset);
    }

    public void play(Location location) {
        float r = (float) ((new Random().nextDouble(2) - 1.0f) * this.randomOffset);
        World world = location.getWorld();
        if (world == null)
            return;
        world.playSound(location, this.sound, (float) this.volume, (float) (this.pitch + r));
    }

    public void play(Player player, Location location) {
        float r = (float) ((new Random().nextDouble(2) - 1.0f) * this.randomOffset);
        player.playSound(location, this.sound, (float) this.volume, (float) (this.pitch + r));
    }

    public Sound getSound() {
        return sound;
    }

    public double getPitch() {
        return pitch;
    }

    public double getVolume() {
        return volume;
    }
}
