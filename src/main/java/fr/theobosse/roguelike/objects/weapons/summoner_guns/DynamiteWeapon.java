package fr.theobosse.roguelike.objects.weapons.summoner_guns;

import fr.theobosse.roguelike.objects.enemies.DynamiteEntity;
import fr.theobosse.roguelike.objects.weapons.SummonerGun;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.translation.Text;
import org.bukkit.configuration.ConfigurationSection;

public class DynamiteWeapon extends SummonerGun {
  public DynamiteWeapon(ConfigurationSection section) { super(section); }

  @Override
  public void initLore() {
    super.initLore();

    if (!(this.mob instanceof DynamiteEntity dyn)) {
      DebugUtil.warning(
          "DynamiteWeapon.initLore: summoned enemy isn't DynamiteEntity");
      return;
    }

    itemLore.clearBucket(12);
    //        itemLore.add("§c☀ Explosion:", 12);
    //        itemLore.add("  §c☠ Damage: §a" + dyn.getDamage() + " ❤", 12);
    //        itemLore.add("  §c⌚ Fuse Time: §a" +
    //                ((double) (dyn.getFuseTimeMillis() -
    //                dyn.getFuseRandomnessMillis()))/1000.0 + "s §7-§a " +
    //                ((double) (dyn.getFuseTimeMillis() +
    //                dyn.getFuseRandomnessMillis()))/1000.0 + "s", 12);
    //        itemLore.add("  §c\uD83C\uDFF9 Range: §a" + dyn.getRange() + "m",
    //        12);

    itemLore.add(Text.get("weapon.lore.explosion.title"), 12);
    itemLore.add(Text.format("weapon.lore.explosion.damage", dyn.getDamage()),
                 12);
    itemLore.add(Text.format("weapon.lore.explosion.fuse-time",
                             ((double)(dyn.getFuseTimeMillis() -
                                       dyn.getFuseRandomnessMillis())) /
                                 1000.0,
                             ((double)(dyn.getFuseTimeMillis() +
                                       dyn.getFuseRandomnessMillis())) /
                                 1000.0),
                 12);
    itemLore.add(Text.format("weapon.lore.explosion.range", dyn.getRange()),
                 12);
  }
}
