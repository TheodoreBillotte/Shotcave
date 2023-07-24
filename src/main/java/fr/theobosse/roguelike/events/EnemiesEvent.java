package fr.theobosse.roguelike.events;

import fr.theobosse.roguelike.RogueLike;
import fr.theobosse.roguelike.game.Enemy;
import fr.theobosse.roguelike.gui.DisplayText;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;


public class EnemiesEvent implements Listener {

    @EventHandler
    public void onArrowHit(EntityDamageByEntityEvent event){
        if (!(event.getCause().equals(EntityDamageEvent.DamageCause.PROJECTILE))) return;

        Arrow arrow = (Arrow) event.getDamager();
        if (!(arrow.getShooter() instanceof Mob)) return;
        Mob mob = (Mob) arrow.getShooter();
        if (!(event.getEntity() instanceof Player)) return;
        Player player = (Player) event.getEntity();

        DataManager data = new DataManager(mob);
        Enemy e = data.getEnemy();

        if (e == null) return;
        event.setDamage(e.getDamage());
    }

    @EventHandler
    public void damagedByPlayer(EntityDamageByEntityEvent event) {
        Entity damager = event.getDamager();
        if (!(damager instanceof Player)) return;
        Player player = (Player) damager;

        Entity entity = event.getEntity();
        ItemStack itemStack = player.getItemInHand();
        DataManager itemData = new DataManager(itemStack);

        if (itemData.contains("fireLen", PersistentDataType.INTEGER)) {
            int fireLen = itemData.get("fireLen", PersistentDataType.INTEGER);
            entity.setFireTicks(fireLen);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void damaged(EntityDamageEvent event) {
        if (event.isCancelled()) return;
        double damage = event.getFinalDamage();
        Entity entity = event.getEntity();
        World world = entity.getWorld();

        DataManager entDataManager = new DataManager(entity);
        Enemy e = entDataManager.getEnemy();
        Location loc = entity.getLocation();

        if (entDataManager.contains("life", PersistentDataType.DOUBLE) && e != null) {
            double life = entDataManager.get("life", PersistentDataType.DOUBLE);
            entDataManager.sub("life", damage);
            String name = e.getName();
            entity.setCustomName(name + " §c[" + Math.round(life - damage) + "]");
            event.setDamage(0);

            // Summon Armor Stand with damage quantity
            DisplayText.spawnFloatingText(loc, "§c" + Math.round(damage), 1.0,10);

            // Kill
            if (life - damage <= 0) {
                Enemy.die(entity);
            }

        }
    }

    @EventHandler
    public void disableCaveSpiderPoison(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player && event.getDamager() instanceof CaveSpider spider))
            return;

        event.setCancelled(true);
        player.damage(event.getDamage());

        Location location = spider.getLocation();
        location.setPitch(location.getPitch()-15);
        Vector knockback = location.toVector().subtract( player.getLocation().toVector() );

        player.setVelocity(knockback.normalize().multiply(-1));
    }
}
