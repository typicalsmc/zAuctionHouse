package fr.maxlego08.zauctionhouse.hooks;

import fr.maxlego08.zauctionhouse.api.AuctionPlugin;
import org.bukkit.entity.Player;

import java.lang.reflect.Method;
import java.util.concurrent.CompletableFuture;

public final class HMCRewardsBridge {

    private final AuctionPlugin plugin;
    private boolean warned;

    public HMCRewardsBridge(AuctionPlugin plugin) {
        this.plugin = plugin;
    }

    public CompletableFuture<Void> runAfterClearInventory(Player player, Runnable task, boolean closeInventory) {
        if (!plugin.getServer().getPluginManager().isPluginEnabled("HMCRewards")) {
            return runDirect(task);
        }

        try {
            Class<?> apiClass = Class.forName("com.hibiscusmc.hmcrewards.api.HMCRewardsAPI");
            Method getInstance = apiClass.getMethod("getInstance");
            Object api = getInstance.invoke(null);
            if (api == null) return runDirect(task);

            Method runAfterClearInventory = apiClass.getMethod(
                    "runAfterClearInventory",
                    Player.class,
                    Runnable.class,
                    boolean.class
            );
            Object result = runAfterClearInventory.invoke(api, player, task, closeInventory);
            if (result instanceof CompletableFuture<?> future) {
                return future.thenApply(ignored -> null);
            }
        } catch (ReflectiveOperationException | LinkageError exception) {
            warn(exception);
        }

        return runDirect(task);
    }

    private CompletableFuture<Void> runDirect(Runnable task) {
        try {
            task.run();
            return CompletableFuture.completedFuture(null);
        } catch (Throwable throwable) {
            CompletableFuture<Void> future = new CompletableFuture<>();
            future.completeExceptionally(throwable);
            return future;
        }
    }

    private void warn(Throwable throwable) {
        if (warned) return;
        warned = true;
        plugin.getLogger().warning("HMCRewards clear-inventory bridge unavailable: " + throwable.getMessage());
    }
}
