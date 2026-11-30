/*
 * Decompiled with CFR 0.152.
 */
package com.libromx.util;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class Json {
    private Json() {
    }

    public static void writeAtomic(Path target, String text) throws IOException {
        Path tmp = target.resolveSibling(String.valueOf(target.getFileName()) + ".tmp");
        Files.writeString(tmp, (CharSequence)text, new OpenOption[0]);
        try {
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        }
        catch (AtomicMoveNotSupportedException e) {
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}

