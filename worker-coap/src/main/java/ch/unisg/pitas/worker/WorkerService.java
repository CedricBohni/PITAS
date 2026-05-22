package ch.unisg.pitas.worker;

import ch.unisg.ics.interactions.wot.td.ThingDescription;
import ch.unisg.ics.interactions.wot.td.affordances.Form;
import ch.unisg.ics.interactions.wot.td.affordances.PropertyAffordance;
import ch.unisg.ics.interactions.wot.td.clients.TDCoapRequest;
import ch.unisg.ics.interactions.wot.td.clients.TDCoapResponse;
import ch.unisg.ics.interactions.wot.td.io.TDGraphReader;
import ch.unisg.ics.interactions.wot.td.schemas.ObjectSchema;
import ch.unisg.ics.interactions.wot.td.vocabularies.TD;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.eclipse.californium.core.coap.Request;
import org.eclipse.californium.core.coap.Response;
import org.eclipse.californium.core.config.CoapConfig;
import org.eclipse.californium.core.network.CoapEndpoint;
import org.eclipse.californium.elements.config.UdpConfig;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class WorkerService {
    private static final Logger LOGGER = LogManager.getLogger(WorkerService.class);

    public List<String> retrieveThingsDescriptionUrisViaSearchEngine() {
        List<String> endpoints = new ArrayList<>();
        try {
            // Define the SPARQL query payload
            String sparqlQuery = """
                    @prefix td: <https://www.w3.org/2019/wot/td#>.
                    select ?x 
                    where { ?x a td:Thing }
                    """;

            // Create the HTTP client
            HttpClient client = HttpClient.newHttpClient();

            // Build the HTTP request
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.interactions.ics.unisg.ch/search/searchEngine"))
                    .header("Content-Type", "application/sparql-query")
                    .POST(HttpRequest.BodyPublishers.ofString(sparqlQuery))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            endpoints = extractUrisFromSPARQLQuery(response.body());

            LOGGER.info(endpoints);

        } catch (Exception e) {
            LOGGER.error("Error getting endpoints", e);
        }

        return endpoints;
    }


    /**
     * This method retrieves teh humidity via CoAP
     *
     * @param thingDescriptionsURIs
     * @return
     */
    public String receiveHumidityViaThingsDescription(List<String> thingDescriptionsURIs) {
        try {
            String tdEndpoint = extractMirogateUriFromSearchQuery(thingDescriptionsURIs);

            ThingDescription td = TDGraphReader.readFromURL(ThingDescription.TDFormat.RDF_TURTLE, tdEndpoint);

            Optional<PropertyAffordance> humidity = td.getPropertyByName("humidity");

            if (humidity.isPresent()) {
                Optional<Form> form = humidity.get().getFirstFormForOperationType(TD.readProperty);

                if (form.isPresent()) {
                    TDCoapRequest request = new TDCoapRequest(form.get(), TD.readProperty);
                    TDCoapResponse response = request.execute();

                    System.out.println("Received response with status code (raw code in decimal): " + response.getResponseCode());
                    System.out.println("Received response with status code (code name): " + response.getResponseCodeName());

                    Map<String, Object> payload = response.getPayloadAsObject((ObjectSchema) humidity.get().getDataSchema());
                    return payload.get("https://interactions.ics.unisg.ch/mirogate#HumidityValue").toString();
                }
            }

        } catch (IOException e) {
            LOGGER.error("Error getting humidity", e);
            return null;
        }

        return null;
    }

    /**
     * This method retrieves the temperature via CoAP
     *
     * @param thingDescriptionsURIs
     * @return
     */
    public String receiveTemperatureViaThingsDescription(List<String> thingDescriptionsURIs) {
        try {
            String tdEndpoint = extractMirogateUriFromSearchQuery(thingDescriptionsURIs);

            ThingDescription td = TDGraphReader.readFromURL(ThingDescription.TDFormat.RDF_TURTLE, tdEndpoint);

            Optional<PropertyAffordance> temperature = td.getPropertyByName("temperature");

            if (temperature.isPresent()) {
                Optional<Form> form = temperature.get().getFirstFormForOperationType(TD.readProperty);

                if (form.isPresent()) {
                    TDCoapRequest request = new TDCoapRequest(form.get(), TD.readProperty);
                    TDCoapResponse response = request.execute();

                    System.out.println("Received response with status code (raw code in decimal): " + response.getResponseCode());
                    System.out.println("Received response with status code (code name): " + response.getResponseCodeName());

                    Map<String, Object> payload = response.getPayloadAsObject((ObjectSchema) temperature.get().getDataSchema());
                    return payload.get("https://interactions.ics.unisg.ch/mirogate#TemperatureValue").toString();
                }
            }

        } catch (IOException e) {
            LOGGER.error("Error getting temperature", e);
            return null;
        }

        return null;
    }


    /***
     * This method retreives the humidity via CoAP from a humidity sensor
     * Basically any coap endpoint can be submitted as a param to this method. The method always returns the payload of the request.
     * @param coapEndpoint
     * @return
     */
    public String receiveHumidityWithCaliforniumLibrary(String coapEndpoint) {

        try {
            CoapConfig.register();
            UdpConfig.register();

            CoapEndpoint endpoint = CoapEndpoint.builder().build();
            endpoint.start();

            Request get = Request.newGet();
            get.setURI(coapEndpoint);

            get.send(endpoint);
            Response response = null;
            response = get.waitForResponse(10000);

            endpoint.destroy();

            String payload = response.getPayloadString();

            return payload;

        } catch (InterruptedException | IOException e) {
            LOGGER.error("Error during retrieving humidity", e);
            return null;
        }
    }

    private String extractMirogateUriFromSearchQuery(List<String> queryResults) {
        try {
            for (String tdEndpoint : queryResults) {
                ThingDescription td = TDGraphReader.readFromURL(ThingDescription.TDFormat.RDF_TURTLE, tdEndpoint);
                String title = td.getTitle();
                LOGGER.info("Found robot with title " + title);

                if (title.equals("Mirogate")) {
                    return tdEndpoint;
                }
            }

        } catch (IOException e) {
            LOGGER.error("Error getting Mirgoate", e);
        }
        LOGGER.info("No Mirogate found in search engine results");
        return null;
    }

    private List<String> extractUrisFromSPARQLQuery(String responseBody) {
        List<String> uris = new ArrayList<>();
        try {
            // Create a DocumentBuilder to parse the XML
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new java.io.ByteArrayInputStream(responseBody.getBytes()));

            // Get all <uri> elements in the XML
            NodeList uriNodes = document.getElementsByTagName("uri");

            // Extract and add URIs to the list
            for (int i = 0; i < uriNodes.getLength(); i++) {
                uris.add(uriNodes.item(i).getTextContent());
            }
        } catch (Exception e) {
            LOGGER.error("Error during extracting endpoints", e);
        }
        return uris;
    }

}
