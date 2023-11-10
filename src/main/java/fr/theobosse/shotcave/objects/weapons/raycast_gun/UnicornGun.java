package fr.theobosse.shotcave.objects.weapons.raycast_gun;

import fr.theobosse.shotcave.api.tools.DataContainer;
import fr.theobosse.shotcave.tools.GameUtil;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public class UnicornGun extends RaycastGun {
    private final double rainbowStep;
    private double rainbowColor = 0;
    public UnicornGun(ConfigurationSection section) {
        super(section);

        this.rainbowStep = section.getDouble("particle.rainbow-step");
    }

    @Override
    public ItemStack build() {
        ItemStack itemStack = super.build();

        DataContainer dataContainer = new DataContainer(itemStack);
        dataContainer.setDouble("particle-color", 0);

        return itemStack;
    }


    @Override
    @NotNull
    protected Particle.DustOptions getParticleDustOptions() {
        this.rainbowColor = (this.rainbowColor + this.rainbowStep) % 1.0d;
        return new Particle.DustOptions(GameUtil.HSVtoRGB(rainbowColor, 1, 1), (float) this.getParticleSize());
    }
}
