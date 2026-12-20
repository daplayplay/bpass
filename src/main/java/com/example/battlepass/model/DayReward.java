package com.example.battlepass.model;

import org.bukkit.Material;

import java.util.List;

public record DayReward(
        int day,
        Material material,
        int amount,
        String displayName,
        List<String> lore,
        List<String> commands
) {
}
