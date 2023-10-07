package fr.theobosse.roguelike.commands;

import fr.theobosse.roguelike.commands.shotcave.CommandBuilder;
import fr.theobosse.roguelike.commands.shotcave.ShotCaveCommand;
import fr.theobosse.roguelike.translation.Text;
import net.md_5.bungee.api.chat.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HelpCommand implements CommandExecutor {

    private final HashMap<CommandBuilder, TextComponent> helpMessages = new HashMap<>();

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        int page = 1;
        if (args.length > 0) {
            try {
                page = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {}
        }

        if (!(sender instanceof Player)) {
            sender.sendMessage(Text.format("command.generic.run-by-console"));
            return true;
        }

        sendHelpMessage((Player) sender, page);
        return true;
    }

    private HashMap<CommandBuilder, TextComponent> getHelpMessages() {
        HashMap<CommandBuilder, TextComponent> messages = helpMessages;
        if (!messages.isEmpty())
            return messages;

        for (CommandBuilder commandBuilder: ShotCaveCommand.getCommands()) {
            TextComponent component = new TextComponent();
            component.setText("§7>>  ");
            component.addExtra(
                    new ComponentBuilder("§6" + commandBuilder.getUsage())
                            .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new net.md_5.bungee.api.chat.hover.content.Text("§aClick to run command")))
                            .event(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/shotcave " + commandBuilder.getName()))
                            .create()[0]
            );
            component.addExtra("§7 - §e" + commandBuilder.getDescription());
            messages.put(commandBuilder, component);
        }
        return messages;
    }

    private List<TextComponent> getPlayerHelpMessages(Player player) {
        List<TextComponent> messages = new ArrayList<>();
        for (Map.Entry<CommandBuilder, TextComponent> entry: getHelpMessages().entrySet()) {
            if (entry.getKey().getPermission() != null && !player.hasPermission(entry.getKey().getPermission()))
                continue;
            messages.add(entry.getValue());
        }
        return messages;
    }

    private void sendHelpMessage(Player player, int page) {
        List<TextComponent> messages = getPlayerHelpMessages(player);
        int HELP_PER_PAGE = 8;
        int maxPage = (int) Math.ceil(messages.size() / (double) HELP_PER_PAGE);

        if (page < 1 || page > maxPage) {
            player.sendMessage(Text.format("command.help.invalid-page", page, messages.size()));
            return;
        }

        player.sendMessage("§6★★★★★★★★★★   §c§lHELP   §6★★★★★★★★★★");
        for (int i = 0; i < HELP_PER_PAGE; i++) {
            int index = (page - 1) * HELP_PER_PAGE + i;
            if (index >= messages.size())
                break;
            player.spigot().sendMessage(messages.get(index));
        }

        TextComponent component = new TextComponent();
        component.setText("§6★★★★★★★★★★");
        if (page > 1)
            component.addExtra(previousPage(page));
        component.addExtra(" §e§lPAGE §a" + page + "§e/§a" + maxPage + " ");
        if (page < maxPage)
            component.addExtra(nextPage(page));
        component.addExtra("§6 ★★★★★★★★★★");
        player.spigot().sendMessage(component);
    }

    private BaseComponent nextPage(int page) {
        return new ComponentBuilder(" §6§l>> ")
                .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new net.md_5.bungee.api.chat.hover.content.Text("§aClick to go to next page")))
                .event(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/shotcave help " + (page + 1)))
                .create()[0];
    }

    private BaseComponent previousPage(int page) {
        return new ComponentBuilder(" §6§l<< ")
                .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new net.md_5.bungee.api.chat.hover.content.Text("§aClick to go to previous page")))
                .event(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/shotcave help " + (page - 1)))
                .create()[0];
    }

}
