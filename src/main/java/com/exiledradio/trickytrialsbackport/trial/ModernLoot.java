package com.exiledradio.trickytrialsbackport.trial;

import com.exiledradio.backportcore.smithing.ArmorTrims;
import com.exiledradio.trickytrialsbackport.TrickyTrialsBackport;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldServer;
import javax.annotation.Nullable;
import java.util.List;
import java.util.Random;

/**
 * 1.21's own loot tables (as 1.21.11 ships them), for what trial spawners eject, what vaults give and what
 * ominous trial mobs wear. Backport Core's data pack loot reader rolls them: a data pack's table of the same
 * id comes first, then this mod's copy (see {@link TrialData}), then 1.12.2's own table of that name, so a
 * config may point at any loot table of the game. Ids are looked up when the table is rolled; an entry whose
 * item this game doesn't have is left out of its pool.
 *
 * <p>The functions only this mod reads: {@code set_ominous_bottle_amplifier}, {@code set_components} for
 * {@code minecraft:trim} (the ominous trial gear's, through Core's {@code ArmorTrims}: the pattern and material by
 * path, ours first, and no trim while either is not registered) and 1.12.2's {@code set_data}.
 */
public final class ModernLoot {

    private ModernLoot() {
    }

    /** Hands this mod's tables and functions to Core's reader. In preInit. */
    public static void preInit() {
        com.exiledradio.backportcore.loot.ModernLoot.registerTableSource(new com.exiledradio.backportcore.loot.ModernLoot.TableSource() {
            @Override
            public JsonElement table(String id) {
                return TrialData.read("loot_table", id);
            }
        });
        com.exiledradio.backportcore.loot.ModernLoot.registerFunction("set_ominous_bottle_amplifier", new com.exiledradio.backportcore.loot.ModernLoot.Function() {
            @Override
            public ItemStack apply(JsonObject fn, ItemStack stack, com.exiledradio.backportcore.loot.ModernLoot.Context ctx) {
                stack.setItemDamage(MathHelper.clamp(com.exiledradio.backportcore.loot.ModernLoot.intOf(fn.get("amplifier"), ctx, 0), 0, 4));
                return stack;
            }
        });
        com.exiledradio.backportcore.loot.ModernLoot.registerFunction("set_components", new com.exiledradio.backportcore.loot.ModernLoot.Function() {
            @Override
            public ItemStack apply(JsonObject fn, ItemStack stack, com.exiledradio.backportcore.loot.ModernLoot.Context ctx) {
                return withTrim(stack, fn);
            }
        });
        com.exiledradio.backportcore.loot.ModernLoot.registerFunction("set_data", new com.exiledradio.backportcore.loot.ModernLoot.Function() {
            @Override
            public ItemStack apply(JsonObject fn, ItemStack stack, com.exiledradio.backportcore.loot.ModernLoot.Context ctx) {
                // 1.12.2's own: the item's metadata (a modded item's variant, a dye's color).
                stack.setItemDamage(Math.max(0, com.exiledradio.backportcore.loot.ModernLoot.intOf(fn.get("data"), ctx, 0)));
                return stack;
            }
        });
    }

    /** @return the items of a roll, split into stacks no bigger than each item allows */
    public static List<ItemStack> roll(WorldServer world, String table, Random random, float luck) {
        return com.exiledradio.backportcore.loot.ModernLoot.roll(world, table, random, luck);
    }

    private static ItemStack withTrim(ItemStack stack, JsonObject fn) {
        if (!fn.has("components") || !fn.getAsJsonObject("components").has("minecraft:trim")) {
            return stack;
        }
        JsonObject trim = fn.getAsJsonObject("components").getAsJsonObject("minecraft:trim");
        ArmorTrims.Pattern pattern = trimPart(ArmorTrims.patterns(), string(trim, "pattern", ""));
        ArmorTrims.Material material = trimPart(ArmorTrims.materials(), string(trim, "material", ""));
        if (pattern == null || material == null || !ArmorTrims.isTrimmable(stack)) {
            return stack;
        }
        ItemStack trimmed = ArmorTrims.apply(stack, pattern, material);
        trimmed.setCount(stack.getCount());
        return trimmed;
    }

    /** @return the registered pattern or material whose id path is the vanilla id's, ours first */
    @Nullable
    public static <T> T trimPart(java.util.Collection<T> parts, String vanillaId) {
        String path = vanillaId.substring(vanillaId.indexOf(':') + 1);
        T found = null;
        for (T part : parts) {
            ResourceLocation id = part instanceof ArmorTrims.Pattern ? ((ArmorTrims.Pattern) part).id : ((ArmorTrims.Material) part).id;
            if (path.equals(id.getPath()) && (found == null || TrickyTrialsBackport.MOD_ID.equals(id.getNamespace()))) {
                found = part;
            }
        }
        return found;
    }

    static String string(JsonObject o, String key, String fallback) {
        return com.exiledradio.backportcore.loot.ModernLoot.string(o, key, fallback);
    }
}
