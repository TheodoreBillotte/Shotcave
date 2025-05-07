package fr.ninesliced.shotcave.api.event.armor;

import fr.ninesliced.shotcave.api.event.game.GameEvent;
import fr.ninesliced.shotcave.api.object.armor.IArmorObject;

public class GameArmorEvent extends GameEvent {
    private final IArmorObject armor;

    public GameArmorEvent(IArmorObject armor) {
        super(armor.getGame());

        this.armor = armor;
    }

    public IArmorObject getArmor() {
        return armor;
    }
}
