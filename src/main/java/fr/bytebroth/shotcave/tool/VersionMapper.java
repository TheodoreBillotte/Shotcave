package fr.bytebroth.shotcave.tool;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.level.Level;
import org.bukkit.Bukkit;
import org.bukkit.entity.Projectile;
import org.bukkit.inventory.ItemStack;

import java.lang.reflect.InvocationTargetException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class VersionMapper {

    public static String getMinecraftVersion()
    {
        Matcher matcher = Pattern.compile("(\\(MC: )([\\d.]+)(\\))").matcher(Bukkit.getVersion());
        if (matcher.find()) {
            return matcher.group(2);
        }
        return null;
    }

    public static String getNMSVersion()
    {
        String v = Bukkit.getServer().getClass().getPackage().getName();
        return v.substring(v.lastIndexOf('.') + 1);
    }

    public static void changeProjectile(Projectile projectile, ItemStack item)
    {
        try {
            ((ThrowableItemProjectile) projectile.getClass().getMethod("getHandle").invoke(projectile)).setItem(itemStackToNMS(item));
        } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }

    public static net.minecraft.world.item.ItemStack itemStackToNMS(ItemStack itemStack) {
        try {
            return (net.minecraft.world.item.ItemStack) Class.forName("org.bukkit.craftbukkit." + getNMSVersion() + ".inventory.CraftItemStack").getMethod("asNMSCopy", ItemStack.class).invoke(null, itemStack);
        } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public static ItemStack itemStackToBukkit(net.minecraft.world.item.ItemStack itemStack) {
        try {
            return (ItemStack) Class.forName("org.bukkit.craftbukkit." + getNMSVersion() + ".inventory.CraftItemStack").getMethod("asCraftMirror", net.minecraft.world.item.ItemStack.class).invoke(null, itemStack);
        } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public static Level getNMSWorld(org.bukkit.World world) {
        try {
            return (Level) world.getClass().getMethod("getHandle").invoke(world);
        } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }

    public static Entity getNMSEntity(org.bukkit.entity.Entity entity) {
        try {
            return (Entity) entity.getClass().getMethod("getHandle").invoke(entity);
        } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }

}
