/*
 * Decompiled with CFR 0.152.
 */
package com.libromx.data;

import com.libromx.data.BookData;
import com.libromx.data.Progress;
import com.libromx.data.Quest;

public enum QuestState {
    LOCKED,
    ACTIVE,
    READY,
    CLAIMED;


    public static boolean unlocked(Quest q, Progress p, BookData d) {
        if (q.parent == null || q.parent.isEmpty()) {
            return true;
        }
        Quest parent = d.quest(q.parent);
        if (parent == null) {
            return true;
        }
        return p.claimed.contains(q.parent);
    }

    public static QuestState of(Quest q, Progress p, BookData d) {
        if (p.claimed.contains(q.id)) {
            return CLAIMED;
        }
        if (!QuestState.unlocked(q, p, d)) {
            return LOCKED;
        }
        if (p.done.contains(q.id)) {
            return READY;
        }
        return ACTIVE;
    }

    public static int[] totals(Quest q, Progress p) {
        int[] c = p.peek(q);
        int have = 0;
        int need = 0;
        for (int i = 0; i < q.targets.size(); ++i) {
            int n = q.need(i);
            need += n;
            have += Math.min(n, c[i]);
        }
        return new int[]{have, need};
    }
}

