package ch.unisg.pitas.common;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.net.URI;

/**
 * Used to access properties provided via application.properties
 */
@Component
public class ConfigProperties {
    @Autowired
    private Environment environment;

    /**
     * Retrieves the URI of the WebSub hub. In this project, we use a single WebSub hub, but we could
     * use multiple.
     *
     * @return the URI of the WebSub hub
     */
    public URI getWebSubHubPubSub() {
        return URI.create(environment.getProperty("websub.hub.pubsubhubbub"));
    }

    public URI getWebSubHuSwitchboard() {
        return URI.create(environment.getProperty("websub.hub.switichboard"));
    }

    /**
     * Retrieves the URI used to publish content via WebSub. In this project, we use a single
     * WebSub hub, but we could use multiple. This URI is usually different from the WebSub hub URI.
     *
     * @return URI used to publish content via the WebSub hub
     */
    public URI getPubSubuUbPublishEndpoint() {
        return URI.create(environment.getProperty("websub.hub.pubsubhubbub.publish"));
    }

    public URI getSwithboardPublishEndpoint() {
        return URI.create(environment.getProperty("websub.hub.switichboard.publish"));
    }

    public URI getWebSubAuctionFeedEndpoint() {
        return URI.create(environment.getProperty("websub.auctionfeed.uri"));
    }

    /**
     * Retrieves the URI of the MQTT broker.
     *
     * @return the URI of the MQTT broker
     */
    public URI getMqttBrokerAddress() {
        return URI.create(environment.getProperty("mqtt.broker"));
    }

    public String getMqttBaseTopic() {
        return environment.getProperty("mqtt.topics.auctions");
    }

    /**
     * Retrieves the name of the group providing this auction house.
     *
     * @return the identifier of the group, e.g. tapas-group1
     */
    public String getGroupName() {
        return environment.getProperty("group");
    }

    /**
     * Retrieves the base URI of this auction house.
     *
     * @return the base URI of this auction house
     */
    public URI getAuctionHouseUri() {
        return URI.create(environment.getProperty("baseuri.PitasAuctionHouse"));
    }

    /**
     * Retrieves the base URI of the scheduler.
     *
     * @return the base URI of the scheduler
     */
    public URI getSchedulerUri() {
        return URI.create(environment.getProperty("baseuri.PitasScheduler"));
    }

    public URI getDiscoveryLinks(String auctionhouse) {
        return URI.create(environment.getProperty(auctionhouse + ".link"));
    }

    /**
     * Retrieves the URI of PITAS-Jobs job list of this TAPAS applicatoin. This is used, e.g.,
     * when placing a bid during the auction (see also {@link ch.unisg.pitas.auctionhouse.domain.Bid}).
     *
     * @return
     */
    public URI getJobListUri() {
        return URI.create(environment.getProperty("baseuri.PitasJobs"));
    }

    /**
     * Generic method to retrieve a property from the config file by name.
     *
     * @param name the name of the property
     * @return the property's value or null if the property is not defined
     */
    public String getPropertyByName(String name) {
        return environment.getProperty(name);
    }
}
