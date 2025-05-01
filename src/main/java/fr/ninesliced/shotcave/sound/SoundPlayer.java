package fr.ninesliced.shotcave.sound;

import fr.ninesliced.shotcave.api.object.sounds.ISoundPlayer;
import fr.ninesliced.shotcave.tool.GameUtil;
import fr.ninesliced.shotcave.tool.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class SoundPlayer implements ISoundPlayer {
    private final Sound sound;
    private final float volume;
    private float pitch;
    private final float randomOffset;

    private final List<Float> pitchList = new ArrayList<>();
    private SoundType soundType = SoundType.ORDERED;
    private int index = 0;

    protected SoundPlayer(SoundPlayer soundPlayer) {
        this.sound = soundPlayer.sound;
        this.volume = soundPlayer.volume;
        this.pitch = soundPlayer.pitch;
        this.randomOffset = soundPlayer.randomOffset;
        this.pitchList.addAll(soundPlayer.pitchList);
        this.soundType = soundPlayer.soundType;
        this.index = soundPlayer.index;
    }

    public SoundPlayer() {
        this.sound = Sound.ENTITY_CAT_AMBIENT;
        this.volume = 1.0f;
        this.pitch = 1.0f;
        this.randomOffset = 0.0f;
    }

    public SoundPlayer(Sound sound, float volume, float pitch, float randomOffset) {
        this.sound = sound;
        this.volume = volume;
        this.pitch = pitch;
        this.randomOffset = randomOffset;
    }

    public SoundPlayer(Sound sound) {
        this.sound = sound;
        this.volume = 1.0f;
        this.pitch = 1.0f;
        this.randomOffset = 0.0f;
    }

    public SoundPlayer(String soundName, float volume, float pitch, float randomOffset) {
        this.sound = GameUtil.getSound(soundName.toUpperCase());
        this.volume = volume;
        this.pitch = pitch;
        this.randomOffset = randomOffset;
    }

    public SoundPlayer(String soundName) {
        this.sound = GameUtil.getSound(soundName.toUpperCase());
        this.volume = 1.0f;
        this.pitch = 1.0f;
        this.randomOffset = 0.0f;
    }

    public SoundPlayer(ConfigurationSection configSection) {
        if (configSection == null) {
            this.sound = Sound.ENTITY_CAT_AMBIENT;
            this.volume = 1.0f;
            this.pitch = 1.0f;
            this.randomOffset = 0.0f;
            this.pitchList.add(1.0f);
            return;
        }
            this.sound = GameUtil.getSound(configSection.getString("name", "ENTITY_CAT_AMBIENT").toUpperCase());
            this.volume = (float) configSection.getDouble("volume", 1.0);
            this.randomOffset = (float) configSection.getDouble("random-offset", 0.0);

        if (configSection.contains("notes")) {
            this.pitchList.addAll(Arrays.stream(configSection.getString("notes", ".").split(" "))
                    .map(this::getPitchFromNote).toList());
            this.pitch = this.pitchList.getFirst();
        } else {
            this.pitch = (float) configSection.getDouble("pitch", 1.0);
        }

        if (configSection.contains("type")) {
            this.soundType = switch (configSection.getString("type", "").toUpperCase()) {
                case "RANDOM" -> SoundType.RANDOM;
                case "ORDERED" -> SoundType.ORDERED;
                default -> {
                    LoggerUtil.warning("SoundPlayer: unknown sound type '" + configSection.getString("type") + "'");
                    yield SoundType.ORDERED;
                }
            };
        }
    }

    public void play(Location location) {
        float r = (float) ((new Random().nextDouble(2) - 1.0f) * this.randomOffset);
        World world = location.getWorld();
        if (world == null)
            return;
        world.playSound(location, this.sound, this.volume, this.getPitch() + r);
    }

    public void play(Player player, Location location) {
        float r = (float) ((new Random().nextDouble(2) - 1.0f) * this.randomOffset);
        player.playSound(location, this.sound, this.volume, this.getPitch() + r);
    }

    public Sound getSound() {
        return sound;
    }

    public float getPitch() {
        if (this.pitchList.isEmpty())
            return this.pitch;

        if (this.soundType == SoundType.ORDERED) {
            this.pitch = this.pitchList.get(this.index % this.pitchList.size());
            this.index++;
        } else {
            this.index = new Random().nextInt(this.pitchList.size());
            this.pitch = this.pitchList.get(this.index);
        }
        return this.pitch;
    }

    public float getVolume() {
        return volume;
    }

    private float getPitchFromNote(String note) {
        // https://minecraft.fandom.com/wiki/Note_Block
        double pitch = switch (note) {
            case ".", "f#2" -> 0.5;
            case "g2" -> 0.529731547179648;
            case "g#2" -> 0.561231024154687;
            case "a2" -> 0.594603557501361;
            case "a#2" -> 0.629960524947437;
            case "b2" -> 0.667419927085017;
            case "c3" -> 0.707106781186548;
            case "c#3" -> 0.749153538438341;
            case "d3" -> 0.7937005259841;
            case "d#3" -> 0.840896415253715;
            case "e3" -> 0.890898718140339;
            case "f3" -> 0.943874312681694;
            case "f#3" -> 1;
            case "g3" -> 1.0594630943593;
            case "g#3" -> 1.12246204830937;
            case "a3" -> 1.18920711500272;
            case "a#3" -> 1.25992104989487;
            case "b3" -> 1.33483985417003;
            case "c4" -> 1.4142135623731;
            case "c#4" -> 1.49830707687668;
            case "d4" -> 1.5874010519682;
            case "d#4" -> 1.68179283050743;
            case "e4" -> 1.78179743628068;
            case "f4" -> 1.88774862536339;
            case "f#4" -> 2;
            default -> -1.0;
        };
        if (pitch == -1.0) {
            LoggerUtil.warning("MusicPlayer.getPitchFromNote: unknown note '" + note + "' (note must be between f#2 and f#4)");
            return 1.0f;
        }
        return (float) pitch;
    }

    private enum SoundType {
        ORDERED,
        RANDOM,
    }

    public ISoundPlayer clone() {
        return new SoundPlayer(this);
    }
}
