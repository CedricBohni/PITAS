package ch.unisg.pitas.workerpool;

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
public class RetrieveWorkerFromWorkerListSystemTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private WorkerRepository workerRepository;

    @Autowired
    private Environment environment;

    @Autowired
    private WorkerList workerList;

    @MockBean
    private WorkerAddedEventWebAdapter workerAddedEventWebAdapter;

    @Test
    void retrieveNewWorkerFromWorkerListByStatusAndTypeFailed(){
        Mockito.doNothing().when(workerAddedEventWebAdapter).workerAdded(Mockito.any());


        Worker.WorkerStatus workerStatus = new Worker.WorkerStatus(Worker.Status.FREE);
        Worker.WorkerType workerType = new Worker.WorkerType("EN");
        ResponseEntity response = whenRetrieveWorkerFromWorkerList(workerStatus, workerType);

        then(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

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

}
