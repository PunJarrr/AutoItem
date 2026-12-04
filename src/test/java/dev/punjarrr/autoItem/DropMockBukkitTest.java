package dev.punjarrr.autoItem;

import com.destroystokyo.paper.event.player.PlayerRecipeBookClickEvent;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Item;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The {@code drop} trigger (SPEC §4.1, K9). As on Paper, the drop event fires after vanilla took the item out of
 * the held slot, so each test empties (or shrinks) the slot first, then calls the event with the dropped stack.
 */
class DropMockBukkitTest {

    private ServerMock server;
    private AutoItem plugin;
    private PlayerMock player;
    private PlayerInventory inventory;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        plugin = AutoItemForTests.load();
        player = server.addPlayer();
        player.setGameMode(GameMode.SURVIVAL);
        player.setTicksLived(100);
        inventory = player.getInventory();
        inventory.clear();
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private void call(Event event) {
        server.getPluginManager().callEvent(event);
    }

    private void tick() {
        server.getScheduler().performOneTick();
        player.setTicksLived(player.getTicksLived() + 1);
    }

    private void enableDrop() throws IOException {
        String yaml;
        try (InputStream in = getClass().getResourceAsStream("/config.yml")) {
            yaml = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        String from = "  drop: false";
        assertTrue(yaml.contains(from), "config.yml contains " + from);
        Files.writeString(plugin.getDataFolder().toPath().resolve("config.yml"), yaml.replace(from, "  drop: true"));
        server.dispatchCommand(server.getConsoleSender(), "autoitem reload");
    }

    /** Vanilla Q / Ctrl+Q: take {@code amount} out of the held slot, spawn it, then fire the event. */
    private PlayerDropItemEvent dropFromHand(int amount) {
        ItemStack held = inventory.getItem(0);
        ItemStack thrown = held.clone();
        thrown.setAmount(amount);
        held.setAmount(held.getAmount() - amount);
        inventory.setItem(0, held.getAmount() == 0 ? null : held);
        Item entity = player.getWorld().dropItem(player.getLocation(), thrown);
        PlayerDropItemEvent event = new PlayerDropItemEvent(player, entity);
        call(event);
        return event;
    }

    private Map<Material, Integer> totals() {
        Map<Material, Integer> totals = new HashMap<>();
        for (ItemStack stack : inventory.getContents()) {
            if (stack != null && !stack.isEmpty()) {
                totals.merge(stack.getType(), stack.getAmount(), Integer::sum);
            }
        }
        return totals;
    }

    private static void assertStack(Material material, int amount, ItemStack actual) {
        assertTrue(actual != null && !actual.isEmpty(), () -> "expected " + amount + " " + material + ", was empty");
        assertEquals(material, actual.getType());
        assertEquals(amount, actual.getAmount());
    }

    private static void assertEmpty(ItemStack actual) {
        assertTrue(actual == null || actual.isEmpty(), () -> "expected empty, was " + actual);
    }

    @Test
    void droppingTheLastItemIsOffByDefault() {
        inventory.setItem(0, new ItemStack(Material.COBBLESTONE, 1));
        inventory.setItem(20, new ItemStack(Material.COBBLESTONE, 64));
        dropFromHand(1);
        tick();

        assertEmpty(inventory.getItem(0));
        assertStack(Material.COBBLESTONE, 64, inventory.getItem(20));
    }

    @Test
    void qOfTheLastItemRefillsWhenOn() throws IOException {
        enableDrop();
        inventory.setItem(0, new ItemStack(Material.COBBLESTONE, 1));
        inventory.setItem(20, new ItemStack(Material.COBBLESTONE, 64));
        dropFromHand(1);
        Map<Material, Integer> before = totals();
        tick();

        assertStack(Material.COBBLESTONE, 64, inventory.getItem(0));
        assertEmpty(inventory.getItem(20));
        assertEquals(before, totals());
    }

    @Test
    void ctrlQOfTheWholeStackRefillsWhenOn() throws IOException {
        enableDrop();
        inventory.setItem(0, new ItemStack(Material.TORCH, 40));
        inventory.setItem(20, new ItemStack(Material.TORCH, 64));
        dropFromHand(40);
        tick();

        assertStack(Material.TORCH, 64, inventory.getItem(0));
        assertEmpty(inventory.getItem(20));
    }

    @Test
    void qOfOneFromAStackNeverRefills() throws IOException {
        enableDrop();
        inventory.setItem(0, new ItemStack(Material.COBBLESTONE, 10));
        inventory.setItem(20, new ItemStack(Material.COBBLESTONE, 64));
        dropFromHand(1);
        tick();

        assertStack(Material.COBBLESTONE, 9, inventory.getItem(0));
        assertStack(Material.COBBLESTONE, 64, inventory.getItem(20));
    }

    @Test
    void onlyAnIdenticalItemRefillsAfterADrop() throws IOException {
        enableDrop();
        ItemStack named = new ItemStack(Material.DIAMOND, 1);
        named.editMeta(meta -> meta.setDisplayName("Gem"));
        inventory.setItem(0, named);
        inventory.setItem(20, new ItemStack(Material.DIAMOND, 5));
        dropFromHand(1);
        tick();

        assertEmpty(inventory.getItem(0));
        assertStack(Material.DIAMOND, 5, inventory.getItem(20));
    }

    @Test
    void aCancelledDropRecordsNothing() throws IOException {
        enableDrop();
        inventory.setItem(0, new ItemStack(Material.COBBLESTONE, 1));
        inventory.setItem(20, new ItemStack(Material.COBBLESTONE, 64));
        Item entity = player.getWorld().dropItem(player.getLocation(), new ItemStack(Material.COBBLESTONE, 1));
        inventory.setItem(0, null);
        PlayerDropItemEvent event = new PlayerDropItemEvent(player, entity);
        event.setCancelled(true);
        call(event);
        inventory.setItem(0, new ItemStack(Material.COBBLESTONE, 1)); // Paper puts it back
        entity.remove();
        tick();

        assertStack(Material.COBBLESTONE, 1, inventory.getItem(0));
        assertStack(Material.COBBLESTONE, 64, inventory.getItem(20));
    }

    @Test
    void aDropInTheSameTickAsAnInventoryActionNeverRefills() throws IOException {
        // Dropping from the inventory screen (or the cursor) fires the drop event right after its click.
        // Clicks can't be built in MockBukkit; the recipe book is the same kind of inventory action.
        enableDrop();
        inventory.setItem(0, new ItemStack(Material.DIAMOND, 1));
        inventory.setItem(20, new ItemStack(Material.DIAMOND, 5));
        call(new PlayerRecipeBookClickEvent(player, NamespacedKey.minecraft("diamond_block"), false));
        dropFromHand(1);
        tick();

        assertEmpty(inventory.getItem(0));
        assertStack(Material.DIAMOND, 5, inventory.getItem(20));
    }

    @Test
    void aDropInALaterTickThanAnInventoryActionRefills() throws IOException {
        enableDrop();
        inventory.setItem(0, new ItemStack(Material.DIAMOND, 1));
        inventory.setItem(20, new ItemStack(Material.DIAMOND, 5));
        call(new PlayerRecipeBookClickEvent(player, NamespacedKey.minecraft("diamond_block"), false));
        tick();
        dropFromHand(1);
        tick();

        assertStack(Material.DIAMOND, 5, inventory.getItem(0));
        assertEmpty(inventory.getItem(20));
    }

    @Test
    void rightClickThenDropRefillsOnlyWhenDropIsOn() throws IOException {
        // Off: the drop switch also stops the right-click catch-all for the same item (the old discard).
        inventory.setItem(0, new ItemStack(Material.DIAMOND, 1));
        inventory.setItem(20, new ItemStack(Material.DIAMOND, 5));
        call(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR, inventory.getItem(0), null, null,
                EquipmentSlot.HAND));
        dropFromHand(1);
        tick();
        assertEmpty(inventory.getItem(0));
        assertStack(Material.DIAMOND, 5, inventory.getItem(20));

        enableDrop();
        inventory.setItem(0, new ItemStack(Material.DIAMOND, 1));
        call(new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR, inventory.getItem(0), null, null,
                EquipmentSlot.HAND));
        dropFromHand(1);
        tick();
        assertStack(Material.DIAMOND, 5, inventory.getItem(0));
    }

    @Test
    void droppingTheLastToolNeverRefills() throws IOException {
        // Damageable items only refill through tool-break.
        enableDrop();
        inventory.setItem(0, new ItemStack(Material.IRON_SWORD));
        inventory.setItem(20, new ItemStack(Material.IRON_SWORD));
        dropFromHand(1);
        tick();

        assertEmpty(inventory.getItem(0));
        assertStack(Material.IRON_SWORD, 1, inventory.getItem(20));
    }

    @Test
    void creativeDropsNeverRefill() throws IOException {
        enableDrop();
        player.setGameMode(GameMode.CREATIVE);
        inventory.setItem(0, new ItemStack(Material.COBBLESTONE, 1));
        inventory.setItem(20, new ItemStack(Material.COBBLESTONE, 64));
        dropFromHand(1);
        tick();

        assertEmpty(inventory.getItem(0));
    }
}
