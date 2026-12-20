package com.example.battlepass.command;

import com.example.battlepass.BattlePassPlugin;
import com.example.battlepass.config.BattlePassConfig;
import com.example.battlepass.gui.AdminGuiListener;
import com.example.battlepass.gui.BattlePassGui;
import com.example.battlepass.service.BattlePassService;
import com.example.battlepass.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class BattlePassCommand implements CommandExecutor, TabCompleter {

    private final BattlePassPlugin plugin;
    private final BattlePassConfig config;
    private final BattlePassService service;
    private final BattlePassGui gui;
    private final AdminGuiListener adminGuiListener;

    public BattlePassCommand(BattlePassPlugin plugin, BattlePassConfig config, BattlePassService service, BattlePassGui gui, AdminGuiListener adminGuiListener) {
        this.plugin = plugin;
        this.config = config;
        this.service = service;
        this.gui = gui;
        this.adminGuiListener = adminGuiListener;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("battlepass.use")) {
            sender.sendMessage(TextUtil.parse(config.getMessage("prefix") + config.getMessage("no-permission")));
            return true;
        }

        if (args.length == 0 || args[0].equalsIgnoreCase("open")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(TextUtil.parse(config.getMessage("player-only")));
                return true;
            }
            gui.open(player);
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("battlepass.reload")) {
                sender.sendMessage(TextUtil.parse(config.getMessage("prefix") + config.getMessage("no-permission")));
                return true;
            }
            plugin.reloadPluginConfig();
            sender.sendMessage(TextUtil.parse(config.getMessage("prefix") + config.getMessage("reloaded")));
            return true;
        }

        if (args[0].equalsIgnoreCase("claim")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(TextUtil.parse(config.getMessage("player-only")));
                return true;
            }
            if (args.length < 2) {
                player.sendMessage(TextUtil.parse(config.getMessage("invalid-day")));
                return true;
            }
            int day;
            try {
                day = Integer.parseInt(args[1]);
            } catch (NumberFormatException ex) {
                player.sendMessage(TextUtil.parse(config.getMessage("invalid-day")));
                return true;
            }
            handleClaim(player, day);
            return true;
        }

        if (args[0].equalsIgnoreCase("admin")) {
            if (!sender.hasPermission("battlepass.admin")) {
                sender.sendMessage(TextUtil.parse(config.getMessage("prefix") + config.getMessage("no-permission")));
                return true;
            }
            if (!(sender instanceof Player admin)) {
                sender.sendMessage(TextUtil.parse(config.getMessage("player-only")));
                return true;
            }
            Player target = args.length >= 2 ? Bukkit.getPlayer(args[1]) : admin;
            if (target != null) {
                adminGuiListener.openAdminGui(admin, target.getUniqueId(), target.getName());
            } else if (args.length >= 2) {
                OfflinePlayer offline = Bukkit.getOfflinePlayer(args[1]);
                adminGuiListener.openAdminGui(admin, offline.getUniqueId(), args[1]);
            } else {
                admin.sendMessage(TextUtil.parse(config.getMessage("admin-usage")));
            }
            return true;
        }

        sender.sendMessage(TextUtil.parse(config.getMessage("prefix") + "<gray>Использование: /bpass [open|claim <день>|reload|admin]"));
        return true;
    }

    private void handleClaim(Player player, int day) {
        BattlePassService.ClaimResult result = service.claimDay(player, day);
        String prefix = config.getMessage("prefix");
        switch (result) {
            case SUCCESS -> player.sendMessage(TextUtil.parse(prefix + config.getMessage("claimed-success").replace("%day%", String.valueOf(day))));
            case INVALID_DAY -> player.sendMessage(TextUtil.parse(prefix + config.getMessage("invalid-day")));
            case NOT_STARTED -> player.sendMessage(TextUtil.parse(prefix + config.getMessage("not-started").replace("%start_time%", config.getStartTime().toString())));
            case SEASON_ENDED -> player.sendMessage(TextUtil.parse(prefix + config.getMessage("season-ended")));
            case DAY_LOCKED -> player.sendMessage(TextUtil.parse(prefix + config.getMessage("day-locked")
                    .replace("%day%", String.valueOf(day))
                    .replace("%current_day%", String.valueOf(service.getScheduleStatus().currentDay()))));
            case ALREADY_CLAIMED -> player.sendMessage(TextUtil.parse(prefix + config.getMessage("already-claimed").replace("%day%", String.valueOf(day))));
            case INVENTORY_FULL -> player.sendMessage(TextUtil.parse(prefix + config.getMessage("inventory-full")));
            case STORAGE_ERROR -> player.sendMessage(TextUtil.parse(prefix + "<red>Ошибка базы данных при получении награды."));
        }
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        List<String> out = new ArrayList<>();
        if (args.length == 1) {
            out.add("open");
            out.add("claim");
            if (sender.hasPermission("battlepass.reload")) out.add("reload");
            if (sender.hasPermission("battlepass.admin")) out.add("admin");
        } else if (args.length == 2 && args[0].equalsIgnoreCase("claim")) {
            for (int d = 1; d <= BattlePassConfig.TOTAL_DAYS; d++) {
                out.add(String.valueOf(d));
            }
        } else if (args.length == 2 && args[0].equalsIgnoreCase("admin")) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                out.add(p.getName());
            }
        }
        return out;
    }
}
