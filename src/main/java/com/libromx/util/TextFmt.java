/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.ChatFormatting
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.network.chat.Style
 *  net.minecraft.network.chat.TextColor
 *  net.minecraft.resources.ResourceLocation
 */
package com.libromx.util;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;

public final class TextFmt {
    public static final ResourceLocation EMOJI_FONT = new ResourceLocation("libromx", "emoji");
    public static final Map<String, Character> EMOJI = new LinkedHashMap<String, Character>();

    private TextFmt() {
    }

    private static Component glyph(String name) {
        Character c = EMOJI.get(name);
        return c == null ? Component.empty() : Component.literal((String)String.valueOf(c)).setStyle(Style.EMPTY.withFont(EMOJI_FONT));
    }

    private static boolean isHex6(String s, int from) {
        if (from + 6 > s.length()) {
            return false;
        }
        for (int k = from; k < from + 6; ++k) {
            if (Character.digit(s.charAt(k), 16) >= 0) continue;
            return false;
        }
        return true;
    }

    public static MutableComponent parse(String s) {
        MutableComponent root = Component.empty();
        if (s == null) {
            return root;
        }
        StringBuilder buf = new StringBuilder();
        Style style = Style.EMPTY;
        int i = 0;
        while (i < s.length()) {
            String name;
            int j;
            char c = s.charAt(i);
            if (c == '&' && i + 1 < s.length()) {
                char n = s.charAt(i + 1);
                if (n == '#' && TextFmt.isHex6(s, i + 2)) {
                    TextFmt.flush(root, buf, style);
                    style = style.withColor(TextColor.fromRgb((int)Integer.parseInt(s.substring(i + 2, i + 8), 16)));
                    i += 8;
                    continue;
                }
                ChatFormatting f = ChatFormatting.getByCode((char)Character.toLowerCase(n));
                if (f != null) {
                    TextFmt.flush(root, buf, style);
                    style = style.applyFormat(f);
                    i += 2;
                    continue;
                }
            }
            if (c == ':' && (j = s.indexOf(58, i + 1)) > i + 1 && EMOJI.containsKey(name = s.substring(i + 1, j))) {
                TextFmt.flush(root, buf, style);
                root.append(TextFmt.glyph(name));
                i = j + 1;
                continue;
            }
            if (c == '\\' && i + 1 < s.length() && s.charAt(i + 1) == 'n') {
                buf.append('\n');
                i += 2;
                continue;
            }
            buf.append(c);
            ++i;
        }
        TextFmt.flush(root, buf, style);
        return root;
    }

    private static void flush(MutableComponent root, StringBuilder buf, Style style) {
        if (buf.length() > 0) {
            root.append((Component)Component.literal((String)buf.toString()).setStyle(style));
            buf.setLength(0);
        }
    }

    public static String strip(String s) {
        if (s == null) {
            return "";
        }
        String r = s.replaceAll("&#[0-9a-fA-F]{6}", "").replaceAll("&[0-9a-fk-orA-FK-OR]", "");
        for (String k : EMOJI.keySet()) {
            r = r.replace(":" + k + ":", "");
        }
        return r.replace("\\n", " ").trim();
    }

    public static String[] paragraphs(String s) {
        if (s == null || s.isEmpty()) {
            return new String[0];
        }
        return s.split("\\\\n");
    }

    static {
        EMOJI.put("corazon", Character.valueOf('\ue000'));
        EMOJI.put("estrella", Character.valueOf('\ue001'));
        EMOJI.put("calavera", Character.valueOf('\ue002'));
        EMOJI.put("diamante", Character.valueOf('\ue003'));
        EMOJI.put("chile", Character.valueOf('\ue004'));
        EMOJI.put("cempasuchil", Character.valueOf('\ue005'));
    }
}

