package fr.ninesliced.shotcave.command;

import fr.ninesliced.shotcave.Shotcave;
import fr.ninesliced.shotcave.api.event.enums.DamageReason;
import fr.ninesliced.shotcave.api.game.IGame;
import fr.ninesliced.shotcave.api.game.IGameScoreboard;
import fr.ninesliced.shotcave.api.game.ILevel;
import fr.ninesliced.shotcave.api.object.entity.IGameConfigurableEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameEntity;
import fr.ninesliced.shotcave.api.object.entity.IGameLivingEntity;
import fr.ninesliced.shotcave.api.object.entity.IGamePlayer;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrate;
import fr.ninesliced.shotcave.api.object.lootcrate.ILootCrateConfig;
import fr.ninesliced.shotcave.api.object.weapons.IGunObject;
import fr.ninesliced.shotcave.api.object.weapons.IWeaponObject;
import fr.ninesliced.shotcave.manager.ArmorManager;
import fr.ninesliced.shotcave.manager.CollectibleManager;
import fr.ninesliced.shotcave.manager.GameManager;
import fr.ninesliced.shotcave.manager.WeaponManager;
import fr.ninesliced.shotcave.tool.*;
import fr.ninesliced.shotcave.translation.Text;
import fr.ninesliced.shotcave.ui.FloatingDisplay;
import fr.ninesliced.shotcave.ui.UIManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.Waterlogged;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.bukkit.scoreboard.Team;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3i;

import java.util.*;

public class TestCommand implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String cmd, @NotNull String[] args) {
        if (!(commandSender instanceof Player player)) {
            commandSender.sendMessage(Text.get("command.generic.run-by-console"));
            return false;
        }

        switch (args[0]) {
            case "datagameent" -> cmdDataGameEnt(player, args);
            case "entitygames" -> cmdEntityGames(player, args);
            case "updatescoreboard" -> cmdUpdateScoreboard(player, args);
            case "players" -> cmdPlayers(player, args);
            case "modeldata" -> cmdModelData(player, args);
            case "waterlevel" -> cmdWaterLevel(player, args);
            case "crates" -> cmdCrates(player, args);
            case "hashlocation" -> cmdHashLocation(player, args);
            case "show" -> cmdShow(player, args);
            case "hide" -> cmdHide(player, args);
            case "bar" -> cmdBar(player, args);
            case "countboss" -> cmdCountBoss(player, args);
            case "range" -> cmdRange(player, args);
            case "specs" -> cmdSpecs(player, args);
            case "state" -> cmdState(player, args);
            case "droparmors" -> cmdDropArmors(player, args);
            case "shoot" -> cmdShoot(player, args);
            case "notif" -> cmdNotif(player, args);
            case "tpboss" -> cmdTpBoss(player, args);
            case "killboss" -> cmdKillBoss(player, args);
            case "key" -> cmdKey(player, args);
            case "trims" -> cmdTrims(player, args);
            case "speed" -> cmdSpeed(player, args);
            case "location" -> cmdLocation(player, args);
            case "display" -> cmdDisplay(player, args);
            case "displaytext" -> cmdDisplayText(player, args);
            case "item" -> cmdItem(player, args);
            case "tpfar" -> cmdTpFar(player, args);
            case "fire" -> cmdFire(player, args);
            case "effects" -> cmdEffects(player, args);
            case "laser" -> cmdLaser(player, args);
            case "gameplayers" -> cmdGameplayers(player, args);
            default -> {
                player.sendMessage("§cUnknown argument.");
            }
        }

