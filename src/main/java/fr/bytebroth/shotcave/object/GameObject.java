package fr.bytebroth.shotcave.object;

import fr.bytebroth.shotcave.api.game.IGame;
import fr.bytebroth.shotcave.api.object.IGameObject;

public class GameObject implements IGameObject {
    private final IGame game;

    public GameObject(IGame game) {
        this.game = game;
    }

    @Override
    public IGame getGame() {
        return game;
    }
}
