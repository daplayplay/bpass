package com.example.battlepass.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public final class AdminGuiHolder implements InventoryHolder {

    private final UUID targetUuid;
    private final String targetName;

    public AdminGuiHolder(UUID targetUuid, String targetName) {
        this.targetUuid = targetUuid;
        this.targetName = targetName;
    }

    public UUID getTargetUuid() { return targetUuid; }
    public String getTargetName() { return targetName; }

    @Override
    public @NotNull Inventory getInventory() {
        throw new UnsupportedOperationException("Virtual holder");
    }
}
