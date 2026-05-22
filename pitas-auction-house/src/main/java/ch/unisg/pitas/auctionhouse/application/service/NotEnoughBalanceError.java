package ch.unisg.pitas.auctionhouse.application.service;

public class NotEnoughBalanceError extends RuntimeException {
    public NotEnoughBalanceError(String message) {
        super(message);
    }
}
