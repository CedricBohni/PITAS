package ch.unisg.pitas.auctionhouse.adapter.out.messaging.mqtt;

import ch.unisg.pitas.auctionhouse.adapter.in.messaging.mqtt.AuctionStartedEventListenerMqttAdapter;
import ch.unisg.pitas.auctionhouse.application.port.out.feeds.SubscribeToAuctionFeedPort;
import ch.unisg.pitas.auctionhouse.domain.Auction;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Profile("mqtt")
@RequiredArgsConstructor
public class SubscribeToAuctionFeedMqttAdapter implements SubscribeToAuctionFeedPort {
    private static final Logger LOGGER = LogManager.getLogger(SubscribeToAuctionFeedMqttAdapter.class);

    private final AuctionStartedEventListenerMqttAdapter auctionStartedEventListenerMqttAdapter;

    private final SubscribeToFeedMqttAdapter subscribeToFeedMqttAdapter;

    @Override
    public List<String> subscribeToFeed(Auction.AuctionFeedId feedId, String category) {
        LOGGER.info("Subscribing to auction feed via MQTT: {}", feedId.value());

        subscribeToFeedMqttAdapter.subscribeToFeed(feedId.value(), auctionStartedEventListenerMqttAdapter);
        return null;
    }
}
