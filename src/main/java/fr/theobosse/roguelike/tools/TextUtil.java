package fr.theobosse.roguelike.tools;

import fr.theobosse.roguelike.game.GamePlayer;

import java.util.List;

public class TextUtil {
    public static String formatGamePlayerList(List<GamePlayer> gamePlayers) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < gamePlayers.size()-1; i++) {
            GamePlayer gamePlayer = gamePlayers.get(i);
            stringBuilder.append(gamePlayer.getPlayer().getName());
            stringBuilder.append(", ");
        }
        stringBuilder.append(gamePlayers.get(gamePlayers.size()-1).getPlayer().getName());
        return stringBuilder.toString();
    }
}
