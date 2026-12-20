package com.example.battlepass.gui;

import com.example.battlepass.config.BattlePassConfig;
import com.example.battlepass.service.BattlePassService;
import com.example.battlepass.util.TextUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public final class BattlePassGuiListener implements Listener {

    private final BattlePassService service;
    private final BattlePassGui gui;
    private final BattlePassConfig config;

    public BattlePassGuiListener(BattlePassService service, BattlePassGui gui, BattlePassConfig config) {
        this.service = service;
        this.gui = gui;
        this.config = config;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof BattlePassHolder)) {
            return;
        }
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        int slot = event.getRawSlot();
        if (slot == config.getCloseSlot()) {
            player.closeInventory();
            return;
        }

        if (slot < 0 || slot >= BattlePassConfig.TOTAL_DAYS) {
            return;
        }

        int day = slot + 1;
        BattlePassService.ClaimResult result = service.claimDay(player, day);
        String prefix = config.getMessage("prefix");
        switch (result) {
            case SUCCESS -> {
                player.sendMessage(TextUtil.parse(prefix + config.getMessage("claimed-success").replace("%day%", String.valueOf(day))));
                gui.open(player);
            }
            case ALREADY_CLAIMED -> player.sendMessage(TextUtil.parse(prefix + config.getMessage("already-claimed").replace("%day%", String.valueOf(day))));
            case DAY_LOCKED -> player.sendMessage(TextUtil.parse(prefix + config.getMessage("day-locked")
                    .replace("%day%", String.valueOf(day))
                    .replace("%current_day%", String.valueOf(service.getScheduleStatus().currentDay()))));
            case NOT_STARTED -> player.sendMessage(TextUtil.parse(prefix + config.getMessage("not-started").replace("%start_time%", config.getStartTime().toString())));
            case SEASON_ENDED -> player.sendMessage(TextUtil.parse(prefix + config.getMessage("season-ended")));
            case INVENTORY_FULL -> player.sendMessage(TextUtil.parse(prefix + config.getMessage("inventory-full")));
            default -> player.sendMessage(TextUtil.parse(prefix + "<red>Не удалось получить награду."));
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof BattlePassHolder) {
            event.setCancelled(true);
        }
    }
}
