/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.ChatFormatting
 *  net.minecraft.core.NonNullList
 *  net.minecraft.core.RegistryAccess
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.network.chat.Style
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.Items
 *  net.minecraft.world.item.crafting.CraftingRecipe
 *  net.minecraft.world.item.crafting.Ingredient
 *  net.minecraft.world.item.crafting.RecipeType
 *  net.minecraft.world.item.crafting.ShapedRecipe
 *  net.minecraftforge.registries.ForgeRegistries
 */
package com.libromx.server;

import com.libromx.PermServer;
import com.libromx.data.BookData;
import com.libromx.data.Chapter;
import com.libromx.data.Entry;
import com.libromx.data.Quest;
import com.libromx.util.ItemSpec;
import com.libromx.net.Net;
import com.libromx.net.ToastPacket;
import com.libromx.util.TextFmt;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraftforge.registries.ForgeRegistries;

public final class Actions {
    public static final List<String> BASES = List.of("peaceful", "easy", "normal", "hard", "custom");
    public static final List<String> SOUNDS = List.of("none", "chime", "bell", "pling", "levelup", "orb", "complete");

    private Actions() {
    }

    public static boolean isAdmin(ServerPlayer serverPlayer) {
        return PermServer.isAdmin(serverPlayer);
    }

    private static String clip(String s, int max) {
        if (s == null) {
            return "";
        }
        return (s = s.trim()).length() > max ? s.substring(0, max) : s;
    }

    private static String hex(String s) {
        if (s == null) {
            return "";
        }
        String t = s.trim().replace("#", "").toUpperCase(Locale.ROOT);
        if (t.length() != 6) {
            return "";
        }
        for (int i = 0; i < 6; ++i) {
            if (Character.digit(t.charAt(i), 16) >= 0) continue;
            return "";
        }
        return t;
    }

    private static String validItem(String id) {
        if (id == null || id.isBlank()) {
            return "";
        }
        ResourceLocation rl = ResourceLocation.tryParse((String)id.trim().toLowerCase(Locale.ROOT));
        if (rl == null || !ForgeRegistries.ITEMS.containsKey(rl)) {
            return "";
        }
        Item it = (Item)ForgeRegistries.ITEMS.getValue(rl);
        return it == null || it == Items.AIR ? "" : rl.toString();
    }

    private static void changed(MinecraftServer s) {
        BookData.save(s);
        Net.syncAll(s);
    }

    private static Entry clean(Entry e, int book) {
        Entry c = new Entry();
        c.id = e.id == null || e.id.isBlank() ? Entry.newId() : Actions.clip(e.id, 16);
        c.title = Actions.clip(e.title, 100);
        c.desc = Actions.clip(e.desc, 300);
        c.icon = Actions.validItem(e.icon);
        c.color = Actions.hex(e.color);
        c.sound = e.sound != null && SOUNDS.contains(e.sound) ? e.sound : "chime";
        c.toast = e.toast;
        c.chat = e.chat;
        if (book == 2) {
            String b = e.base == null ? "normal" : e.base.toLowerCase(Locale.ROOT);
            c.base = BASES.contains(b) ? b : "normal";
            c.label = Actions.clip(e.label, 24);
        }
        c.fix();
        return c;
    }

    public static String saveEntry(MinecraftServer s, int book, Entry e) {
        if (book == 0) {
            return Actions.addCraft(s, e.result);
        }
        if (book != 1 && book != 2) {
            return "Libro inv\u00e1lido.";
        }
        Entry c = Actions.clean(e, book);
        if (c.title.isBlank()) {
            return "Escribe un t\u00edtulo.";
        }
        List<Entry> l = BookData.server().list(book);
        int at = -1;
        for (int i = 0; i < l.size(); ++i) {
            if (!l.get((int)i).id.equals(c.id)) continue;
            at = i;
        }
        if (at >= 0) {
            c.time = l.get((int)at).time;
            l.set(at, c);
            Actions.changed(s);
            return null;
        }
        if (l.size() >= 60) {
            return "El libro est\u00e1 lleno.";
        }
        c.time = System.currentTimeMillis();
        l.add(c);
        if (book == 1) {
            Actions.announce(s, c, "[Aviso] ", 0xFFAA00);
        }
        Actions.changed(s);
        return null;
    }

