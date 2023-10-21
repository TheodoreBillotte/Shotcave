package fr.theobosse.shotcave.objects.entities.modules.custom;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.Level;

public class ClimblessSpiderEntity extends Spider {
    public ClimblessSpiderEntity(EntityType<? extends Spider> entitytypes, Level world) {
        super(entitytypes, world);
    }

    @Override
    public PathNavigation createNavigation(Level world) {
        return new GroundPathNavigation(this, world);
    }

}
