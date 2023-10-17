package fr.theobosse.shotcave.sound;

import fr.theobosse.shotcave.api.objects.sounds.IMusicPlayer;
import fr.theobosse.shotcave.tools.LoggerUtil;
import org.bukkit.Location;
import org.bukkit.Sound;

import java.util.ArrayList;

//import static net.minecraft.world.level.block.NoteBlock.getPitchFromNote;

public class MusicPlayer implements IMusicPlayer {
    private final ArrayList<Float> pitchList;
    public int musicLength;
    public Sound sound;
    public String melody;

    public MusicPlayer(String melody, Sound sound) {
        this.sound = sound;
        this.melody = melody;

        String[] noteArray = melody.split(" ");

        this.pitchList = new ArrayList<>();
        for (String note : noteArray) {
            this.pitchList.add(getPitchFromNote(note));
        }

        this.musicLength = noteArray.length;
    }

    public static float getPitchFromNote(int i) {
        return (float) Math.pow(2.0, (double) (i - 12) / 12.0);
    }

    public void playNote(int i, Location location) {
        if (location.getWorld() == null) {
            LoggerUtil.warning("MusicPlayer.playNote: location world is null");
            return;
        }
        location.getWorld().playSound(location, sound, 1.0f, getPitch(i));
    }

    public float getPitch(int i) {
        return this.pitchList.get(i);
    }

    private float getPitchFromNote(String note) {
        // https://minecraft.fandom.com/wiki/Note_Block
        double pitch = switch (note) {
            case "." -> 0.5;
            case "f#2" -> 0.5;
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
}
