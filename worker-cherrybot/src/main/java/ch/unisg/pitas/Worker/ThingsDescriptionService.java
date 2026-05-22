package ch.unisg.pitas.Worker;


import ch.unisg.ics.interactions.wot.td.ThingDescription;
import ch.unisg.ics.interactions.wot.td.affordances.ActionAffordance;
import ch.unisg.ics.interactions.wot.td.affordances.Form;
import ch.unisg.ics.interactions.wot.td.affordances.PropertyAffordance;
import ch.unisg.ics.interactions.wot.td.clients.TDHttpRequest;
import ch.unisg.ics.interactions.wot.td.clients.TDHttpResponse;
import ch.unisg.ics.interactions.wot.td.io.TDGraphReader;
import ch.unisg.ics.interactions.wot.td.schemas.DataSchema;
import ch.unisg.ics.interactions.wot.td.schemas.ObjectSchema;
import ch.unisg.ics.interactions.wot.td.security.APIKeySecurityScheme;
import ch.unisg.ics.interactions.wot.td.security.SecurityScheme;
import ch.unisg.ics.interactions.wot.td.vocabularies.TD;
import ch.unisg.ics.interactions.wot.td.vocabularies.WoTSec;
import ch.unisg.pitas.Common.Coordinate;
import ch.unisg.pitas.Common.Rotation;
import ch.unisg.pitas.Common.Tcp;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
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
import java.util.*;

@Service
public class ThingsDescriptionService {

    private static final Logger LOGGER = LogManager.getLogger(ThingsDescriptionService.class);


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


    private String getApiTokenOfCurrentUser(String tdEndpoint) {
        try {
            ThingDescription td = TDGraphReader.readFromURL(ThingDescription.TDFormat.RDF_TURTLE, tdEndpoint);
            Optional<PropertyAffordance> propertyAffordance = td.getPropertyByName("operator");
            if (propertyAffordance.isPresent()) {
                Optional<Form> form = propertyAffordance.get().getFirstFormForOperationType(TD.readProperty);
                if (form.isPresent()) {
                    TDHttpRequest request = new TDHttpRequest(form.get(), TD.readProperty);
                    TDHttpResponse response = request.execute();

                    if (response.getStatusCode() == 200) {
                        LOGGER.info("Received response with status code: {}", response.getStatusCode());
                        Map<String, Object> payload = response.getPayloadAsObject((ObjectSchema) propertyAffordance.get().getDataSchema());
                        String token = payload.get("https://interactions.ics.unisg.ch/ufactory#OperatorToken").toString();
                        LOGGER.info("Login Token: {}", token);
                        return token;
                    }
                }
            }
        } catch (IOException e) {
            LOGGER.error("Error getting api token for {}", tdEndpoint, e);
        }
        LOGGER.info("Login Token not found for: {}", tdEndpoint);
        return "";
    }

    private boolean registerOperatorByRobot(String tdEndpoint, String email, String name) {
        try {
            ThingDescription td = TDGraphReader.readFromURL(ThingDescription.TDFormat.RDF_TURTLE, tdEndpoint);
            Optional<ActionAffordance> action = td.getActionByName("registerOperator");

            if (action.isPresent()) {
                Optional<Form> form = action.get().getFirstForm();
                if (form.isPresent()) {
                    Map<String, Object> payload = new HashMap<>();
                    payload.put("http://xmlns.com/foaf/0.1/Name", name);
                    payload.put("http://xmlns.com/foaf/0.1/Mbox", email);

                    Optional<DataSchema> inputSchema = action.get().getInputSchema();

                    TDHttpRequest request = new TDHttpRequest(form.get(), TD.invokeAction);

                    if (inputSchema.isPresent()) {
                        request.setObjectPayload((ObjectSchema) inputSchema.get(), payload);
                        TDHttpResponse response = request.execute();

                        if (response.getStatusCode() == 200) {
                            LOGGER.info("Successfully registered to robot and received location: {}", response.getHeaders().get("location"));
                            return true;
                        } else {
                            Optional<String> responsePayload = response.getPayload();
                            responsePayload.ifPresent(s -> LOGGER.warn("Operator registration unsuccessfully: {}", s));
                            return false;
                        }
                    }
                }
            }
        } catch (IOException e) {
            LOGGER.error("Error register operator {}", tdEndpoint, e);
        }

        return false;
    }

