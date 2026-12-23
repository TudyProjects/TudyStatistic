package com.tudysmp.tudystatistic.command;

import com.tudysmp.tudystatistic.TudyStatisticPlugin;
import com.tudysmp.tudystatistic.dialog.StatsDialogService;
import com.tudysmp.tudystatistic.service.MessageService;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class StatsCommandHandler implements TabExecutor {

    private final TudyStatisticPlugin plugin;
    private final StatsDialogService dialogService;
    private final MessageService messageService;

    public StatsCommandHandler(
            TudyStatisticPlugin plugin,
            StatsDialogService dialogService,
            MessageService messageService
    ) {
        this.plugin = plugin;
        this.dialogService = dialogService;
        this.messageService = messageService;
    }

    @Override
    public boolean onCommand(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String[] args
    ) {
        if ("tudystatistic".equalsIgnoreCase(command.getName())) {
            if (!sender.hasPermission("tudystatistic.admin")) {
                messageService.send(sender, "no-permission");
                return true;
            }
            if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
                plugin.reloadPluginConfigs();
                messageService.send(sender, "reloaded");
                return true;
            }
            sender.sendMessage(messageService.parse("<aqua>Kullanım: <white>/tudystatistic reload</white></aqua>"));
            return true;
        }

        if (!(sender instanceof Player player)) {
            messageService.send(sender, "only-players");
            return true;
        }

        if (args.length == 0) {
            dialogService.openStatsDialog(player, player);
            return true;
        }

        String targetName = args[0];
        Player onlineTarget = Bukkit.getPlayerExact(targetName);
        if (onlineTarget != null) {
            dialogService.openStatsDialog(player, onlineTarget);
            return true;
        }

        OfflinePlayer offlineTarget = Bukkit.getOfflinePlayerIfCached(targetName);
        if (offlineTarget == null || (!offlineTarget.hasPlayedBefore() && !offlineTarget.isOnline())) {
            messageService.send(player, "player-not-found", Placeholder.unparsed("target", targetName));
            return true;
        }

        dialogService.openStatsDialog(player, offlineTarget);
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String[] args
    ) {
        if ("tudystatistic".equalsIgnoreCase(command.getName())) {
            if (args.length == 1 && sender.hasPermission("tudystatistic.admin")) {
                return "reload".startsWith(args[0].toLowerCase(Locale.ROOT)) ? List.of("reload") : List.of();
            }
            return List.of();
        }

        if (args.length == 1) {
            String lower = args[0].toLowerCase(Locale.ROOT);
            List<String> names = new ArrayList<>();
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.getName().toLowerCase(Locale.ROOT).startsWith(lower)) {
                    names.add(p.getName());
                }
            }
            return names;
        }
        return List.of();
    }
}
