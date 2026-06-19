package fr.maxlego08.zauctionhouse.hooks;

import com.hibiscusmc.hmcrewards.api.HMCRewardsAPI;
import fr.maxlego08.zauctionhouse.api.AuctionPlugin;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.concurrent.CompletableFuture;

public final class HMCRewardsBridge {

    private final AuctionPlugin plugin;
    private boolean warned;

    public HMCRewardsBridge(AuctionPlugin plugin) {
        this.plugin = plugin;
    }

    public CompletableFuture<Void> queueItemRewards(Player player, Collection<? extends ItemStack> items) {
        if (!plugin.getServer().getPluginManager().isPluginEnabled("HMCRewards")) {
            return unavailable("HMCRewards is not enabled");
        }

        try {
            HMCRewardsAPI api = HMCRewardsAPI.getInstance();
            if (api == null) {
                return unavailable("HMCRewards API is not available");
            }
            return api.queueItemStacks(player, items).exceptionallyCompose(throwable -> CompletableFuture.failedFuture(new RewardsQueueException("Failed to queue HMCRewards item rewards", throwable)));
        } catch (RuntimeException | LinkageError exception) {
            warn(exception);
            return CompletableFuture.failedFuture(new RewardsQueueException("Failed to queue HMCRewards item rewards", exception));
        }
    }

    private CompletableFuture<Void> unavailable(String message) {
        RewardsQueueException exception = new RewardsQueueException(message);
        warn(exception);
        return CompletableFuture.failedFuture(exception);
    }

    private void warn(Throwable throwable) {
        if (warned) return;
        warned = true;
        plugin.getLogger().warning("HMCRewards queue bridge unavailable: " + throwable.getMessage());
    }
}