    public static boolean add(MinecraftServer s, int book, Entry e) {
        return Actions.saveEntry(s, book, e) == null;
    }

    private static void announce(MinecraftServer s, Entry c, String prefix, int fallbackColor) {
        int accent = c.accent(fallbackColor);
        if (c.chat) {
            MutableComponent line = Component.literal((String)prefix).setStyle(Style.EMPTY.withColor(accent).withBold(Boolean.valueOf(true)));
            line.append((Component)TextFmt.parse(c.title));
            s.getPlayerList().broadcastSystemMessage((Component)line, false);
            if (!c.desc.isEmpty()) {
                s.getPlayerList().broadcastSystemMessage((Component)TextFmt.parse(c.desc).withStyle(ChatFormatting.GRAY), false);
            }
        }
        boolean silent = c.sound.equals("none");
        if (c.toast || !silent) {
            String body = c.base.equals("normal") || !c.desc.isEmpty() ? c.desc : "";
            Net.toastAll(s, new ToastPacket(c.title, body, c.icon, accent, c.sound, c.toast));
        }
    }

    public static boolean applyDifficulty(MinecraftServer s, int idx) {
        List<Entry> l = BookData.server().difficulties;
        if (idx < 0 || idx >= l.size()) {
            return false;
        }
        Entry d = l.get(idx);
        BookData.server().currentDifficulty = d.id;
        if (d.chat) {
            MutableComponent line = Component.literal((String)"[Dificultad] ").setStyle(Style.EMPTY.withColor(d.levelColor()).withBold(Boolean.valueOf(true)));
            line.append((Component)TextFmt.parse(d.title));
            line.append((Component)Component.literal((String)("  (" + d.levelLabel() + ")")).withStyle(ChatFormatting.GRAY));
            s.getPlayerList().broadcastSystemMessage((Component)line, false);
            if (!d.desc.isEmpty()) {
                s.getPlayerList().broadcastSystemMessage((Component)TextFmt.parse(d.desc).withStyle(ChatFormatting.GRAY), false);
            }
        }
        if (d.toast || !d.sound.equals("none")) {
            Net.toastAll(s, new ToastPacket(d.title, d.levelLabel() + (String)(d.desc.isEmpty() ? "" : " - " + d.desc), d.icon, d.accent(d.levelColor()), d.sound, d.toast));
        }
        Actions.changed(s);
        return true;
    }

    public static boolean resendNotice(MinecraftServer s, int idx) {
        List<Entry> l = BookData.server().notices;
        if (idx < 0 || idx >= l.size()) {
            return false;
        }
        Actions.announce(s, l.get(idx), "[Aviso] ", 0xFFAA00);
        return true;
    }

    public static boolean apply(MinecraftServer s, int book, int idx) {
        if (book == 2) {
            return Actions.applyDifficulty(s, idx);
        }
        if (book == 1) {
            return Actions.resendNotice(s, idx);
        }
        return false;
    }

    public static boolean remove(MinecraftServer s, int book, int idx) {
        if (book < 0 || book > 2) {
            return false;
        }
        List<Entry> l = BookData.server().list(book);
        if (idx < 0 || idx >= l.size()) {
            return false;
        }
        l.remove(idx);
        Actions.changed(s);
        return true;
    }

    public static String addCraft(MinecraftServer s, String text) {
        ResourceLocation rl = ResourceLocation.tryParse((String)Entry.idOf(text).toLowerCase(Locale.ROOT));
        if (rl == null || !ForgeRegistries.ITEMS.containsKey(rl)) {
            return "Ese item no existe.";
        }
        Item item = (Item)ForgeRegistries.ITEMS.getValue(rl);
        if (item == null || item == Items.AIR) {
            return "Ese item no existe.";
        }
        List<Entry> l = BookData.server().crafts;
        if (l.size() >= 60) {
            return "El libro de crafteos est\u00e1 lleno.";
        }
        Entry c = Actions.recipeEntry(s, item);
        if (c == null) {
            return "No hay receta de crafteo para ese item.";
        }
        l.add(c);
        Actions.changed(s);
        return null;
    }

