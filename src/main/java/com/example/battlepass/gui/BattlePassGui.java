package com.example.battlepass.gui;

import com.example.battlepass.config.BattlePassConfig;
import com.example.battlepass.model.DayReward;
import com.example.battlepass.model.ScheduleStatus;
import com.example.battlepass.service.BattlePassService;
import com.example.battlepass.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class BattlePassGui {

    private final BattlePassConfig config;
    private final BattlePassService service;

    public BattlePassGui(BattlePassConfig config, BattlePassService service) {
        this.config = config;
        this.service = service;
    }

    public void open(Player player) {
        ScheduleStatus status = service.getScheduleStatus();
        Set<Integer> claimedDays = service.getClaimedDays(player.getUniqueId());

        String titleRaw = config.getGuiTitle()
                .replace("%current_day%", String.valueOf(status.currentDay()))
                .replace("%time_left%", status.formattedTimeRemaining());

        Inventory inv = Bukkit.createInventory(
                new BattlePassHolder(),
                config.getGuiSize(),
                TextUtil.parse(titleRaw)
        );

        ItemStack filler = new ItemStack(config.getFillerMaterial());
        ItemMeta fillerMeta = filler.getItemMeta();
        if (fillerMeta != null) {
            fillerMeta.displayName(Component.empty());
            filler.setItemMeta(fillerMeta);
        }
        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItem(i, filler);
        }

        for (int day = 1; day <= BattlePassConfig.TOTAL_DAYS; day++) {
            DayReward reward = config.getReward(day);
            boolean claimed = claimedDays.contains(day);
            ItemStack display = buildDaySlotItem(reward, day, status, claimed);
            inv.setItem(day - 1, display);
        }

        inv.setItem(config.getInfoSlot(), buildInfoItem(status, claimedDays.size()));

        ItemStack closeItem = new ItemStack(Material.BARRIER);
        ItemMeta closeMeta = closeItem.getItemMeta();
        if (closeMeta != null) {
            closeMeta.displayName(TextUtil.parse("<red>Закрыть меню"));
            closeItem.setItemMeta(closeMeta);
        }
        inv.setItem(config.getCloseSlot(), closeItem);

        player.openInventory(inv);
        player.playSound(player.getLocation(), config.getOpenGuiSound(), 0.8f, 1.0f);
    }

    private ItemStack buildDaySlotItem(DayReward reward, int day, ScheduleStatus status, boolean claimed) {
        ItemStack item;
        String statusLine;

        if (claimed) {
            item = new ItemStack(config.getClaimedMaterial(), 1);
            statusLine = "<green>✔ Награда получена";
        } else if (status.state() == ScheduleStatus.State.ENDED && !config.isAllowClaimAfterEnd()) {
            item = new ItemStack(config.getExpiredMaterial(), 1);
            statusLine = "<dark_gray>✖ Сезон завершён";
        } else if (status.state() == ScheduleStatus.State.ACTIVE && day <= status.currentDay()) {
            item = service.buildRewardItem(reward, day);
            statusLine = "<yellow>★ Нажмите, чтобы забрать";
        } else {
            item = new ItemStack(config.getLockedMaterial(), 1);
            statusLine = "<red>🔒 Заблокировано (День " + day + ")";
        }

        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            if (claimed || status.state() == ScheduleStatus.State.ENDED || (status.state() == ScheduleStatus.State.ACTIVE && day > status.currentDay()) || status.state() == ScheduleStatus.State.NOT_STARTED) {
                meta.displayName(TextUtil.parse(reward.displayName() + " <dark_gray>(День " + day + ")"));
            }
            List<Component> lore = new ArrayList<>();
            for (String line : reward.lore()) {
                lore.add(TextUtil.parse(line.replace("%day%", String.valueOf(day))));
            }
            lore.add(Component.empty());
            lore.add(TextUtil.parse(statusLine));
            meta.lore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack buildInfoItem(ScheduleStatus status, int claimedCount) {
        ItemStack item = new ItemStack(config.getInfoMaterial(), 1);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(TextUtil.parse(config.getInfoName()));
            List<Component> lore = new ArrayList<>();
            for (String line : config.getInfoLore()) {
                String formatted = line
                        .replace("%current_day%", String.valueOf(status.currentDay()))
                        .replace("%claimed_count%", String.valueOf(claimedCount))
                        .replace("%time_left%", status.formattedTimeRemaining());
                lore.add(TextUtil.parse(formatted));
            }
            meta.lore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }
}
