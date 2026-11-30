package com.libromx.client;

import com.libromx.data.Quest;
import com.libromx.util.ItemSpec;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.ForgeRegistries;

/** Iconos y nombres. Los ItemStack de cantidad 1 se cachean (no se crean por frame). */
public final class Icons {
    private static final Map<String, ItemStack> STACKS = new HashMap<String, ItemStack>();
    private static final Map<String, ItemStack> SPECS = new HashMap<String, ItemStack>();
    private static final Map<String, ItemStack> EGGS = new HashMap<String, ItemStack>();
    private static final int CACHE_MAX = 1024;

    private Icons() {
    }

    /** Vacia las caches (al recibir datos nuevos del servidor). */
    public static void clearCache() {
        STACKS.clear();
        SPECS.clear();
        EGGS.clear();
    }

    public static ItemStack stack(String id, int count) {
        if (id == null || id.isBlank()) {
            return null;
        }
        int n = Math.max(1, Math.min(count, 64));
        if (n == 1) {
            ItemStack c = STACKS.get(id);
            if (c != null) {
                return c;
            }
        }
        ResourceLocation rl = ResourceLocation.tryParse(id.trim().toLowerCase(Locale.ROOT));
        Item it = rl == null ? null : ForgeRegistries.ITEMS.getValue(rl);
        ItemStack st = it == null || it == Items.AIR ? new ItemStack((ItemLike) Items.BARRIER) : new ItemStack((ItemLike) it, n);
        if (n == 1) {
            if (STACKS.size() > CACHE_MAX) {
                STACKS.clear();
            }
            STACKS.put(id, st);
        }
        return st;
    }

    /** Stack de una entrada completa "id{nbt}*n": conserva el NBT (nombre, lore, modelo custom...). */
    public static ItemStack spec(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        ItemStack c = SPECS.get(raw);
        if (c != null) {
            return c;
        }
        ItemSpec sp = ItemSpec.parse(raw);
        ItemStack st = sp.toStack();
        if (st.isEmpty()) {
            st = new ItemStack((ItemLike) Items.BARRIER);
        }
        if (SPECS.size() > CACHE_MAX) {
            SPECS.clear();
        }
        SPECS.put(raw, st);
        return st;
    }

    public static EntityType<?> entity(String id) {
        ResourceLocation rl = id == null ? null : ResourceLocation.tryParse(id.trim().toLowerCase(Locale.ROOT));
        return rl != null && ForgeRegistries.ENTITY_TYPES.containsKey(rl) ? (EntityType) ForgeRegistries.ENTITY_TYPES.getValue(rl) : null;
    }

    public static ItemStack egg(String entityId) {
        ItemStack c = EGGS.get(entityId);
        if (c != null) {
            return c;
        }
        EntityType<?> t = Icons.entity(entityId);
        SpawnEggItem egg = t == null ? null : SpawnEggItem.byId(t);
        ItemStack st = egg == null ? new ItemStack((ItemLike) Items.EGG) : new ItemStack((ItemLike) egg);
        if (entityId != null) {
            if (EGGS.size() > CACHE_MAX) {
                EGGS.clear();
            }
            EGGS.put(entityId, st);
        }
        return st;
    }

    public static ItemStack target(String type, String id) {
        return "kill".equals(type) ? Icons.egg(id) : Icons.stack(id, 1);
    }

    public static Component targetName(String type, String id) {
        if ("kill".equals(type)) {
            EntityType<?> t = Icons.entity(id);
            return t == null ? Component.literal((String) id) : t.getDescription();
        }
        ItemStack s = Icons.stack(id, 1);
        return s == null ? Component.literal((String) id) : s.getHoverName();
    }

    public static ItemStack quest(Quest q) {
        String ic = q.icon;
        if (ic != null && !ic.isBlank()) {
            return Icons.stack(ic, 1);
        }
        if (!q.targets.isEmpty()) {
            return Icons.target(q.type, q.targetId(0));
        }
        return new ItemStack((ItemLike) Items.BOOK);
    }

    public static List<String> listItems() {
        ArrayList<String> r = new ArrayList<String>();
        for (ResourceLocation k : ForgeRegistries.ITEMS.getKeys()) {
            Item it = ForgeRegistries.ITEMS.getValue(k);
            if (it == null || it == Items.AIR) continue;
            r.add(k.toString());
        }
        r.sort(String::compareTo);
        return r;
    }

    /**
     * Mobs de TODOS los mods. Con all=false: entidades que no son MISC (monstruos, criaturas, jefes de mods)
     * o que tienen huevo de aparicion. Con all=true: cualquier entidad registrada (menos el jugador).
     */
    public static List<String> listMobs(boolean all) {
        ArrayList<String> r = new ArrayList<String>();
        for (ResourceLocation k : ForgeRegistries.ENTITY_TYPES.getKeys()) {
            EntityType<?> t = ForgeRegistries.ENTITY_TYPES.getValue(k);
            if (t == null || t == EntityType.PLAYER) continue;
            if (!all) {
                boolean extra = t == EntityType.ENDER_DRAGON || t == EntityType.WITHER || t == EntityType.GIANT || t == EntityType.ILLUSIONER;
                if (!extra && t.getCategory() == MobCategory.MISC && SpawnEggItem.byId(t) == null) continue;
            }
            r.add(k.toString());
        }
        r.sort(String::compareTo);
        return r;
    }
}