    public static void seedCrafts(MinecraftServer s) {
        for (Item it : new Item[]{Items.CRAFTING_TABLE, Items.STICK}) {
            Entry c = Actions.recipeEntry(s, it);
            if (c == null) continue;
            BookData.server().crafts.add(c);
        }
    }

    private static Entry recipeEntry(MinecraftServer s, Item item) {
        for (CraftingRecipe r : s.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            ShapedRecipe sr;
            ItemStack out = r.getResultItem((RegistryAccess)s.registryAccess());
            if (out.isEmpty() || out.getItem() != item) continue;
            Entry c = new Entry();
            c.id = Entry.newId();
            c.desc = "Mesa de crafteo";
            c.result = Actions.key(item) + "*" + out.getCount();
            c.time = System.currentTimeMillis();
            String[] grid = new String[9];
            Arrays.fill(grid, "");
            NonNullList ings = r.getIngredients();
            if (r instanceof ShapedRecipe && (sr = (ShapedRecipe)r).getWidth() <= 3 && sr.getHeight() <= 3) {
                for (int y = 0; y < sr.getHeight(); ++y) {
                    for (int x = 0; x < sr.getWidth(); ++x) {
                        int k = y * sr.getWidth() + x;
                        if (k >= ings.size()) continue;
                        grid[y * 3 + x] = Actions.first((Ingredient)ings.get(k));
                    }
                }
            } else {
                for (int k = 0; k < Math.min(9, ings.size()); ++k) {
                    grid[k] = Actions.first((Ingredient)ings.get(k));
                }
            }
            c.grid = Arrays.asList(grid);
            c.fix();
            return c;
        }
        return null;
    }

    private static String first(Ingredient ing) {
        ItemStack[] items = ing.getItems();
        return items.length == 0 ? "" : Actions.key(items[0].getItem());
    }

    private static String key(Item item) {
        ResourceLocation k = ForgeRegistries.ITEMS.getKey(item);
        return k == null ? "" : k.toString();
    }

    private static List<String> cleanList(List<String> in, boolean entities, int max, int maxCount) {
        LinkedHashMap<String, Integer> merged = new LinkedHashMap<String, Integer>();
        if (in != null) {
            for (String raw : in) {
                String id = Entry.idOf(raw).toLowerCase(Locale.ROOT);
                ResourceLocation rl = ResourceLocation.tryParse((String)id);
                if (rl == null || (entities ? !ForgeRegistries.ENTITY_TYPES.containsKey(rl) : Actions.validItem(id).isEmpty())) continue;
                int n = Math.min(maxCount, Quest.countOf(raw));
                merged.merge(rl.toString(), n, (a, b) -> Math.min(maxCount, a + b));
            }
        }
        ArrayList<String> out = new ArrayList<String>();
        for (Map.Entry e : merged.entrySet()) {
            if (out.size() >= max) break;
            out.add((String)e.getKey() + "*" + String.valueOf(e.getValue()));
        }
        return out;
    }

    /** Limpia las recompensas conservando el NBT (items custom). */
    private static List<String> cleanRewards(List<String> in, int max, int maxCount) {
        LinkedHashMap<String, Object[]> merged = new LinkedHashMap<String, Object[]>();
        if (in != null) {
            for (String raw : in) {
                ItemSpec sp = ItemSpec.parse(raw);
                String id = Actions.validItem(sp.id);
                if (id.isEmpty()) continue;
                String nbt = "";
                if (sp.hasNbt()) {
                    nbt = ItemSpec.normalizeNbt(sp.nbt);
                    if (nbt == null) continue;
                }
                String key = id + nbt;
                Object[] cur = merged.get(key);
                int n = Math.min(maxCount, sp.count);
                if (cur == null) {
                    merged.put(key, new Object[]{id, nbt, n});
                } else {
                    cur[2] = Math.min(maxCount, (Integer) cur[2] + n);
                }
            }
        }
        ArrayList<String> out = new ArrayList<String>();
        for (Object[] e : merged.values()) {
            if (out.size() >= max) break;
            out.add(ItemSpec.encode((String) e[0], (String) e[1], (Integer) e[2]));
        }
        return out;
    }

