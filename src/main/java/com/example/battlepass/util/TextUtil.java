package com.example.battlepass.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TextUtil {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static final LegacyComponentSerializer LEGACY_AMPERSAND = LegacyComponentSerializer.legacyAmpersand();
    private static final Pattern HEX_PATTERN = Pattern.compile("&#([A-Fa-f0-9]{6})");
    private static final Map<String, Component> CACHE = new ConcurrentHashMap<>();

    private TextUtil() {
    }

    public static Component parse(String input) {
        if (input == null || input.isEmpty()) {
            return Component.empty();
        }
        return CACHE.computeIfAbsent(input, TextUtil::parseUncached);
    }

    private static Component parseUncached(String input) {
        String normalized = convertHexToMiniMessage(input);
        if (containsMiniMessageTags(normalized)) {
            return MINI_MESSAGE.deserialize(normalized);
        }
        return LEGACY_AMPERSAND.deserialize(normalized);
    }

    private static String convertHexToMiniMessage(String input) {
        Matcher matcher = HEX_PATTERN.matcher(input);
        StringBuffer sb = new StringBuffer();
        while (matcher.find()) {
            String hex = matcher.group(1);
            matcher.appendReplacement(sb, "<#" + hex + ">");
        }
        matcher.appendTail(sb);
        return sb.toString();
    }

    private static boolean containsMiniMessageTags(String text) {
        return text.indexOf('<') >= 0 && text.indexOf('>') > text.indexOf('<');
    }

    public static void clearCache() {
        CACHE.clear();
    }
}
