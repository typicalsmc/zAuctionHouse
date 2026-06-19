package fr.maxlego08.zauctionhouse.hooks;

public class RewardsQueueException extends RuntimeException {

    public RewardsQueueException(String message) {
        super(message);
    }

    public RewardsQueueException(String message, Throwable cause) {
        super(message, cause);
    }
}
