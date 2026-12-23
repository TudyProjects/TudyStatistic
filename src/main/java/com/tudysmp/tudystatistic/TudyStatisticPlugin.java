package com.tudysmp.tudystatistic;

import com.tudysmp.tudystatistic.command.StatsCommandHandler;
import com.tudysmp.tudystatistic.dialog.StatsDialogService;
import com.tudysmp.tudystatistic.service.MessageService;
import com.tudysmp.tudystatistic.util.ExternalHooks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

public final class TudyStatisticPlugin extends JavaPlugin {

    private MessageService messageService;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.messageService = new MessageService(this);
        ExternalHooks hooks = new ExternalHooks();
        StatsDialogService dialogService = new StatsDialogService(this, hooks, messageService);
        StatsCommandHandler commandHandler = new StatsCommandHandler(this, dialogService, messageService);

        for (String cmdName : List.of("stats", "tudystatistic")) {
            PluginCommand cmd = getCommand(cmdName);
            if (cmd != null) {
                cmd.setExecutor(commandHandler);
                cmd.setTabCompleter(commandHandler);
            }
        }

                new com.tudysmp.tudystatistic.util.UpdateChecker(this).checkAsync();
getComponentLogger().info(Component.text("TudyStatistic başarıyla yüklendi!", NamedTextColor.AQUA));
    }

    public void reloadPluginConfigs() {
        reloadConfig();
        if (messageService != null) {
            messageService.reload();
        }
    }
}
