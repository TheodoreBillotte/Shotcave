package fr.ninesliced.shotcave.api.object.sounds;

import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public interface ISoundPlayer {

      /////////////////////
     //     GETTERS     //
    /////////////////////

    float getPitch();
    float getVolume();
    Sound getSound();

    ISoundPlayer clone();


      /////////////////////////////
     //     IMPLEMENTATIONS     //
    /////////////////////////////

    void play(Player player, Location location);
    void play(Location location);
}
