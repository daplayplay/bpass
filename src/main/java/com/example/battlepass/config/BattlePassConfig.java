package com.example.battlepass.config;

import com.example.battlepass.model.DayReward;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class BattlePassConfig {

    public static final int TOTAL_DAYS = 31;

    private final JavaPlugin plugin;
    private OffsetDateTime startTime;
    private boolean allowClaimAfterEnd;
    private String sqliteFileName;

    private String guiTitle;
    private String adminGuiTitle;
    private int guiSize;
    private int infoSlot;
    private int closeSlot;

    private Material fillerMaterial;
    private Material claimedMaterial;
    private Material lockedMaterial;
    private Material expiredMaterial;

    private Material infoMaterial;
    private String infoName;
    private List<String> infoLore;

    private Sound openGuiSound;
    private Sound claimSuccessSound;
    private Sound claimErrorSound;
    private Sound adminActionSound;

    private Map<String, String> messages = new HashMap<>();
    private Map<Integer, DayReward> rewards = new HashMap<>();

    public BattlePassConfig(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        FileConfiguration cfg = plugin.getConfig();

        String startRaw = cfg.getString("battle-pass.start-time", "2026-12-01T00:00:00+02:00");
        try {
            this.startTime = OffsetDateTime.parse(startRaw);
        } catch (DateTimeParseException ex) {
            plugin.getLogger().warning("Invalid battle-pass.start-time '" + startRaw + "', falling back to UTC now.");
            this.startTime = OffsetDateTime.now(ZoneOffset.UTC);
        }

        this.allowClaimAfterEnd = cfg.getBoolean("battle-pass.allow-claim-after-end", false);
        this.sqliteFileName = cfg.getString("storage.sqlite-file", "battlepass.db");

        this.guiTitle = cfg.getString("gui.title", "<gradient:#00d2ff:#3a7bd5>Battle Pass</gradient> <gray>%current_day%/31");
        this.adminGuiTitle = cfg.getString("gui.admin-title", "<red>Battle Pass Admin <gray>%target%");
        this.guiSize = Math.max(54, cfg.getInt("gui.size", 54));
        this.infoSlot = cfg.getInt("gui.info-slot", 40);
        this.closeSlot = cfg.getInt("gui.close-slot", 49);

        this.fillerMaterial = parseMaterial(cfg.getString("gui.filler-material"), Material.GRAY_STAINED_GLASS_PANE);
        this.claimedMaterial = parseMaterial(cfg.getString("gui.claimed-material"), Material.LIME_STAINED_GLASS_PANE);
        this.lockedMaterial = parseMaterial(cfg.getString("gui.locked-material"), Material.RED_STAINED_GLASS_PANE);
        this.expiredMaterial = parseMaterial(cfg.getString("gui.expired-material"), Material.BLACK_STAINED_GLASS_PANE);

        this.infoMaterial = parseMaterial(cfg.getString("gui.info-item.material"), Material.CLOCK);
        this.infoName = cfg.getString("gui.info-item.name", "<gold>Прогресс Battle Pass");
        this.infoLore = cfg.getStringList("gui.info-item.lore");

        this.openGuiSound = parseSound(cfg.getString("sounds.open-gui"), Sound.UI_BUTTON_CLICK);
        this.claimSuccessSound = parseSound(cfg.getString("sounds.claim-success"), Sound.ENTITY_PLAYER_LEVELUP);
        this.claimErrorSound = parseSound(cfg.getString("sounds.claim-error"), Sound.ENTITY_VILLAGER_NO);
        this.adminActionSound = parseSound(cfg.getString("sounds.admin-action"), Sound.BLOCK_NOTE_BLOCK_PLING);

        Map<String, String> loadedMessages = new HashMap<>();
        ConfigurationSection msgSec = cfg.getConfigurationSection("messages");
        if (msgSec != null) {
            for (String key : msgSec.getKeys(false)) {
                loadedMessages.put(key, msgSec.getString(key, ""));
            }
        }
        this.messages = loadedMessages;

        Map<Integer, DayReward> loadedRewards = new HashMap<>();
        ConfigurationSection rewSec = cfg.getConfigurationSection("rewards");
        for (int day = 1; day <= TOTAL_DAYS; day++) {
            ConfigurationSection dSec = rewSec != null ? rewSec.getConfigurationSection(String.valueOf(day)) : null;
            if (dSec == null) {
                loadedRewards.put(day, new DayReward(
                        day,
                        Material.DIAMOND,
                        1,
                        "<aqua>Награда дня " + day,
                        List.of("<gray>Награда за день " + day),
                        List.of()
                ));
                continue;
            }
            Material mat = parseMaterial(dSec.getString("material"), Material.DIAMOND);
            int amount = Math.max(1, Math.min(64, dSec.getInt("amount", 1)));
            String name = dSec.getString("name", "<white>День " + day);
            List<String> lore = dSec.getStringList("lore");
            List<String> commands = dSec.getStringList("commands");
            loadedRewards.put(day, new DayReward(day, mat, amount, name, lore, commands));
        }
        this.rewards = loadedRewards;
    }

    private Material parseMaterial(String raw, Material fallback) {
        if (raw == null) return fallback;
        Material mat = Material.matchMaterial(raw.trim());
        return mat != null ? mat : fallback;
    }

    private Sound parseSound(String raw, Sound fallback) {
        if (raw == null) return fallback;
        try {
            return Sound.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return fallback;
        }
    }

    public OffsetDateTime getStartTime() { return startTime; }
    public boolean isAllowClaimAfterEnd() { return allowClaimAfterEnd; }
    public String getSqliteFileName() { return sqliteFileName; }
    public String getGuiTitle() { return guiTitle; }
    public String getAdminGuiTitle() { return adminGuiTitle; }
    public int getGuiSize() { return guiSize; }
    public int getInfoSlot() { return infoSlot; }
    public int getCloseSlot() { return closeSlot; }
    public Material getFillerMaterial() { return fillerMaterial; }
    public Material getClaimedMaterial() { return claimedMaterial; }
    public Material getLockedMaterial() { return lockedMaterial; }
    public Material getExpiredMaterial() { return expiredMaterial; }
    public Material getInfoMaterial() { return infoMaterial; }
    public String getInfoName() { return infoName; }
    public List<String> getInfoLore() { return infoLore; }
    public Sound getOpenGuiSound() { return openGuiSound; }
    public Sound getClaimSuccessSound() { return claimSuccessSound; }
    public Sound getClaimErrorSound() { return claimErrorSound; }
    public Sound getAdminActionSound() { return adminActionSound; }

    public String getMessage(String key) {
        return messages.getOrDefault(key, "");
    }

    public DayReward getReward(int day) {
        return rewards.get(day);
    }

    public Map<Integer, DayReward> getAllRewards() {
        return Collections.unmodifiableMap(rewards);
    }
}
