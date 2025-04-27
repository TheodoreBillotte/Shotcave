package fr.ninesliced.shotcave.object.weapon.object;

import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.weapons.IWeapon;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class MeleeWeaponObject extends WeaponObject {
    public MeleeWeaponObject(IGame game, IWeapon weapon, ItemStack item) {
        super(game, weapon, item);
    }

    @Override
    public void hit(IGameEntity damager, IGameLivingEntity victim, Location hitLocation) {
        // Do nothing, damage is dealt in onMeleeAttack
        assert true;
    }

    @Override
    public void onMeleeAttack(@NotNull IGameEntity attacker, @Nullable IGameLivingEntity victim, double damage) {
        super.onMeleeAttack(attacker, victim, damage);
        this.applyEffectsToVictim(attacker, victim);
        this.applyElementInteractions(attacker, victim);
    }

    @Override
    public void setDamage(double damage) {
        super.setDamage(damage);

        ItemStack item = this.getItem();
        ItemMeta meta = item.getItemMeta();

        if (meta == null)
            return;

        meta.removeAttributeModifier(Attribute.ATTACK_DAMAGE);
        meta.addAttributeModifier(Attribute.ATTACK_DAMAGE, new AttributeModifier(
                getKey("damage"), this.getDamage(), AttributeModifier.Operation.ADD_NUMBER, EquipmentSlotGroup.HAND
        ));
    }
}