    private boolean deleteOperatorByRobot(String tdEndpoint) {
        ThingDescription td = null;
        try {
            String ApiToken = getApiTokenOfCurrentUser(tdEndpoint);

            td = TDGraphReader.readFromURL(ThingDescription.TDFormat.RDF_TURTLE, tdEndpoint);

            Optional<String> baseUri = td.getBaseURI();
            if (baseUri.isPresent()) {
                //Because delete Operator is not implemented in Thing Description we have to use a hard coded endpoint
                // Create the HTTP client
                HttpClient client = HttpClient.newHttpClient();

                // Build the HTTP request
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(baseUri.get() + "operator/" + ApiToken))
                        .header("accept", "*/*")
                        .DELETE()
                        .build();

                // Send the HTTP request and get the response
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

                // Print the response
                if (response.statusCode() == 200) {
                    LOGGER.info("Successfully deleted operator {}", tdEndpoint);
                    return true;
                } else {
                    LOGGER.warn("Deleting operator {} unsuccessful: {}", tdEndpoint, response.body());
                    return false;
                }
            }
            LOGGER.warn("Deleting operator {} unsuccessful", tdEndpoint);
            return false;

        } catch (InterruptedException | IOException e) {
            LOGGER.error("Error deleting operator {}", tdEndpoint, e);
            return false;
        }
    }

    private List<String> extractRobotsUrisFromSearchQuery(List<String> queryResults) {
        List<String> prentendBotEndpoints = new ArrayList<>();
        try {
            for (String tdEndpoint : queryResults) {
                ThingDescription td = TDGraphReader.readFromURL(ThingDescription.TDFormat.RDF_TURTLE, tdEndpoint);
                String title = td.getTitle();
                LOGGER.info("Found robot with title " + title);

                if (title.equals("pretendBot") || title.equals("cherryBot")) {
                    prentendBotEndpoints.add(tdEndpoint);
                }
            }

            return prentendBotEndpoints;

        } catch (IOException e) {
            LOGGER.error("Error getting available robots", e);
        }
        LOGGER.info("No pretendBot found in search engine results");
        return prentendBotEndpoints;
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

    public String registerToFirstAvailableRobot(List<String> endpoints, String email, String name) {

        try {
            List<String> robotEndpoints = extractRobotsUrisFromSearchQuery(endpoints);

            for (String endpoint : robotEndpoints) {
                boolean registrationSuccessfully = registerOperatorByRobot(endpoint, email, name);
                if (registrationSuccessfully) {
                    LOGGER.info("Registered operator successfully to robot {}", endpoint);
                    return endpoint;
                }
            }

        } catch (Exception e) {
            LOGGER.error("Error getting available robots", e);
        }
        LOGGER.info("No available robot found --> delete a registered operator and try again");
        return null;
    }

    public String registerToFirstRobot(List<String> endpoints, String email, String name) {

        try {
            List<String> robotEndpoints = extractRobotsUrisFromSearchQuery(endpoints);

            String endpoint = robotEndpoints.getFirst();

            deleteOperatorByRobot(endpoint);

            boolean registrationSuccessfully = registerOperatorByRobot(endpoint, email, name);
            if (registrationSuccessfully) {
                LOGGER.info("Registered operator successfully to robot {}", endpoint);
                return endpoint;
            }

        } catch (Exception e) {
            LOGGER.error("Error getting available robots", e);
        }
        LOGGER.info("No available robot found --> delete a registered operator and try again");
        return null;
    }

    private boolean moveTcpToTarget(String tdEndpoint, String apiToken) {
        try {
            ThingDescription td = TDGraphReader.readFromURL(ThingDescription.TDFormat.RDF_TURTLE, tdEndpoint);
            Optional<ActionAffordance> action = td.getActionByName("setTarget");

            Optional<SecurityScheme> securityScheme = td.getFirstSecuritySchemeByType(WoTSec.APIKeySecurityScheme);


            if (action.isPresent()) {
                Optional<Form> form = action.get().getFirstForm();
                if (form.isPresent()) {

                    Map<String, Object> coordinate = new HashMap<>();
                    coordinate.put("x", 299);
                    coordinate.put("y", 0);
                    coordinate.put("z", 299);

                    Map<String, Object> rotation = new HashMap<>();
                    rotation.put("roll", 180);
                    rotation.put("yaw", 0);
                    rotation.put("pitch", 0);

                    Map<String, Object> target = new HashMap<>();
                    target.put("coordinate", coordinate);
                    target.put("rotation", rotation);

                    Map<String, Object> payload = new HashMap<>();
                    payload.put("target", target);
                    payload.put("speed", 50);


                    Optional<DataSchema> inputSchema = action.get().getInputSchema();

                    TDHttpRequest request = new TDHttpRequest(form.get(), TD.invokeAction);

                    securityScheme.ifPresent(scheme -> request.setAPIKey((APIKeySecurityScheme) scheme, apiToken));


                    if (inputSchema.isPresent()) {
                        request.setObjectPayload((ObjectSchema) inputSchema.get(), payload);
                        TDHttpResponse response = request.execute();

                        if (response.getStatusCode() == 200) {
                            LOGGER.info("Successfully moved TCP of Robot: {}", tdEndpoint);
                            return true;
                        } else {
                            Optional<String> responsePayload = response.getPayload();
                            responsePayload.ifPresent(s -> LOGGER.warn("TCP movement unsuccessful: {}", s));
                            return false;
                        }
                    }
                }
            }
        } catch (IOException e) {
            LOGGER.error("Error register operator {}", tdEndpoint, e);
        }

        return false;
    }

    private Tcp getTCP(String tdEndpoint, String apiToken) {
        try {
            ThingDescription td = TDGraphReader.readFromURL(ThingDescription.TDFormat.RDF_TURTLE, tdEndpoint);

            Optional<SecurityScheme> securityScheme = td.getFirstSecuritySchemeByType(WoTSec.APIKeySecurityScheme);

            Optional<PropertyAffordance> propertyAffordance = td.getPropertyByName("tcp");
            if (propertyAffordance.isPresent()) {
                Optional<Form> form = propertyAffordance.get().getFirstFormForOperationType(TD.readProperty);
                if (form.isPresent()) {
                    TDHttpRequest request = new TDHttpRequest(form.get(), TD.readProperty);

                    securityScheme.ifPresent(scheme -> request.setAPIKey((APIKeySecurityScheme) scheme, apiToken));

                    TDHttpResponse response = request.execute();

                    if (response.getStatusCode() == 200) {
                        LOGGER.info("Received response with status code: {}", response.getStatusCode());
                        Map<String, Object> payload = response.getPayloadAsObject((ObjectSchema) propertyAffordance.get().getDataSchema());

                        HashMap<String, Object> coordinatesSchema = (HashMap<String, Object>) payload.get("https://interactions.ics.unisg.ch/ufactory#CoordinatesSchema");
                        Double xCoordinate = (Double) coordinatesSchema.get("https://interactions.ics.unisg.ch/ufactory#XCoordinate");
                        Double yCoordinate = (Double) coordinatesSchema.get("https://interactions.ics.unisg.ch/ufactory#YCoordinate");
                        Double zCoordinate = (Double) coordinatesSchema.get("https://interactions.ics.unisg.ch/ufactory#ZCoordinate");
                        Coordinate coordinate = new Coordinate(xCoordinate, yCoordinate, zCoordinate);

                        HashMap<String, Object> rotationSchema = (HashMap<String, Object>) payload.get("https://interactions.ics.unisg.ch/ufactory#RotationSchema");
                        Double pitch = (Double) rotationSchema.get("https://interactions.ics.unisg.ch/ufactory#Pitch");
                        Double roll = (Double) rotationSchema.get("https://interactions.ics.unisg.ch/ufactory#Roll");
                        Double yaw = (Double) rotationSchema.get("https://interactions.ics.unisg.ch/ufactory#Yaw");
                        Rotation rotation = new Rotation(pitch, yaw, roll);

                        Tcp tcp = new Tcp(coordinate, rotation);
                        LOGGER.info("Successfully retrieved TCP for robot {}, TCP: {}", tdEndpoint, tcp.toString());
                        return tcp;
                    } else {
                        LOGGER.warn("Received response with status code: {}", response.getStatusCode());
                    }
                }
            }
        } catch (IOException e) {
            LOGGER.error("Error getting api token", e);
        }
        LOGGER.info("Login Token not found for: {}", tdEndpoint);

        return new Tcp(new Coordinate(0.0, 0.0, 0.0), new Rotation(0.0, 0.0, 0.0));
    }

    public String doSomethingUsefully(String tdEndpoint) {
        String apiToken = getApiTokenOfCurrentUser(tdEndpoint);

        moveTcpToTarget(tdEndpoint, apiToken);
        Tcp tcp = getTCP(tdEndpoint, apiToken);
        LOGGER.info("New coordinates: x: {} y: {} z: {}", tcp.getCoordinate().getX(), tcp.getCoordinate().getY(), tcp.getCoordinate().getZ());
        LOGGER.info("New rotation: pitch: {} roll: {} yaw: {}", tcp.getRotation().getPitch(), tcp.getRotation().getRoll(), tcp.getRotation().getYaw());
        return "New coordinates: x: " + tcp.getCoordinate().getX() + " y: " + tcp.getCoordinate().getY() + " z: " + tcp.getCoordinate().getZ() + " New rotation: pitch: " + tcp.getRotation().getPitch() + " roll: " + tcp.getRotation().getRoll() + " yaw: " + tcp.getRotation().getYaw();
    }
}


