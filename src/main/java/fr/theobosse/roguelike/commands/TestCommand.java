package fr.theobosse.roguelike.commands;

import fr.theobosse.roguelike.game.Game;
import fr.theobosse.roguelike.manager.GameManager;
import fr.theobosse.roguelike.objects.Armor;
import fr.theobosse.roguelike.objects.DamageReason;
import fr.theobosse.roguelike.objects.collectibles.Collectible;
import fr.theobosse.roguelike.objects.enemies.Enemy;
import fr.theobosse.roguelike.objects.weapons.Gun;
import fr.theobosse.roguelike.objects.weapons.Weapon;
import fr.theobosse.roguelike.tools.ConfigUtils;
import fr.theobosse.roguelike.tools.Configs;
import fr.theobosse.roguelike.tools.DataManager;
import fr.theobosse.roguelike.tools.DebugUtil;
import fr.theobosse.roguelike.translation.Text;
import fr.theobosse.roguelike.ui.UIManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TestCommand implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage(Text.get("command.generic.run-by-console"));
            return false;
        }

        switch (args[0]) {
            case "shoot" -> cmdShoot(player, args);
            case "notif" -> cmdNotif(player, args);
            case "tpboss" -> cmdTpBoss(player, args);
            case "killboss" -> cmdKillBoss(player, args);
            case "trims" -> cmdTrims(player, args);
            case "speed" -> cmdSpeed(player, args);
        }

        return true;
    }

    private void cmdKillBoss(Player player, String[] args) {
        Game game = GameManager.getGame(player);
        if (game == null)
            return;

        Entity entity = game.getBoss();
        Enemy enemy = Enemy.getEnemy(entity);
        if (entity != null && enemy != null)
            enemy.damage(entity, null, 20000, DamageReason.UNKNOWN);
    }

    private void cmdTrims(Player player, String[] args) {
        ArrayList<String> trims = new ArrayList<>();
        trims.add("COAST");
        trims.add("DUNE");
        trims.add("EYE");
        trims.add("RIB");
        trims.add("SENTRY");
        trims.add("SNOUT");
        trims.add("SPIRE");
        trims.add("TIDE");
        trims.add("VEX");
        trims.add("WARD");
        trims.add("WILD");

        int i = 0;
        Location loc = player.getLocation().clone();
        for (String trimName: trims) {
            TrimPattern trim = ConfigUtils.getTrimPattern(trimName);

            ArmorStand armorStand = player.getWorld().spawn(loc, ArmorStand.class);
            ItemStack hel = new ItemStack(Material.IRON_HELMET);
            ItemStack che = new ItemStack(Material.IRON_CHESTPLATE);
            ItemStack leg = new ItemStack(Material.IRON_LEGGINGS);
            ItemStack boo = new ItemStack(Material.IRON_BOOTS);

            ArmorMeta helMeta = (ArmorMeta) hel.getItemMeta();
            helMeta.setTrim(new ArmorTrim(TrimMaterial.NETHERITE, trim));
            hel.setItemMeta(helMeta);

            ArmorMeta cheMeta = (ArmorMeta) che.getItemMeta();
            cheMeta.setTrim(new ArmorTrim(TrimMaterial.NETHERITE, trim));
            che.setItemMeta(cheMeta);

            ArmorMeta legMeta = (ArmorMeta) leg.getItemMeta();
            legMeta.setTrim(new ArmorTrim(TrimMaterial.NETHERITE, trim));
            leg.setItemMeta(legMeta);

            ArmorMeta booMeta = (ArmorMeta) boo.getItemMeta();
            booMeta.setTrim(new ArmorTrim(TrimMaterial.NETHERITE, trim));
            boo.setItemMeta(booMeta);

            armorStand.getEquipment().setHelmet(hel);
            armorStand.getEquipment().setChestplate(che);
            armorStand.getEquipment().setLeggings(leg);
            armorStand.getEquipment().setBoots(boo);
            armorStand.setCustomName(trimName);
            armorStand.setCustomNameVisible(true);

            loc.add(1.2, 0, 0);
            i++;
        }
    }

    private void cmdTpBoss(Player player, String[] args) {
        Game game = GameManager.getGame(player);
        if (game == null)
            return;

        Entity entity = game.getBoss();
        if (entity != null)
            player.teleport(entity.getLocation());
    }

    private void cmdNotif(Player player, String[] args) {
        player.sendMessage("new notif " + args[1]);
        UIManager.newNotification(player, args[1]);
    }

    private void cmdShoot(Player player, String[] args) {
        for (Entity entity: player.getWorld().getEntities()) {
            if (entity instanceof LivingEntity livingEntity) {
                Weapon weapon = Weapon.getWeapon(livingEntity);
                if (weapon instanceof Gun gun)
                    gun.shoot(livingEntity);
            }
        }
    }

    private void cmdSpeed(Player player, String[] args) {
        float speed = .2F * Integer.parseInt(args[1]);
        player.setWalkSpeed(speed);
        player.setFlySpeed(speed);
    }

    @Nullable
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 1) {
            ArrayList<String> possibilities = new ArrayList<>();
            possibilities.add("shoot");
            possibilities.add("notif");
            possibilities.add("tpboss");
            possibilities.add("trims");
            possibilities.add("killboss");
            possibilities.add("speed");
            ArrayList<String> completions = new ArrayList<>();

            StringUtil.copyPartialMatches(args[0], possibilities, completions);
            Collections.sort(completions);
            return completions;
        }
        return null;
    }
}
