package com.tudysmp.tudystatistic.dialog;

import com.tudysmp.tudystatistic.service.MessageService;
import com.tudysmp.tudystatistic.util.ExternalHooks;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickCallback;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.Statistic;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.text.DecimalFormat;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("UnstableApiUsage")
public final class StatsDialogService {

    private static final DecimalFormat INT_FORMAT = new DecimalFormat("#,###");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final List<Material> BLOCK_MATERIALS;

    static {
        List<Material> blocks = new ArrayList<>();
        for (Material m : Material.values()) {
            if (m.isBlock() && !m.isAir()) {
                blocks.add(m);
            }
        }
        BLOCK_MATERIALS = List.copyOf(blocks);
    }

    private final JavaPlugin plugin;
    private final ExternalHooks hooks;
    private final MessageService messageService;

    public StatsDialogService(JavaPlugin plugin, ExternalHooks hooks, MessageService messageService) {
        this.plugin = plugin;
        this.hooks = hooks;
        this.messageService = messageService;
    }

    public void openStatsDialog(Player viewer, OfflinePlayer target) {
        String targetName = target.getName() != null ? target.getName() : target.getUniqueId().toString().substring(0, 8);

        plugin.getServer().getAsyncScheduler().runNow(plugin, task -> {
            String money = hooks.formatBalance(hooks.getBalance(target));
            String playtime = formatPlaytime(target.getStatistic(Statistic.PLAY_ONE_MINUTE));
            int kills = target.getStatistic(Statistic.PLAYER_KILLS);
            int deaths = target.getStatistic(Statistic.DEATHS);
            int friends = hooks.getFriendCount(target.getUniqueId());
            long shards = hooks.getShards(target.getUniqueId());

            viewer.getScheduler().run(plugin, t -> {
                if (!viewer.isOnline()) {
                    return;
                }

                Component title = messageService.parse(
                        messageService.getString("dialog.title", "<aqua><player></aqua>"),
                        Placeholder.unparsed("player", targetName)
                );

                ItemStack skull = new ItemStack(Material.PLAYER_HEAD);
                SkullMeta meta = (SkullMeta) skull.getItemMeta();
                if (meta != null) {
                    meta.setOwningPlayer(target);
                    skull.setItemMeta(meta);
                }

                Component statsBody = Component.text(messageService.getString("dialog.label-money", "Money: "), NamedTextColor.GRAY)
                        .append(Component.text("$ ", NamedTextColor.AQUA))
                        .append(Component.text(money, NamedTextColor.WHITE))
                        .append(Component.newline())
                        .append(Component.newline())
                        .append(Component.text(messageService.getString("dialog.label-playtime", "Playtime: "), NamedTextColor.GRAY))
                        .append(Component.text(playtime, NamedTextColor.WHITE))
                        .append(Component.newline())
                        .append(Component.newline())
                        .append(Component.text(messageService.getString("dialog.label-kills", "Kills: "), NamedTextColor.GRAY))
                        .append(Component.text(String.valueOf(kills), NamedTextColor.WHITE))
                        .append(Component.newline())
                        .append(Component.newline())
                        .append(Component.text(messageService.getString("dialog.label-deaths", "Deaths: "), NamedTextColor.GRAY))
                        .append(Component.text(String.valueOf(deaths), NamedTextColor.WHITE))
                        .append(Component.newline())
                        .append(Component.newline())
                        .append(Component.text(messageService.getString("dialog.label-shards", "Shards: "), NamedTextColor.GRAY))
                        .append(Component.text(hooks.formatBalance(shards), NamedTextColor.AQUA))
                        .append(Component.newline())
                        .append(Component.newline())
                        .append(Component.text(messageService.getString("dialog.label-friends", "Friends: "), NamedTextColor.GRAY))
                        .append(Component.text(String.valueOf(friends), NamedTextColor.WHITE));

                Component fullProfileLabel = messageService.parse(
                        messageService.getString("dialog.full-profile-button", "<white>View Full Profile</white>")
                );
                Component backLabel = messageService.parse(
                        messageService.getString("dialog.back-button", "<gray>← Back</gray>")
                );

                ActionButton fullProfileButton = ActionButton.builder(fullProfileLabel)
                        .width(200)
                        .action(DialogAction.customClick(
                                (view, audience) -> {
                                    if (audience instanceof Player p) {
                                        openFullProfileDialog(p, target);
                                    }
                                },
                                ClickCallback.Options.builder().uses(1).build()
                        ))
                        .build();

                ActionButton backButton = ActionButton.builder(backLabel)
                        .width(200)
                        .action(DialogAction.customClick(
                                (view, audience) -> {
                                    if (audience instanceof Player p) {
                                        p.getScheduler().run(plugin, st -> p.performCommand("ayarlar"), null);
                                    }
                                },
                                ClickCallback.Options.builder().uses(1).build()
                        ))
                        .build();

                Dialog dialog = Dialog.create(builder -> builder.empty()
                        .base(DialogBase.builder(title)
                                .canCloseWithEscape(true)
                                .pause(false)
                                .afterAction(DialogBase.DialogAfterAction.NONE)
                                .body(List.of(
                                        DialogBody.item(skull).showTooltip(false).showDecorations(false).build(),
                                        DialogBody.plainMessage(statsBody)
                                ))
                                .build())
                        .type(DialogType.multiAction(List.of(fullProfileButton), backButton, 1))
                );

                viewer.showDialog(dialog);
            }, null);
        });
    }

