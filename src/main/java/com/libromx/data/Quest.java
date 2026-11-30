/*
 * Decompiled with CFR 0.152.
 */
package com.libromx.data;

import com.libromx.data.Entry;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Quest {
    public static final String KILL = "kill";
    public static final String OBTAIN = "obtain";
    public static final String CRAFT = "craft";
    public static final int MAX_TARGETS = 27;
    public static final int MAX_REWARDS = 18;
    public static final int MAX_COUNT = 100000;
    public String id = "";
    public String chapter = "";
    public String title = "";
    public String desc = "";
    public String icon = "";
    public String type = "kill";
    public List<String> targets = new ArrayList<String>();
    public List<String> rewards = new ArrayList<String>();
    public int xp = 0;
    public boolean consume = false;
    public String parent = "";
    public boolean hidden = false;

    public static String newId() {
        return "q" + UUID.randomUUID().toString().substring(0, 7);
    }

    public void fix() {
        if (this.id == null || this.id.isBlank()) {
            this.id = Quest.newId();
        }
        if (this.chapter == null) {
            this.chapter = "";
        }
        if (this.title == null) {
            this.title = "";
        }
        if (this.desc == null) {
            this.desc = "";
        }
        if (this.icon == null) {
            this.icon = "";
        }
        if (this.type == null || !this.type.equals(KILL) && !this.type.equals(OBTAIN) && !this.type.equals(CRAFT)) {
            this.type = KILL;
        }
        if (this.targets == null) {
            this.targets = new ArrayList<String>();
        }
        if (this.rewards == null) {
            this.rewards = new ArrayList<String>();
        }
        if (this.parent == null) {
            this.parent = "";
        }
        this.targets.removeIf(s -> s == null || s.isBlank());
        this.rewards.removeIf(s -> s == null || s.isBlank());
        if (this.xp < 0) {
            this.xp = 0;
        }
    }

    public static int countOf(String s) {
        return com.libromx.util.ItemSpec.parse(s).count;
    }

    public int need(int i) {
        return Quest.countOf(this.targets.get(i));
    }

    public String targetId(int i) {
        return Entry.idOf(this.targets.get(i));
    }

    public String iconId() {
        if (this.icon != null && !this.icon.isBlank()) {
            return this.icon;
        }
        if (!this.targets.isEmpty() && !this.type.equals(KILL)) {
            return this.targetId(0);
        }
        return "";
    }
}

