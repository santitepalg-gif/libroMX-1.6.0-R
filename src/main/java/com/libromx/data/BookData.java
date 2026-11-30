/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.world.level.storage.LevelResource
 */
package com.libromx.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.libromx.LibroMX;
import com.libromx.data.Chapter;
import com.libromx.data.Entry;
import com.libromx.data.Quest;
import com.libromx.server.Actions;
import com.libromx.util.Json;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

public class BookData {
    public static final int CRAFTS = 0;
    public static final int NOTICES = 1;
    public static final int DIFFICULTY = 2;
    public static final int QUESTS = 3;
    public static final int MAX_PER_BOOK = 60;
    public static final int MAX_CHAPTERS = 30;
    public static final int MAX_QUESTS = 300;
    public static final Gson FILE_GSON = new GsonBuilder().setPrettyPrinting().create();
    public static final Gson NET_GSON = new Gson();
    public List<Entry> crafts = new ArrayList<Entry>();
    public List<Entry> notices = new ArrayList<Entry>();
    public List<Entry> difficulties = new ArrayList<Entry>();
    public List<Chapter> chapters = new ArrayList<Chapter>();
    public List<Quest> quests = new ArrayList<Quest>();
    public String currentDifficulty = "";
    public boolean questsSeeded = false;
    private static BookData server = new BookData();

    public static BookData server() {
        return server;
    }

    public List<Entry> list(int book) {
        return book == 0 ? this.crafts : (book == 1 ? this.notices : this.difficulties);
    }

    public Quest quest(String id) {
        if (id == null) {
            return null;
        }
        for (Quest q : this.quests) {
            if (!q.id.equals(id)) continue;
            return q;
        }
        return null;
    }

    public Chapter chapter(String id) {
        if (id == null) {
            return null;
        }
        for (Chapter c : this.chapters) {
            if (!c.id.equals(id)) continue;
            return c;
        }
        return null;
    }

    public List<Quest> inChapter(String chapterId) {
        ArrayList<Quest> r = new ArrayList<Quest>();
        for (Quest q : this.quests) {
            if (!q.chapter.equals(chapterId)) continue;
            r.add(q);
        }
        return r;
    }

    public String toJson() {
        return NET_GSON.toJson((Object)this);
    }

    public static BookData fromJson(String json) {
        try {
            BookData d = (BookData)NET_GSON.fromJson(json, BookData.class);
            if (d == null) {
                d = new BookData();
            }
            d.fixNulls();
            return d;
        }
        catch (Exception e) {
            return new BookData();
        }
    }

    private void fixNulls() {
        if (this.crafts == null) {
            this.crafts = new ArrayList<Entry>();
        }
        if (this.notices == null) {
            this.notices = new ArrayList<Entry>();
        }
        if (this.difficulties == null) {
            this.difficulties = new ArrayList<Entry>();
        }
        if (this.chapters == null) {
            this.chapters = new ArrayList<Chapter>();
        }
        if (this.quests == null) {
            this.quests = new ArrayList<Quest>();
        }
        if (this.currentDifficulty == null) {
            this.currentDifficulty = "";
        }
        for (int b = 0; b < 3; ++b) {
            this.list(b).removeIf(ex -> ex == null);
            for (Entry e : this.list(b)) {
                e.fix();
            }
        }
        this.chapters.removeIf(c -> c == null);
        this.quests.removeIf(q -> q == null);
        for (Chapter c2 : this.chapters) {
            c2.fix();
        }
        for (Quest q2 : this.quests) {
            q2.fix();
        }
    }

    public static Path path(MinecraftServer s) {
        return s.getWorldPath(LevelResource.ROOT).resolve("libromx.json");
    }

    public static void load(MinecraftServer s) {
        Path p = BookData.path(s);
        try {
            if (Files.exists(p, new LinkOption[0])) {
                server = BookData.fromJson(Files.readString(p));
                if (!BookData.server.questsSeeded && BookData.server.chapters.isEmpty() && BookData.server.quests.isEmpty()) {
                    BookData.seedQuests(server);
                    BookData.save(s);
                }
            } else {
                server = BookData.defaults(s);
                BookData.save(s);
            }
        }
        catch (Exception e) {
            LibroMX.LOGGER.error("No se pudo leer libromx.json", (Throwable)e);
            server = BookData.defaults(s);
        }
    }