    public static String saveQuest(MinecraftServer s, Quest in) {
        BookData d = BookData.server();
        Quest q = new Quest();
        String string = q.id = in.id == null || in.id.isBlank() ? Quest.newId() : Actions.clip(in.id, 24);
        if (d.chapter(in.chapter) != null) {
            q.chapter = in.chapter;
        } else if (!d.chapters.isEmpty()) {
            q.chapter = d.chapters.get((int)0).id;
        } else {
            return "Crea un cap\u00edtulo primero.";
        }
        q.title = Actions.clip(in.title, 80);
        if (q.title.isBlank()) {
            return "Escribe un t\u00edtulo para la misi\u00f3n.";
        }
        q.desc = Actions.clip(in.desc, 400);
        q.type = "obtain".equals(in.type) ? "obtain" : ("craft".equals(in.type) ? "craft" : "kill");
        q.icon = Actions.validItem(in.icon);
        q.targets = Actions.cleanList(in.targets, q.type.equals("kill"), 27, 100000);
        if (q.targets.isEmpty()) {
            return "Agrega al menos un objetivo v\u00e1lido.";
        }
        q.rewards = Actions.cleanRewards(in.rewards, 18, 2304);
        q.xp = Math.max(0, Math.min(1000000, in.xp));
        q.consume = in.consume && q.type.equals("obtain");
        q.hidden = in.hidden;
        q.parent = "";
        Quest p = d.quest(in.parent);
        if (p != null && !p.id.equals(q.id)) {
            boolean cycle = false;
            Quest walk = p;
            for (int guard = 0; walk != null && guard < 500; ++guard) {
                if (walk.id.equals(q.id)) {
                    cycle = true;
                    break;
                }
                walk = d.quest(walk.parent);
            }
            if (!cycle) {
                q.parent = p.id;
            }
        }
        q.fix();
        for (int i = 0; i < d.quests.size(); ++i) {
            if (!d.quests.get((int)i).id.equals(q.id)) continue;
            d.quests.set(i, q);
            Actions.changed(s);
            return null;
        }
        if (d.quests.size() >= 300) {
            return "Se alcanz\u00f3 el m\u00e1ximo de misiones.";
        }
        d.quests.add(q);
        Actions.changed(s);
        return null;
    }

    public static boolean deleteQuest(MinecraftServer s, String id) {
        BookData d = BookData.server();
        Quest q = d.quest(id);
        if (q == null) {
            return false;
        }
        d.quests.remove(q);
        for (Quest o : d.quests) {
            if (!q.id.equals(o.parent)) continue;
            o.parent = q.parent;
        }
        Actions.changed(s);
        return true;
    }

    public static String saveChapter(MinecraftServer s, Chapter in) {
        BookData d = BookData.server();
        Chapter c = new Chapter();
        c.id = in.id == null || in.id.isBlank() ? Chapter.newId() : Actions.clip(in.id, 24);
        c.name = Actions.clip(in.name, 40);
        if (c.name.isBlank()) {
            return "Escribe un nombre para el cap\u00edtulo.";
        }
        String ic = Actions.validItem(in.icon);
        c.icon = ic.isEmpty() ? "minecraft:book" : ic;
        String col = Actions.hex(in.color);
        c.color = col.isEmpty() ? "FFC66B" : col;
        c.fix();
        for (int i = 0; i < d.chapters.size(); ++i) {
            if (!d.chapters.get((int)i).id.equals(c.id)) continue;
            d.chapters.set(i, c);
            Actions.changed(s);
            return null;
        }
        if (d.chapters.size() >= 30) {
            return "Se alcanz\u00f3 el m\u00e1ximo de cap\u00edtulos.";
        }
        d.chapters.add(c);
        Actions.changed(s);
        return null;
    }

    public static boolean deleteChapter(MinecraftServer s, String id) {
        BookData d = BookData.server();
        Chapter c = d.chapter(id);
        if (c == null) {
            return false;
        }
        d.chapters.remove(c);
        d.quests.removeIf(q -> q.chapter.equals(id));
        for (Quest q2 : d.quests) {
            if (d.quest(q2.parent) != null) continue;
            q2.parent = "";
        }
        Actions.changed(s);
        return true;
    }
}

