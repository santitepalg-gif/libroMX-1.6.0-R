package com.libromx.util;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Locale;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Una entrada de item de una mision con el formato:
 *   id                      -> minecraft:bread
 *   id*cantidad             -> minecraft:bread*3
 *   id{snbt}*cantidad       -> mod:espada{display:{Name:'"Excalibur"'},CustomModelData:5}*1
 * El bloque {snbt} es el NBT completo del item (permite items CUSTOM).
 */
public final class ItemSpec {
    public static final int MAX_NBT = 16384;

    public final String id;
    public final String nbt;
    public final int count;

    private ItemSpec(String id, String nbt, int count) {
        this.id = id;
        this.nbt = nbt;
        this.count = count;
    }

    public static ItemSpec parse(String raw) {
        if (raw == null) {
            return new ItemSpec("", "", 1);
        }
        String s = raw.trim();
        int end = 0;
        while (end < s.length() && s.charAt(end) != '{' && s.charAt(end) != '*') {
            end++;
        }
        String id = s.substring(0, end).trim();
        String nbt = "";
        String rest = s.substring(end);
        if (rest.startsWith("{")) {
            int close = matchingBrace(rest);
            if (close < 0) {
                nbt = "";
                rest = "";
            } else {
                nbt = rest.substring(0, close + 1);
                rest = rest.substring(close + 1).trim();
            }
        }
        int count = 1;
        if (rest.startsWith("*")) {
            try {
                count = Integer.parseInt(rest.substring(1).trim());
            } catch (NumberFormatException e) {
                count = 1;
            }
        }
        return new ItemSpec(id, nbt, Math.max(1, Math.min(100000, count)));
    }

    /** Indice de la llave que cierra la primera '{', respetando comillas. */
    private static int matchingBrace(String s) {
        int depth = 0;
        char quote = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (quote != 0) {
                if (c == '\\') {
                    i++;
                } else if (c == quote) {
                    quote = 0;
                }
                continue;
            }
            if (c == '"' || c == '\'') {
                quote = c;
            } else if (c == '{') {
                depth++;
            } else if (c == '}') {
                depth--;
                if (depth == 0) {
                    return i;
                }
            }
        }
        return -1;
    }

    public static String encode(String id, String nbt, int count) {
        StringBuilder sb = new StringBuilder(id);
        if (nbt != null && !nbt.isEmpty()) {
            sb.append(nbt);
        }
        if (count > 1) {
            sb.append('*').append(count);
        }
        return sb.toString();
    }

    /** Clave de identidad (id + nbt) para fusionar duplicados. */
    public String key() {
        return this.id.toLowerCase(Locale.ROOT) + this.nbt;
    }

    public boolean hasNbt() {
        return !this.nbt.isEmpty();
    }

    /** Valida y normaliza el SNBT. Devuelve null si es invalido. */
    public static String normalizeNbt(String snbt) {
        if (snbt == null || snbt.isEmpty()) {
            return "";
        }
        try {
            CompoundTag tag = TagParser.parseTag(snbt);
            String out = tag.toString();
            return out.length() > MAX_NBT ? null : out;
        } catch (CommandSyntaxException | RuntimeException e) {
            return null;
        }
    }

    /** Crea el ItemStack (cantidad 1) con su NBT; ItemStack.EMPTY si el item no existe. */
    public ItemStack toStack() {
        ResourceLocation rl = ResourceLocation.tryParse(this.id.toLowerCase(Locale.ROOT));
        if (rl == null || !ForgeRegistries.ITEMS.containsKey(rl)) {
            return ItemStack.EMPTY;
        }
        Item item = ForgeRegistries.ITEMS.getValue(rl);
        if (item == null || item == Items.AIR) {
            return ItemStack.EMPTY;
        }
        ItemStack st = new ItemStack(item, 1);
        if (!this.nbt.isEmpty()) {
            try {
                st.setTag(TagParser.parseTag(this.nbt));
            } catch (CommandSyntaxException | RuntimeException e) {
                // NBT danado: se entrega el item sin NBT
            }
        }
        return st;
    }
}