        return true;
    }

    private void cmdDataGameEnt(Player player, String[] args) {
        List<Entity> ents = player.getNearbyEntities(10, 10, 10);
        if (ents.isEmpty()) {
            player.sendMessage("no entities");
            return;
        }

        double minDist = 1000;
        Entity nearestEnt = ents.get(0);
        for (Entity e: ents) {
            double d = e.getLocation().distance(player.getLocation());
            if (d < minDist && !e.getUniqueId().equals(player.getUniqueId())) {
                minDist = d;
                nearestEnt = e;
            }
        }

        DataContainer data = new DataContainer(nearestEnt);

        player.sendMessage("Game data about " + nearestEnt.getType() + " (" + nearestEnt.getUniqueId() + ")");
        player.sendMessage("game exists : " + data.containsString("game") + " game = " + (data.containsString("game") ? data.getString("game") : "no game"));

    }

    private void cmdEntityGames(Player player, String[] args) {
        int nulls = 0;
        for (Entity ent: player.getWorld().getEntities()) {
            IGameEntity gameEnt = GameManager.getInstance().getGameEntity(ent);
            if (gameEnt == null)
                nulls++;
            //LoggerUtiroadcast("- " + gameEnt);
        }
//        LoggerUtiroadcast("nulls = " + nulls);
    }

    private void cmdUpdateScoreboard(Player player, String[] args) {    }

    private void cmdClearScoreboard(Player player, String[] args) {
        IGame game = GameManager.getInstance().getGame(player);
        if (game == null) {
            player.sendMessage("not in a game");
            return;
        }

        IGameScoreboard scoreboard = game.getScoreboard();

        if (args[1].equals("0")) {
            for (int i = 0; i < 16; i++) {
                String entryName = String.valueOf(TextUtil.getColorPrefix(i));

                Team lineTeam = scoreboard.getBoard().getTeam("roguelike-sidebar-" + i);
                if (lineTeam == null) {
                    continue;
                }

                lineTeam.removeEntry(entryName);
                scoreboard.getBoard().resetScores(entryName);
            }
        } else if (args[1].equals("1")) {
            for (int i = 0; i < 16; i++) {
                String entryName = String.valueOf(TextUtil.getColorPrefix(i));

                Team lineTeam = scoreboard.getBoard().getTeam("roguelike-sidebar-" + i);
                if (lineTeam == null) {
                    continue;
                }

                lineTeam.removeEntry(entryName);
            }
        } else if (args[1].equals("2")) {
            for (int i = 0; i < 16; i++) {
                String entryName = String.valueOf(TextUtil.getColorPrefix(i));

                Team lineTeam = scoreboard.getBoard().getTeam("roguelike-sidebar-" + i);
                if (lineTeam == null) {
                    continue;
                }

                scoreboard.getBoard().resetScores(entryName);
            }
        }
    }

    private void cmdPlayers(Player player, String[] args) {
        IGame game = GameManager.getInstance().getGame(player);
        if (game == null) {
            player.sendMessage("you're not in a game");
            return;
        }
        player.sendMessage("players (" + game.getPlayers().size() + "):");
        for (IGamePlayer gamePlayer: game.getPlayers()) {
            player.sendMessage("- " + gamePlayer.getName());
        }
    }

    private void cmdModelData(Player player, String[] args) {
        ItemStack itemStack = new ItemStack(Material.ALLIUM);
        ItemMeta meta = itemStack.getItemMeta();
        meta.setCustomModelData(1234567);
        itemStack.setItemMeta(meta);

        player.getInventory().addItem(itemStack);
    }

    private void cmdWaterLevel(Player player, String[] args) {
        IGame game = GameManager.getInstance().getGame(player);
        if (game == null) {
            player.sendMessage(Text.get("command.game.not-in-game"));
            return;
        }

        Cuboidi bossBounds = game.getBossRoomBounds();
        Vector3i a = bossBounds.getA();
        Vector3i b = bossBounds.getB();

        int waterLevel = b.y - a.y;
        boolean waterlog = true;
        if (args.length >= 2)
            waterLevel = Integer.parseInt(args[1]);
        if (args.length >= 3)
            waterlog = (args[2].equals("true"));
        player.sendMessage("Waterlogging the boss room... (waterlog = " + waterlog + ", water level = " + waterLevel + ")");
        for (int ix = a.x + 1; ix < b.x - 1; ix++) {
            for (int iy = a.y + 1; iy < Math.min(a.y + waterLevel, b.y - 1); iy++) {
                for (int iz = a.z + 1; iz < b.z - 1; iz++) {
                    Block block = player.getWorld().getBlockAt(ix, iy, iz);
                    if (waterlog && block.getType() == Material.AIR) {
                        block.setType(Material.WATER);
                    } else if (!waterlog && block.getType() == Material.WATER) {
                        block.setType(Material.AIR);
                    }
                    if (block.getBlockData() instanceof Waterlogged waterlogged) {
                        waterlogged.setWaterlogged(waterlog);
                        block.setBlockData(waterlogged);
                    }
                }
            }
        }
        player.sendMessage("Waterlogged the boss room.");
    }

    private void cmdCrates(Player player, String[] args) {
        IGame game = GameManager.getInstance().getGame(player);

        if (game == null) {
            player.sendMessage(Text.get("command.game.not-in-game"));
            return;
        }

        for (Map.Entry<ILevel, HashMap<Block, ILootCrate>> entry : game.getLootCrates().entrySet()) {
            player.sendMessage("Level: " + entry.getKey().getName());
            for (Block block : entry.getValue().keySet()) {
                player.sendMessage("- (" + block.getX() + ", " + block.getY() + ", " + block.getZ() + ") : " + game.getLootCrates().get(entry.getKey()).get(block).getConfig().getId());
            }
        }
    }

    private void cmdHashLocation(Player player, String[] args) {
        HashMap<Location, Integer> map = new HashMap<>();

        Location loc1 = new Location(player.getWorld(), 0, 0, 0);
        Location loc2 = new Location(player.getWorld(), 0, 0, 0);
        player.sendMessage("loc1 = loc2 : " + (loc1.equals(loc2)));

        map.put(loc1, 1);
        map.put(loc2, 2);

        player.sendMessage("map[loc1] = " + map.get(loc1));
        player.sendMessage("map[loc2] = " + map.get(loc2));

        player.sendMessage("------------------------------");

        HashMap<Block, Integer> map2 = new HashMap<>();

        Block block1 = player.getWorld().getBlockAt(0, 0, 0);
        Block block2 = player.getWorld().getBlockAt(0, 0, 0);
        player.sendMessage("b1 == b2 " + (block1 == block2));
        player.sendMessage("b1.equals(b2) " + (block1.equals(block2)));

        map2.put(block1, 1);
        map2.put(block2, 2);

        player.sendMessage("map2[block1] = " + map2.get(block1));
        player.sendMessage("map2[block2] = " + map2.get(block2));
    }


    private void cmdShow(Player player, String[] args) {
        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) return;
        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            onlinePlayer.showPlayer(Shotcave.instance, target);
        }
    }

    private void cmdHide(Player player, String[] args) {
        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) return;
        for (Player onlinePlayer : Bukkit.getOnlinePlayers())
            onlinePlayer.hidePlayer(Shotcave.instance, target);
    }

    private void cmdBar(Player player, String[] args) {
        if (args.length != 7) {
            player.sendMessage("§cFormat: value maxValue barSize colorFilled colorEmpty segmentFilled segmentEmpty");
        }

        String bar = UIManager.getBar(
                Double.parseDouble(args[1]),
                Double.parseDouble(args[2]),
                Integer.parseInt(args[3]),
                "§" + args[4],
                "§" + args[5],
                args[6],
                args[7]
        );
        player.sendMessage("Bar: \"" + bar + "\"");
    }

    private void cmdCountBoss(Player player, String[] args) {
        IGame game = GameManager.getInstance().getGame(player);
        if (game == null) {
            player.sendMessage("§cYou are not in a game");
            return;
        }
        if (game.getBosses().size() == 0) {
            player.sendMessage("§cThere are no bosses");
            return;
        }

        IGameConfigurableEntity boss = game.getBosses().get(0);

        int count = 0;
        for (IGameEntity entity: game.getEntities()) {
            if (entity.getEntity().getUniqueId().equals(boss.getEntity().getUniqueId())) {
                player.sendMessage("- " + boss.getEntity().getUniqueId() + " // " + entity.getEntity().getUniqueId());
                count += 1;
            }
        }
        player.sendMessage("bosses: " + game.getBosses().size() + " // count:" + count);
    }

    private void cmdRange(Player player, String[] args) {
        double min = Double.parseDouble(args[1]);
        double max = Double.parseDouble(args[2]);
        AmountRange range = new AmountRange(min, max);
        HashMap<Integer, Integer> numbers = new HashMap<>();
        double moy = 0;
        int invalid = -1;
        int iterations = 100_000;
        for (int i = (int) Math.floor(min); i <= Math.ceil(max); i++) {
            numbers.put(i, 0);
        }

        player.sendMessage("Testing " + iterations + " iterations for range(" + min + ", " + max + ")");
        for (int i = 0; i < iterations; i++) {
            int n = range.getRandomIntAmount();
            if (min-1 <= n && n <= max+1)
                numbers.put(n, numbers.get(n) + 1);
            else
                invalid = n;
            moy += n;
        }
        moy = moy / iterations;
        if (invalid != -1)
            player.sendMessage("2. INVALID NUMBER " + invalid);

        for (int i = (int) Math.floor(min); i <= Math.ceil(max); i++) {
            player.sendMessage("- " + i + ": " + numbers.get(i));
        }
        player.sendMessage("avg = " + moy);
    }

    private void cmdSpecs(Player player, String[] args) {
        IGame game = GameManager.getInstance().getGame(player);
        if (game == null) {
            player.sendMessage("you are not in a game");
            return;
        }
        player.sendMessage("spectators (" + game.getSpectators().size() + ") : ");
        for (IGamePlayer gameSpec: game.getSpectators()) {
            player.sendMessage("- " + gameSpec.getName() + ", game = " + gameSpec.getGame().getName());
        }
    }

    private void cmdState(Player player, String[] args) {
        IGamePlayer gamePlayer = GameManager.getInstance().getGamePlayer(player);
        if (gamePlayer == null) {
            player.sendMessage("you are not a game player");
            return;
        }
        player.sendMessage("state : " + gamePlayer.getState() + ", game = " + gamePlayer.getGame().getHost());
    }

    private void cmdGameplayers(Player player, String[] args) {
        for (UUID uuid: GameManager.getInstance().getPlayers().keySet()) {
            IGamePlayer gp = GameManager.getInstance().getPlayers().get(uuid);
            player.sendMessage(" - " + gp + ", game = " + gp.getGame());
        }
    }

    private void cmdLaser(Player player, String[] args) {
        Laser.GuardianLaser laser = null;
        try {
            laser = new Laser.GuardianLaser(player.getLocation(), player, Integer.parseInt(args[1]), 40);
        } catch (Exception ignored) {}
        laser.start(Shotcave.instance);

        player.sendMessage("created laser");
    }

    private void cmdEffects(Player player, String[] args) {
        for (Entity nearbyEnt: player.getNearbyEntities(10, 10, 10)) {
            if (!(nearbyEnt instanceof LivingEntity livingEntity))
                continue;
            if (nearbyEnt == player)
                continue;
            IGameLivingEntity gameLivingEntity = GameManager.getInstance().getGameLivingEntity(livingEntity);
            player.sendMessage("Effects : " + new ArrayList<>(gameLivingEntity.getEffects().stream().map(s -> "'" + s.getEffect().getId() + "'").toList()));
        }
    }

    private void cmdDropArmors(Player player, String[] args) {
        YamlConfiguration config = Configs.getConfig("armors");

        IGame game = GameManager.getInstance().getGame(player);

        for (String id : Objects.requireNonNull(config).getKeys(false)) {
            player.getWorld().dropItem(player.getLocation(), ArmorManager.getInstance().getArmor(id).build(game).getItem());
        }
    }

    private void cmdFire(Player player, String[] args) {
        player.getInventory().addItem(new ItemStack(Material.FIRE));
    }

    private void cmdTpFar(Player player, String[] args) {
        GameMath math = new GameMath(new Random());

        int rx = math.randInt(10_000, 1_000_000);
        int signx = math.randInt(0, 1)*2 - 1;
        int rz = math.randInt(10_000, 1_000_000);
        int signz = math.randInt(0, 1)*2 - 1;

        player.teleport(new Location(player.getWorld(), rx * signx, player.getLocation().getY(), rz * signz));
    }

    private void cmdItem(Player player, String[] args) {
        assert CollectibleManager.getInstance().collectibleExists("item");
        CollectibleManager.getInstance().getCollectible("item").dropItem(null, player.getLocation(), 1);
    }

    private void cmdLocation(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage("Missing argument entity type");
            return;
        }

        EntityType entityType;
        try {
            entityType = EntityType.valueOf(args[1]);
        } catch (IllegalArgumentException e) {
            player.sendMessage("Invalid entity type");
            return;
        }

        if (player.getLocation().getWorld() == null) {
            player.sendMessage("Player world is null");
            return;
        }

        player.sendMessage(String.valueOf(EntityUtil.canSpawn(entityType.name(), player.getLocation())));
    }

    private void cmdDisplayText(Player player, String[] args) {
        FloatingDisplay.spawnFloatingText(player.getLocation(), "Hello armor stand!");
    }

    private void cmdDisplay(Player player, String[] args) {
        TextDisplay display = player.getWorld().spawn(player.getLocation().clone().add(0, 2, 0), TextDisplay.class);
        display.setText("Hello display!");
        display.setBillboard(Display.Billboard.CENTER);
        display.setSeeThrough(true);
        display.setShadowed(true);

        BlockDisplay blockDisplay = player.getWorld().spawn(player.getLocation().clone().add(2, 2, 0), BlockDisplay.class);
        blockDisplay.setBillboard(Display.Billboard.CENTER);
        blockDisplay.setBlock(Bukkit.createBlockData("minecraft:honey_block"));
    }

    private void cmdKey(Player player, String[] args) {
        IGamePlayer gamePlayer = GameManager.getInstance().getGamePlayer(player);

        if (gamePlayer == null) {
            player.sendMessage(Text.get("command.game.not-in-game"));
            return;
        }

        CollectibleManager.getInstance().dropKeyItem(gamePlayer.getGame(), player.getLocation(), 1);
    }

    private void cmdKillBoss(Player player, String[] args) {
        IGame game = GameManager.getInstance().getGame(player);
        if (game == null)
            return;

        game.getBosses().forEach(b -> b.damage(null, 1000, DamageReason.UNKNOWN));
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
            Objects.requireNonNull(helMeta).setTrim(new ArmorTrim(TrimMaterial.NETHERITE, trim));
            hel.setItemMeta(helMeta);

            ArmorMeta cheMeta = (ArmorMeta) che.getItemMeta();
            Objects.requireNonNull(cheMeta).setTrim(new ArmorTrim(TrimMaterial.NETHERITE, trim));
            che.setItemMeta(cheMeta);

            ArmorMeta legMeta = (ArmorMeta) leg.getItemMeta();
            Objects.requireNonNull(legMeta).setTrim(new ArmorTrim(TrimMaterial.NETHERITE, trim));
            leg.setItemMeta(legMeta);

            ArmorMeta booMeta = (ArmorMeta) boo.getItemMeta();
            Objects.requireNonNull(booMeta).setTrim(new ArmorTrim(TrimMaterial.NETHERITE, trim));
            boo.setItemMeta(booMeta);

            Objects.requireNonNull(armorStand.getEquipment()).setHelmet(hel);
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
        IGame game = GameManager.getInstance().getGame(player);
        if (game == null)
            return;

        IGameLivingEntity entity = game.getBosses().get(0);
        if (entity != null)
            player.teleport(entity.getEntity().getLocation());
    }

    private void cmdNotif(Player player, String[] args) {
        player.sendMessage("new notif " + args[1]);
        UIManager.newNotification(player, args[1]);
    }

    private void cmdShoot(Player player, String[] args) {
        for (Entity entity: player.getWorld().getEntities()) {
            IGameLivingEntity living = GameManager.getInstance().getGameLivingEntity(entity);
            if (living == null)
                continue;
            IWeaponObject weapon = WeaponManager.getInstance().getWeapon(living);
            if (weapon instanceof IGunObject gun)
                gun.shoot(living);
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
            possibilities.add("modeldata");
            possibilities.add("waterlevel");
            possibilities.add("crates");
            possibilities.add("hashlocation");
            possibilities.add("hide");
            possibilities.add("show");
            possibilities.add("bar");
            possibilities.add("range");
            possibilities.add("state");
            possibilities.add("specs");
            possibilities.add("droparmors");
            possibilities.add("shoot");
            possibilities.add("notif");
            possibilities.add("tpboss");
            possibilities.add("trims");
            possibilities.add("killboss");
            possibilities.add("speed");
            possibilities.add("location");
            possibilities.add("display");
            possibilities.add("displaytext");
            possibilities.add("item");
            possibilities.add("tpfar");
            possibilities.add("fire");
            possibilities.add("effects");
            possibilities.add("laser");
            possibilities.add("gameplayers");
            possibilities.add("countboss");
            possibilities.add("players");
            possibilities.add("clearscoreboard");
            possibilities.add("updatescoreboard");
            possibilities.add("entitygames");
            possibilities.add("datagameent");
            ArrayList<String> completions = new ArrayList<>();

            StringUtil.copyPartialMatches(args[0], possibilities, completions);
            Collections.sort(completions);
            return completions;
        }
        return null;
    }
}
