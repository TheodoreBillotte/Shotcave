package fr.theobosse.shotcave.commands;

import fr.theobosse.shotcave.commands.shotcave.CommandBuilder;
import fr.theobosse.shotcave.commands.shotcave.ShotCaveCommand;
import fr.theobosse.shotcave.translation.Text;
import net.md_5.bungee.api.chat.*;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class HelpCommand implements CommandExecutor {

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

    private List<TextComponent> getPlayerHelpMessages(Player player) {
        List<TextComponent> messages = new ArrayList<>();

        for (CommandBuilder commandBuilder: ShotCaveCommand.getCommands()) {
            if (!commandBuilder.canExecute(player))
                continue;

            TextComponent component = new TextComponent();
            component.setText(Text.get("command.help.prefix"));
            component.addExtra(
                    new ComponentBuilder(Text.get("command.help.usage-color") + Text.get(commandBuilder.getUsage()))
                            .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new net.md_5.bungee.api.chat.hover.content.Text(Text.get("command.help.command-hover"))))
                            .event(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/shotcave " + commandBuilder.getName()))
                            .create()[0]
            );
            component.addExtra(Text.format("command.help.suffix", Text.get(commandBuilder.getDescription())));
            messages.add(component);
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

        player.sendMessage(Text.format("command.help.left-decoration") + Text.format("command.help.title") + Text.format("command.help.right-decoration"));
        for (int i = 0; i < HELP_PER_PAGE; i++) {
            int index = (page - 1) * HELP_PER_PAGE + i;
            if (index >= messages.size())
                break;
            player.spigot().sendMessage(messages.get(index));
        }

        TextComponent component = new TextComponent();
        component.setText(Text.format("command.help.left-decoration"));
        if (page > 1)
            component.addExtra(previousPage(page));
        component.addExtra(Text.format("command.help.page", page, maxPage));
        if (page < maxPage)
            component.addExtra(nextPage(page));
        component.addExtra(Text.format("command.help.right-decoration"));
        player.spigot().sendMessage(component);
    }

    private BaseComponent nextPage(int page) {
        return new ComponentBuilder(Text.get("command.help.next-page"))
                .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new net.md_5.bungee.api.chat.hover.content.Text(Text.get("command.help.next-page-hover"))))
                .event(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/shotcave help " + (page + 1)))
                .create()[0];
    }

    private BaseComponent previousPage(int page) {
        return new ComponentBuilder(Text.get("command.help.previous-page"))
                .event(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new net.md_5.bungee.api.chat.hover.content.Text(Text.get("command.help.previous-page-hover"))))
                .event(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/shotcave help " + (page - 1)))
                .create()[0];
    }

}
