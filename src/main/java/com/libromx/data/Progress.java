/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 */
package com.libromx.data;

import com.google.gson.Gson;
import com.libromx.data.Quest;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public class Progress {
    private static final Gson GSON = new Gson();
    public Map<String, int[]> counts = new HashMap<String, int[]>();
    public Set<String> done = new LinkedHashSet<String>();
    public Set<String> claimed = new LinkedHashSet<String>();

    public int[] counts(Quest q) {
        int[] c = this.counts.get(q.id);
        int n = q.targets.size();
        if (c == null || c.length != n) {
            int[] nc = new int[n];
            if (c != null) {
                System.arraycopy(c, 0, nc, 0, Math.min(c.length, n));
            }
            this.counts.put(q.id, nc);
            c = nc;
        }
        return c;
    }

    public int[] peek(Quest q) {
        int[] c = this.counts.get(q.id);
        int n = q.targets.size();
        if (c != null && c.length == n) {
            return c;
        }
        int[] nc = new int[n];
        if (c != null) {
            System.arraycopy(c, 0, nc, 0, Math.min(c.length, n));
        }
        return nc;
    }

    public void fixNulls() {
        if (this.counts == null) {
            this.counts = new HashMap<String, int[]>();
        }
        if (this.done == null) {
            this.done = new LinkedHashSet<String>();
        }
        if (this.claimed == null) {
            this.claimed = new LinkedHashSet<String>();
        }
    }

    public String toJson() {
        return GSON.toJson((Object)this);
    }

    public static Progress fromJson(String json) {
        try {
            Progress p = (Progress)GSON.fromJson(json, Progress.class);
            if (p == null) {
                p = new Progress();
            }
            p.fixNulls();
            return p;
        }
        catch (Exception e) {
            return new Progress();
        }
    }
}

