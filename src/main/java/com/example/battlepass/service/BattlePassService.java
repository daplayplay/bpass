package com.example.battlepass.service;

import com.example.battlepass.config.BattlePassConfig;
import com.example.battlepass.model.DayReward;
import com.example.battlepass.model.ScheduleStatus;
import com.example.battlepass.storage.SqliteStorage;
import com.example.battlepass.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.sql.SQLException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class BattlePassService {

    private final JavaPlugin plugin;
    private final BattlePassConfig config;
    private final SqliteStorage storage;
    private final Set<String> activeClaimLocks = ConcurrentHashMap.newKeySet();

    public BattlePassService(JavaPlugin plugin, BattlePassConfig config, SqliteStorage storage) {
        this.plugin = plugin;
        this.config = config;
        this.storage = storage;
    }

    public ScheduleStatus getScheduleStatus() {
        return ScheduleCalculator.evaluate(config.getStartTime(), Instant.now());
    }

    public Set<Integer> getClaimedDays(UUID playerUuid) {
        try {
            return storage.getClaimedDays(playerUuid);
        } catch (SQLException e) {
            plugin.getLogger().warning("Failed to read claims for " + playerUuid + ": " + e.getMessage());
            return Collections.emptySet();
        }
    }

    public ClaimResult claimDay(Player player, int day) {
        if (day < 1 || day > BattlePassConfig.TOTAL_DAYS) {
            return ClaimResult.INVALID_DAY;
        }

        ScheduleStatus status = getScheduleStatus();
        if (status.state() == ScheduleStatus.State.NOT_STARTED) {
            player.playSound(player.getLocation(), config.getClaimErrorSound(), 0.9f, 1.0f);
            return ClaimResult.NOT_STARTED;
        }
        if (status.state() == ScheduleStatus.State.ENDED && !config.isAllowClaimAfterEnd()) {
            player.playSound(player.getLocation(), config.getClaimErrorSound(), 0.9f, 1.0f);
            return ClaimResult.SEASON_ENDED;
        }
        if (status.state() == ScheduleStatus.State.ACTIVE && day > status.currentDay()) {
            player.playSound(player.getLocation(), config.getClaimErrorSound(), 0.9f, 1.0f);
            return ClaimResult.DAY_LOCKED;
        }

        String lockKey = player.getUniqueId() + ":" + day;
        if (!activeClaimLocks.add(lockKey)) {
            return ClaimResult.ALREADY_CLAIMED;
        }

        try {
            Set<Integer> claimed = storage.getClaimedDays(player.getUniqueId());
            if (claimed.contains(day)) {
                player.playSound(player.getLocation(), config.getClaimErrorSound(), 0.9f, 1.0f);
                return ClaimResult.ALREADY_CLAIMED;
            }

            if (!hasFreeInventorySlot(player)) {
                player.playSound(player.getLocation(), config.getClaimErrorSound(), 0.9f, 1.0f);
                return ClaimResult.INVENTORY_FULL;
            }

            boolean inserted = storage.tryInsertClaim(player.getUniqueId(), day);
            if (!inserted) {
                player.playSound(player.getLocation(), config.getClaimErrorSound(), 0.9f, 1.0f);
                return ClaimResult.ALREADY_CLAIMED;
            }

            DayReward reward = config.getReward(day);
            ItemStack item = buildRewardItem(reward, day);
            player.getInventory().addItem(item);

            for (String rawCmd : reward.commands()) {
                String cmd = rawCmd.replace("%player%", player.getName());
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
            }

            player.playSound(player.getLocation(), config.getClaimSuccessSound(), 1.0f, 1.0f);
            return ClaimResult.SUCCESS;
        } catch (SQLException e) {
            plugin.getLogger().severe("SQLite error claiming day " + day + " for " + player.getName() + ": " + e.getMessage());
            return ClaimResult.STORAGE_ERROR;
        } finally {
            activeClaimLocks.remove(lockKey);
        }
    }

    public boolean adminGrantDay(UUID targetUuid, String targetName, int day) {
        if (day < 1 || day > BattlePassConfig.TOTAL_DAYS) {
            return false;
        }
        try {
            boolean inserted = storage.tryInsertClaim(targetUuid, day);
            Player online = Bukkit.getPlayer(targetUuid);
            if (online != null && online.isOnline()) {
                DayReward reward = config.getReward(day);
                online.getInventory().addItem(buildRewardItem(reward, day));
                for (String rawCmd : reward.commands()) {
                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), rawCmd.replace("%player%", online.getName()));
                }
            }
            return inserted;
        } catch (SQLException e) {
            plugin.getLogger().warning("Failed admin grant for " + targetName + " day " + day + ": " + e.getMessage());
            return false;
        }
    }

    public boolean adminResetDay(UUID targetUuid, int day) {
        try {
            return storage.deleteClaim(targetUuid, day);
        } catch (SQLException e) {
            plugin.getLogger().warning("Failed admin reset for " + targetUuid + " day " + day + ": " + e.getMessage());
            return false;
        }
    }

    public ItemStack buildRewardItem(DayReward reward, int day) {
        ItemStack stack = new ItemStack(reward.material(), reward.amount());
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.displayName(TextUtil.parse(reward.displayName()));
            List<Component> lore = new ArrayList<>();
            for (String line : reward.lore()) {
                lore.add(TextUtil.parse(line.replace("%day%", String.valueOf(day))));
            }
            meta.lore(lore);
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private boolean hasFreeInventorySlot(Player player) {
        ItemStack[] storageContents = player.getInventory().getStorageContents();
        for (ItemStack slot : storageContents) {
            if (slot == null || slot.getType().isAir()) {
                return true;
            }
        }
        return false;
    }

    public void shutdown() {
        activeClaimLocks.clear();
    }

    public enum ClaimResult {
        SUCCESS,
        INVALID_DAY,
        NOT_STARTED,
        SEASON_ENDED,
        DAY_LOCKED,
        ALREADY_CLAIMED,
        INVENTORY_FULL,
        STORAGE_ERROR
    }
}