    public void openFullProfileDialog(Player viewer, OfflinePlayer target) {
        String targetName = target.getName() != null ? target.getName() : target.getUniqueId().toString().substring(0, 8);

        plugin.getServer().getAsyncScheduler().runNow(plugin, task -> {
            int mobKills = target.getStatistic(Statistic.MOB_KILLS);
            long blocksMined = 0L;
            long blocksPlaced = 0L;
            for (Material mat : BLOCK_MATERIALS) {
                try {
                    blocksMined += target.getStatistic(Statistic.MINE_BLOCK, mat);
                } catch (IllegalArgumentException ignored) {
                }
                if (mat.isItem()) {
                    try {
                        blocksPlaced += target.getStatistic(Statistic.USE_ITEM, mat);
                    } catch (IllegalArgumentException ignored) {
                    }
                }
            }

            String minedStr = INT_FORMAT.format(blocksMined);
            String placedStr = INT_FORMAT.format(blocksPlaced);
            String unknown = messageService.getString("dialog.unknown", "Unknown");
            String firstJoin = target.getFirstPlayed() > 0
                    ? Instant.ofEpochMilli(target.getFirstPlayed()).atZone(ZoneId.systemDefault()).format(DATE_FORMATTER)
                    : unknown;
            String lastSeen = target.isOnline()
                    ? messageService.getString("dialog.online-now", "Online now")
                    : (target.getLastSeen() > 0
                            ? Instant.ofEpochMilli(target.getLastSeen()).atZone(ZoneId.systemDefault()).format(DATE_TIME_FORMATTER)
                            : unknown);

            viewer.getScheduler().run(plugin, t -> {
                if (!viewer.isOnline()) {
                    return;
                }

                Component title = messageService.parse(
                        messageService.getString("dialog.full-profile-title", "<aqua>ꜰᴜʟʟ ᴘʀᴏꜰɪʟᴇ · <white><player></white>"),
                        Placeholder.unparsed("player", targetName)
                );

                Component detailsBody = Component.text(messageService.getString("dialog.label-mob-kills", "Mob Kills: "), NamedTextColor.GRAY)
                        .append(Component.text(INT_FORMAT.format(mobKills), NamedTextColor.WHITE))
                        .append(Component.newline())
                        .append(Component.newline())
                        .append(Component.text(messageService.getString("dialog.label-blocks-mined", "Blocks Mined: "), NamedTextColor.GRAY))
                        .append(Component.text(minedStr, NamedTextColor.AQUA))
                        .append(Component.newline())
                        .append(Component.newline())
                        .append(Component.text(messageService.getString("dialog.label-blocks-placed", "Blocks Placed: "), NamedTextColor.GRAY))
                        .append(Component.text(placedStr, NamedTextColor.AQUA))
                        .append(Component.newline())
                        .append(Component.newline())
                        .append(Component.text(messageService.getString("dialog.label-first-join", "First Join: "), NamedTextColor.GRAY))
                        .append(Component.text(firstJoin, NamedTextColor.WHITE))
                        .append(Component.newline())
                        .append(Component.newline())
                        .append(Component.text(messageService.getString("dialog.label-last-seen", "Last Seen: "), NamedTextColor.GRAY))
                        .append(Component.text(lastSeen, target.isOnline() ? NamedTextColor.GREEN : NamedTextColor.WHITE));

                Component backLabel = messageService.parse(
                        messageService.getString("dialog.back-button", "<gray>← Back</gray>")
                );

                ActionButton backButton = ActionButton.builder(backLabel)
                        .width(200)
                        .action(DialogAction.customClick(
                                (view, audience) -> {
                                    if (audience instanceof Player p) {
                                        openStatsDialog(p, target);
                                    }
                                },
                                ClickCallback.Options.builder().uses(1).build()
                        ))
                        .build();

                Dialog dialog = Dialog.create(builder -> builder.empty()
                        .base(DialogBase.builder(title)
                                .canCloseWithEscape(true)
                                .pause(false)
                                .afterAction(DialogBase.DialogAfterAction.NONE)
                                .body(List.of(DialogBody.plainMessage(detailsBody)))
                                .build())
                        .type(DialogType.notice(backButton))
                );

                viewer.showDialog(dialog);
            }, null);
        });
    }

    private String formatPlaytime(int ticks) {
        long totalMinutes = Math.max(0L, ticks) / 1200L;
        long days = totalMinutes / 1440L;
        long hours = (totalMinutes % 1440L) / 60L;
        long minutes = totalMinutes % 60L;
        if (days > 0) {
            return days + "g " + hours + "s";
        }
        return hours + "s " + minutes + "d";
    }
}
