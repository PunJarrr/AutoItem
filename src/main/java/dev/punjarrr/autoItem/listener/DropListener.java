package dev.punjarrr.autoItem.listener;

import dev.punjarrr.autoItem.refill.CheckRecorder;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * The {@code drop} trigger (SPEC §4.1): Q of the last item in the hand, or Ctrl+Q of the whole stack. Any other
 * drop discards the held slot's pending check (SPEC §3 "Discards"). Observes only; never touches an inventory.
 */
public final class DropListener implements Listener {

    private final CheckRecorder recorder;

    public DropListener(CheckRecorder recorder) {
        this.recorder = recorder;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent event) {
        recorder.recordDrop(event.getPlayer(), event.getItemDrop().getItemStack());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        recorder.forget(event.getPlayer());
    }
}
