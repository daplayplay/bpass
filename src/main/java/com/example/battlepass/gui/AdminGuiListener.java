package com.example.battlepass.gui;

import com.example.battlepass.config.BattlePassConfig;
import com.example.battlepass.service.BattlePassService;
import com.example.battlepass.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class AdminGuiListener implements Listener {

    private final BattlePassService service;
    private final BattlePassConfig config;

    public AdminGuiListener(BattlePassService service, BattlePassConfig config) {
        this.service = service;
        this.config = config;
    }

    public void openAdminGui(Player admin, UUID targetUuid, String targetName) {
        String title = config.getAdminGuiTitle().replace("%target%", targetName);
        Inventory inv = Bukkit.createInventory(new AdminGuiHolder(targetUuid, targetName), 54, TextUtil.parse(title));
        Set<Integer> claimed = service.getClaimedDays(targetUuid);

        for (int day = 1; day <= BattlePassConfig.TOTAL_DAYS; day++) {
            boolean isClaimed = claimed.contains(day);
            ItemStack item = new ItemStack(isClaimed ? Material.LIME_DYE : Material.GRAY_DYE, 1);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.displayName(TextUtil.parse((isClaimed ? "<green>" : "<gray>") + "День " + day));
                meta.lore(List.of(
                        TextUtil.parse("<yellow>ЛКМ: выдать награду"),
                        TextUtil.parse("<red>ПКМ: сбросить отметку")
                ));
                item.setItemMeta(meta);
            }
            inv.setItem(day - 1, item);
        }

        admin.openInventory(inv);
        admin.playSound(admin.getLocation(), config.getAdminActionSound(), 0.9f, 1.0f);
    }

    @EventHandler
    public void onAdminClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof AdminGuiHolder holder)) {
            return;
        }
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player admin)) {
            return;
        }

        int slot = event.getRawSlot();
        if (slot < 0 || slot >= BattlePassConfig.TOTAL_DAYS) {
            return;
        }
        int day = slot + 1;

        if (event.isRightClick()) {
            service.adminResetDay(holder.getTargetUuid(), day);
            admin.sendMessage(TextUtil.parse(config.getMessage("prefix") + config.getMessage("admin-reset-success")
                    .replace("%target%", holder.getTargetName())
                    .replace("%day%", String.valueOf(day))));
        } else {
            service.adminGrantDay(holder.getTargetUuid(), holder.getTargetName(), day);
            admin.sendMessage(TextUtil.parse(config.getMessage("prefix") + config.getMessage("admin-grant-success")
                    .replace("%target%", holder.getTargetName())
                    .replace("%day%", String.valueOf(day))));
        }
        openAdminGui(admin, holder.getTargetUuid(), holder.getTargetName());
    }
}
