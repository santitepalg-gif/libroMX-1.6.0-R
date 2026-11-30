/*
 * Decompiled with CFR 0.152.
 */
package com.libromx.util;

import com.libromx.data.Quest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class QuestLayout {
    private QuestLayout() {
    }

    public static Map<String, float[]> compute(List<Quest> qs) {
        LinkedHashMap<String, Quest> byId = new LinkedHashMap<String, Quest>();
        for (Quest q : qs) {
            byId.put(q.id, q);
        }
        HashMap<String, List<Quest>> kids = new HashMap<String, List<Quest>>();
        ArrayList<Quest> roots = new ArrayList<Quest>();
        for (Quest q : qs) {
            if (!q.parent.isEmpty() && byId.containsKey(q.parent) && !q.parent.equals(q.id)) {
                kids.computeIfAbsent(q.parent, k -> new ArrayList()).add(q);
                continue;
            }
            roots.add(q);
        }
        HashMap<String, float[]> pos = new HashMap<String, float[]>();
        float[] nextX = new float[]{0.0f};
        HashSet<String> seen = new HashSet<String>();
        for (Quest r : roots) {
            QuestLayout.place(r, 0, kids, pos, nextX, seen);
        }
        for (Quest q : qs) {
            if (seen.contains(q.id)) continue;
            QuestLayout.place(q, 0, kids, pos, nextX, seen);
        }
        return pos;
    }

    private static void place(Quest q, int depth, Map<String, List<Quest>> kids, Map<String, float[]> pos, float[] nextX, Set<String> seen) {
        float f;
        if (!seen.add(q.id)) {
            return;
        }
        List<Quest> ch = kids.getOrDefault(q.id, List.<Quest>of());
        float first = 0.0f;
        float last = 0.0f;
        boolean any = false;
        for (Quest c : ch) {
            QuestLayout.place(c, depth + 1, kids, pos, nextX, seen);
            float[] p = pos.get(c.id);
            if (p == null) continue;
            if (!any) {
                first = p[0];
                any = true;
            }
            last = p[0];
        }
        if (any) {
            f = (first + last) / 2.0f;
        } else {
            float f2 = nextX[0];
            f = f2;
            nextX[0] = f2 + 1.0f;
        }
        float x = f;
        pos.put(q.id, new float[]{x, depth});
    }
}

