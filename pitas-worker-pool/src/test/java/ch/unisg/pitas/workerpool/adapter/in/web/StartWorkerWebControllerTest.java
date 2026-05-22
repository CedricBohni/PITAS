package ch.unisg.pitas.workerpool.adapter.in.web;

import ch.unisg.pitas.workerpool.adapter.in.formats.WorkerJsonRepresentation;
import ch.unisg.pitas.workerpool.adapter.out.persistence.mongodb.WorkerRepository;
import ch.unisg.pitas.workerpool.application.port.in.*;
import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerList;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.mockito.BDDMockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(controllers = StartWorkerWebController.class)
public class StartWorkerWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StartWorkerUseCase startWorkerUseCase;

    @MockBean
    WorkerRepository workerRepository;

    @MockBean
    private WorkerList workerList;

/*    @Test
    void testStartWorker() throws Exception {

        Worker.WorkerType workerType = new Worker.WorkerType("FR");
        Worker.WorkerName workerName = new Worker.WorkerName("Anna");
        Worker.WorkerServiceOriginalURI workerServiceOriginalURI = new Worker.WorkerServiceOriginalURI("mylink");
        Worker.WorkerId workerId = new Worker.WorkerId(UUID.randomUUID().toString());
        Worker.InputData inputData = new Worker.InputData("my random input");
        Worker.WorkerStatus workerStatus = new Worker.WorkerStatus(Worker.Status.FREE);
        String schedulerId = "Random Scheduler";

        Worker workerStub = Worker.createWithIdNameUriTypeInputOutputStatusProvider(workerId, workerName, workerType, inputData, null, workerServiceOriginalURI, workerStatus);

        String obj1 = new JSONObject()
            .put("op", "replace")
            .put("path", "/inputData")
            .put("value", inputData.getValue())
            .toString();

        String obj2 = new JSONObject()
            .put("op", "replace")
            .put("path", "/schedulerID")
            .put("value", schedulerId)
            .toString();

        JSONArray jsonPayLoad = new JSONArray();
        jsonPayLoad.put(obj1);
        jsonPayLoad.put(obj2);

        BDDMockito.willDoNothing().given(startWorkerUseCase).startWorker(BDDMockito.any());

        mockMvc.perform(patch("/startworker/", workerStub.getWorkerId().getValue())
                .contentType(WorkerJsonRepresentation.MEDIA_TYPE)
                .content(jsonPayLoad.toString()))
                .andExpect(status().isCreated());

    }*/


}




