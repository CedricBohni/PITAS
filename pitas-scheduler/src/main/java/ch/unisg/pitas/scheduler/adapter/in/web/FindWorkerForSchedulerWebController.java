package ch.unisg.pitas.scheduler.adapter.in.web;

import ch.unisg.pitas.common.ConfigProperties;
import ch.unisg.pitas.scheduler.application.port.in.AddNewJobToSchedulerListCommand;
import ch.unisg.pitas.scheduler.application.port.in.AddNewJobToSchedulerListUseCase;
import ch.unisg.pitas.scheduler.application.port.in.AssignWorkerToSchedulerCommand;
import ch.unisg.pitas.scheduler.application.port.in.AssignWorkerToSchedulerUseCase;
import ch.unisg.pitas.scheduler.application.port.out.FindWorkerForSchedulerQuery;
import ch.unisg.pitas.scheduler.application.port.out.FindWorkerForSchedulerQueryPort;
import ch.unisg.pitas.scheduler.application.port.out.StartAuctionEventPort;
import ch.unisg.pitas.scheduler.domain.Scheduler;
import ch.unisg.pitas.scheduler.domain.SchedulerList;
import ch.unisg.pitas.scheduler.domain.SchedulerNotFoundError;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Controller that handles HTTP requests for creating new schedulers for new jobs. This controller implements the
 * {@link AddNewJobToSchedulerListUseCase} use case using the {@link AddNewJobToSchedulerListCommand}.
 * <p>
 * A new scheduler is created via an HTTP POST request to the /rooster/newjob/ endpoint.
 * The creation of a new scheduler will then also start the search and assignment of a worker from the worker-pool
 * <p>
 * If the request is successful, the controller returns an HTTP 201 Created status code a Location header field that
 * points to the URI of the created Scheduler.
 */

@Component
@Primary
@RequiredArgsConstructor
public class FindWorkerForSchedulerWebController implements FindWorkerForSchedulerQueryPort {

    @Autowired
    private final AssignWorkerToSchedulerUseCase assignWorkerToSchedulerUseCase;

    @Autowired
    private SchedulerList schedulerList;

    @Autowired
    private final ConfigProperties configProperties;

    private final HttpClient client;

    private final StartAuctionEventPort startAuctionEventPort;

    private static final Logger logger = LogManager.getLogger(FindWorkerForSchedulerWebController.class);

    /**
     * Publishes a query to find a free worker for a scheduler.
     * This method is only called from the {@link ch.unisg.pitas.scheduler.application.service.AddNewJobToSchedulerListService}
     * after a new job created a new scheduler and the search for a worker started.
     * <p>
     * This class is in the "in" part of the adapter since it queries data from the worker-pool,
     * which then comes in for further usage in the scheduler.
     * <p>
     * This method sends an HTTP GET request to the Worker Pool server to find a worker that is
     * available (status = FREE) for the scheduler based on the type of scheduler provided in the query.
     * If a worker is found, the worker is assigned to the scheduler using the {@link AssignWorkerToSchedulerUseCase}.
     *
     * @param query the query containing the scheduler details for which a free worker is needed
     */
    @Override
    public void publishFindWorkerForSchedulerQuery(FindWorkerForSchedulerQuery query) {

        try {
            String type = query.scheduler.getSchedulerType().getValue();
            logger.info("Type: {}", type);

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(configProperties.getWrokerPoolUri() + "/workerby/?type=" + type + "&status=FREE"))
                .GET()
                .build();

            logger.info("Finding Worker for Scheduler: {}", query.scheduler.getSchedulerJobLocation());

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 404) {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode jsonNode = mapper.readTree(response.body());

                String workerId = jsonNode.get("workerId") == null ? null : jsonNode.get("workerId").asText();

                logger.info("Worker Found: {}", workerId);
                assignWorkerToSchedulerUseCase.assignWorker(schedulerList, new AssignWorkerToSchedulerCommand(query.scheduler, new Scheduler.SchedulerWorkerId(workerId)));

            } else {
                assignWorkerToSchedulerUseCase.assignWorker(schedulerList, new AssignWorkerToSchedulerCommand(query.scheduler, new Scheduler.SchedulerWorkerId(null)));
            }

        } catch (IOException | InterruptedException e) {
            logger.error(e.getMessage(), e);
            throw new RuntimeException(e);
        } catch (SchedulerNotFoundError e) {
            throw new RuntimeException(e);
        }
    }
}
