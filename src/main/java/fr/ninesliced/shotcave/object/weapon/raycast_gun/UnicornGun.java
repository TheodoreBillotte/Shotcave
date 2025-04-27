package fr.ninesliced.shotcave.object.weapon.raycast_gun;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.object.weapon.config.LaserGun;
import fr.ninesliced.shotcave.tool.DataContainer;
import fr.ninesliced.shotcave.tool.GameUtil;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;

public class UnicornGun extends LaserGun {
    private final double rainbowStep;
    private double rainbowColor = 0;
    public UnicornGun(ConfigurationSection section) {
        super(section);

        this.rainbowStep = section.getDouble("particle.rainbow-step");
    }

    @Override
    public IWeaponObject build(IGame game) {
        IWeaponObject itemStack = super.build(game);

        DataContainer dataContainer = new DataContainer(itemStack.getItem());
        dataContainer.setDouble("particle-color", 0);

        return itemStack;
    }

    @NotNull
    protected Particle.DustOptions getParticleDustOptions() {
        this.rainbowColor = (this.rainbowColor + this.rainbowStep) % 1.0d;
        return new Particle.DustOptions(GameUtil.HSVtoRGB(rainbowColor, 1, 1), (float) this.getParticleSize());
    }
}
