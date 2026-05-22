package ch.unisg.pitas.workerpool;

import ch.unisg.pitas.common.ConfigProperties;
import ch.unisg.pitas.workerpool.adapter.in.formats.WorkerJsonRepresentation;
import ch.unisg.pitas.workerpool.adapter.out.persistence.mongodb.WorkerRepository;
import ch.unisg.pitas.workerpool.adapter.out.web.WorkerAddedEventWebAdapter;
import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerList;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.env.Environment;
import org.springframework.http.*;

import java.net.URI;

import static org.assertj.core.api.BDDAssertions.then;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AddNewWorkerToWorkerListSystemTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private WorkerRepository workerRepository;

    @Autowired
    private Environment environment;

    @Autowired
    private WorkerList workerList;

    @Autowired
    private ConfigProperties configProperties;

    @MockBean
    private WorkerAddedEventWebAdapter workerAddedEventWebAdapter;

    @Test
    void addNewWorkerToWorkerList() throws JSONException {

        Mockito.doNothing().when(workerAddedEventWebAdapter).workerAdded(Mockito.any());

        int workerListSize = workerList.getListOfWorkers().getValue().size();

        Worker.WorkerName workerName = new Worker.WorkerName("system-integration-test-WORKER");
        Worker.WorkerType workerType = new Worker.WorkerType("system-integration-test-type-WORKER");
        Worker.WorkerServiceOriginalURI workerServiceOriginalURI = new Worker.WorkerServiceOriginalURI("system-integration-test-service-original-URI-WORKER");
        ResponseEntity response = whenAddNewJobToEmptyList(workerName, workerType, workerServiceOriginalURI);

        URI location = response.getHeaders().getLocation();

        then(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        then(response.getBody() == null);
        then(location.toString()).isNotEmpty();
        then(location.toString()).contains(configProperties.getWorkerPoolUri().toString());
        then(workerList.getListOfWorkers().getValue()).hasSize(workerListSize + 1);


        Worker.WorkerStatus workerStatus = new Worker.WorkerStatus(Worker.Status.FREE);
       // Worker.WorkerType workerType = new Worker.WorkerType("EN");
        ResponseEntity queryResponse = whenRetrieveWorkerFromWorkerList(workerStatus, workerType);

        then(queryResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        then(queryResponse.getBody()).isNotNull();

    }

    private ResponseEntity whenRetrieveWorkerFromWorkerList(
        Worker.WorkerStatus workerStatus,
        Worker.WorkerType workerType) {

        HttpHeaders headers = new HttpHeaders();
        HttpEntity<String> request = new HttpEntity<>(headers);

        return restTemplate.exchange(
            "/workerby/?type=" + workerType.getValue() + "&status=" + workerStatus.getValue(),
            HttpMethod.GET,
            request,
            Object.class
        );

    }


    private ResponseEntity whenAddNewJobToEmptyList(
        Worker.WorkerName workerName,
        Worker.WorkerType workerType, Worker.WorkerServiceOriginalURI workerServiceOriginalURI) throws JSONException {

            workerList.getWorkerListName().getValue();

            HttpHeaders headers = new HttpHeaders();
            headers.add("Content-Type", WorkerJsonRepresentation.MEDIA_TYPE);

            JSONObject jsonPayLoad = new JSONObject()
                .put("workerName", workerName.getValue())
                .put("workerType", workerType.getValue())
                .put("workerServiceOriginalURI", workerServiceOriginalURI.getValue());

            HttpEntity<String> request = new HttpEntity<>(jsonPayLoad.toString(),headers);

            return restTemplate.exchange(
                "/workers/",
                HttpMethod.POST,
                request,
                Object.class
            );

    }

}
