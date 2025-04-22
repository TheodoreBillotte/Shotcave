package fr.ninesliced.shotcave.api.object.weapons;

import fr.ninesliced.shotcave.api.chemistry.Element;
import fr.ninesliced.shotcave.api.chemistry.GameEffectParameters;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.module.IModuleContainer;
import fr.ninesliced.shotcave.object.weapon.PropertyWrapper;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.function.Predicate;

public interface IWeapon extends IModuleContainer {

      /////////////////////
     //     GETTERS     //
    /////////////////////

    ConfigurationSection getConfigSection();
    PropertyWrapper getProperties();

    String getId();
    String getName();
    String getDescription();
    String getCategory();

    ArrayList<String> getLore();

    double getKnockback();
    double getAttackSpeed();
    double getSpeed();
    double getDamage();

    int getCooldown();

    Predicate<Entity> getHitCondition(IGameEntity attacker);
    ArrayList<Element> getElements();
    ArrayList<GameEffectParameters> getEffects();


      /////////////////////////////
     //     IMPLEMENTATIONS     //
    /////////////////////////////

    IWeaponObject build(IGame game);
    void initLore();
    void onMeleeAttack(@NotNull IGameEntity attacker, @Nullable IGameLivingEntity victim, double damage);
    double computeExtraDamage(IGameEntity attacker);
    void hit(IGameEntity damager, IGameLivingEntity victim, Location hitLocation);
    void onHit(IGameEntity damager, IGameLivingEntity victim, Location hitLocation);

}
