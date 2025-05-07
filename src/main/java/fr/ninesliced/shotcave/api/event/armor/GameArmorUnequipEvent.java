package fr.ninesliced.shotcave.api.event.armor;

import fr.ninesliced.shotcave.api.object.armor.IArmorObject;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;

public class GameArmorUnequipEvent extends GameArmorEvent {
    private final IGamePlayer player;

    public GameArmorUnequipEvent(IArmorObject armor, IGamePlayer player) {
        super(armor);

        this.player = player;
    }

    public IGamePlayer getPlayer() {
        return player;
    }
}
