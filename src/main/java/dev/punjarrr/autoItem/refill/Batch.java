package dev.punjarrr.autoItem.refill;

import java.util.List;
import java.util.TreeMap;

/**
 * The checks recorded for one player during one tick, at most one per slot. Iteration order is by slot,
 * so the main hand (0–8) comes before the offhand (40). Only touched by the player's owning thread.
 */
public final class Batch {

    private final TreeMap<Integer, Check> bySlot = new TreeMap<>();

    /**
     * Same item as the check already pending for that slot: merge (SPEC §3 step 4). A different item: the slot
     * changed in between (an armor-stand swap, another plugin), so the later check replaces the earlier one;
     * the item used last is the one to refill.
     *
     * <p>A tool is the same item across its damage: one use can be recorded at several damage values (a
     * flint and steel is recorded on the right-click, at its break with maximum damage, and again in the
     * BlockPlaceEvent for the fire, where Paper briefly restores the pre-use copy). Those records merge, so the
     * tool break isn't replaced by the later record.
     *
     * <p>One exception keeps the earlier check: a right-click catch-all record of one of the earlier check's
     * allowed remainders (what eating, drinking or emptying a bucket leaves behind, or the filled item after
     * filling a bucket or bottle). That is the player still holding right-click: the client uses the bowl,
     * bottle or bucket in the same tick, and that record must not hide the use that emptied the slot. The
     * planner re-verifies the slot either way. If that same-tick click fills the container again (a bottle
     * aimed at water), the slot holds neither the snapshot nor a remainder, so nothing is refilled or moved.
     */
    public void add(Check check) {
        bySlot.merge(check.slot(), check, Batch::combine);
    }

    private static Check combine(Check earlier, Check later) {
        if (sameItem(earlier.snapshot(), later.snapshot())) {
            return earlier.merge(later);
        }
        if (later.isCatchAllOnly() && earlier.allowedRemainders().contains(later.snapshot().material())) {
            return earlier;
        }
        return later;
    }

    private static boolean sameItem(ItemView a, ItemView b) {
        // Damage is the only difference allowed: another tool of the same type (other name or enchantments)
        // swapped into the slot is a different item, so tool-break matching never runs against the wrong one.
        return a.isSimilar(b) || (a.maxDurability() > 0 && a.sameIgnoringWear(b) && a.sameCustomName(b)
                && a.sameEnchantments(b));
    }

    /** Forgets the check for one slot, if any. */
    public void remove(int slot) {
        bySlot.remove(slot);
    }

    /** Forgets every check. */
    public void clear() {
        bySlot.clear();
    }

    public List<Check> checks() {
        return List.copyOf(bySlot.values());
    }

    public boolean isEmpty() {
        return bySlot.isEmpty();
    }
}
