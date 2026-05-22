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
     * Retrieves the base URI of this auction house.
     *
     * @return the base URI of this auction house
     */
    public URI getAuctionHouseUri() {
        return URI.create(environment.getProperty("baseuri.PitasAuctionHouse"));
    }


    /**
     * Retrieves the base URI of the scheduler service
     *
     * @return the base URI of the scheduler service
     */
    public URI getSchedulerUri() {
        return URI.create(environment.getProperty("baseuri.PitasScheduler"));
    }


    /**
     * Retrieves the base URI of the worker pool service
     *
     * @return the base URI of the worker service
     */
    public URI getWorkerPoolUri() {
        return URI.create(environment.getProperty("baseuri"));
    }

    /**
     * Retrieves the base URI of the job list service
     *
     * @return the base URI of the job list service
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