    public static void save(MinecraftServer s) {
        try {
            Json.writeAtomic(BookData.path(s), FILE_GSON.toJson((Object)server));
        }
        catch (Exception e) {
            LibroMX.LOGGER.error("No se pudo guardar libromx.json", (Throwable)e);
        }
    }

    private static BookData defaults(MinecraftServer s) {
        BookData d = new BookData();
        Entry n1 = new Entry();
        n1.title = "&b&lBienvenido, raza!";
        n1.desc = "Abre los libros con la tecla G. Ah\u00ed est\u00e1n las misiones. :estrella:";
        n1.icon = "minecraft:bell";
        n1.color = "55FFFF";
        Entry n2 = new Entry();
        n2.title = "&e&lLoter\u00eda esta noche";
        n2.desc = "A las 8 pm en la plaza. &dHabr\u00e1 premios :chile:";
        n2.icon = "minecraft:cake";
        n2.color = "FFD34E";
        n2.sound = "pling";
        Entry easy = new Entry();
        easy.title = "&aF\u00e1cil: Domingo en Coyoac\u00e1n";
        easy.desc = "Mobs tranquilos y comida de sobra.";
        easy.base = "easy";
        easy.icon = "minecraft:wheat";
        Entry normal = new Entry();
        normal.title = "&6Normal: Tianguis con prisa";
        normal.desc = "El reto de siempre.";
        normal.base = "normal";
        normal.icon = "minecraft:iron_sword";
        Entry hard = new Entry();
        hard.title = "&c&lPesadilla: Noche de Chupacabras";
        hard.desc = "Mobs m\u00e1s fuertes. :calavera:";
        hard.base = "hard";
        hard.icon = "minecraft:skeleton_skull";
        for (Entry e : new Entry[]{n1, n2, easy, normal, hard}) {
            e.fix();
            e.time = System.currentTimeMillis();
        }
        d.notices.add(n1);
        d.notices.add(n2);
        d.difficulties.add(easy);
        d.difficulties.add(normal);
        d.difficulties.add(hard);
        d.currentDifficulty = normal.id;
        server = d;
        Actions.seedCrafts(s);
        BookData.seedQuests(d);
        return d;
    }

    public static void seedQuests(BookData d) {
        Chapter c = new Chapter();
        c.name = "&eIntroducci\u00f3n";
        c.icon = "minecraft:book";
        c.color = "FFC66B";
        c.fix();
        d.chapters.add(c);
        Quest a = BookData.quest(c, "&aPrimeros pasos", "Junta madera para empezar tu aventura. &7(Obtener)", "obtain", "minecraft:oak_log*8", "minecraft:bread*5", 10, "");
        Quest b = BookData.quest(c, "&6Mesa de trabajo", "Craftea una mesa de crafteo.", "craft", "minecraft:crafting_table*1", "minecraft:torch*16", 15, a.id);
        Quest k = BookData.quest(c, "&cCazador de zombis", "Elimina zombis que salgan de noche. :calavera:", "kill", "minecraft:zombie*5", "minecraft:iron_ingot*3", 30, b.id);
        Quest m = BookData.quest(c, "&dMicho de la raza", "Craftea una cama para saltarte la noche.", "craft", "minecraft:white_bed*1", "minecraft:cake*1", 20, b.id);
        k.icon = "minecraft:iron_sword";
        d.quests.add(a);
        d.quests.add(b);
        d.quests.add(k);
        d.quests.add(m);
        d.questsSeeded = true;
    }

    private static Quest quest(Chapter c, String title, String desc, String type, String target, String reward, int xp, String parent) {
        Quest q = new Quest();
        q.chapter = c.id;
        q.title = title;
        q.desc = desc;
        q.type = type;
        q.targets.add(target);
        q.rewards.add(reward);
        q.xp = xp;
        q.parent = parent;
        q.fix();
        return q;
    }
}

