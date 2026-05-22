package ch.unisg.pitas.scheduler.application.port.out;

public interface StartAuctionEventPort {

    void publishStartAuctionEvent(StartAuctionEvent event);

}
