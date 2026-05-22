package ch.unisg.pitas.workerpool.adapter.in.web;

import ch.unisg.pitas.workerpool.adapter.out.persistence.mongodb.WorkerRepository;
import ch.unisg.pitas.workerpool.application.port.in.RetrieveWorkerFromWorkerListUseCase;
import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerList;
import ch.unisg.pitas.workerpool.adapter.in.formats.WorkerJsonRepresentation;
import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

@WebMvcTest(RetrieveWorkerFromWorkerListWebController.class)
public class RetrieveWorkerFromWorkerListWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RetrieveWorkerFromWorkerListUseCase retrieveWorkerFromWorkerListUseCase;

    @MockBean
    private WorkerRepository workerRepository;

    @MockBean
    private WorkerList workerList;

    @Test
    void testRetrieveWorkerFromWorkerListSuccess() throws Exception {
        Worker.WorkerType workerType = new Worker.WorkerType("DE");
        Worker.WorkerName workerName = new Worker.WorkerName("Workername1");
        Worker.WorkerServiceOriginalURI workerServiceOriginalURI = new Worker.WorkerServiceOriginalURI("TestworkerServiceOriginalURI");
        Worker.WorkerId workerId = new Worker.WorkerId(UUID.randomUUID().toString());
        Worker.InputData inputData = new Worker.InputData("Input Data Example testRetrieveWorkerFromWorkerList");
        Worker.OutputData outputData = new Worker.OutputData("Output Data Example testRetrieveWorkerFromWorkerList");
        Worker.WorkerStatus workerStatus = new Worker.WorkerStatus(Worker.Status.FREE);

        Worker workerStub = new Worker(workerId, workerName, workerType, inputData, outputData, workerServiceOriginalURI, workerStatus);

        given(retrieveWorkerFromWorkerListUseCase.retrieveWorkerFromWorkerList(Mockito.any(WorkerList.class), Mockito.any()))
            .willReturn(workerStub);

        String workerJson = WorkerJsonRepresentation.serialize(workerStub);

        mockMvc.perform(get("/workers/{workerId}", workerId.getValue()))
            .andExpect(status().isOk())
            .andExpect(header().string(HttpHeaders.CONTENT_TYPE, WorkerJsonRepresentation.MEDIA_TYPE))
            .andExpect(content().json(workerJson));
    }

    @Test
    void testRetrieveWorkerFromWorkerListFail() throws Exception {

        given(retrieveWorkerFromWorkerListUseCase.retrieveWorkerFromWorkerList(Mockito.any(WorkerList.class), Mockito.any()))
            .willThrow(new WorkerNotFoundError());

        mockMvc.perform(get("/workers/{workerId}", "1234"))
            .andExpect(status().isNotFound());
    }

    @Test
    void testRetrieveWorkerFromWorkerListByStatusAndTypeSuccess() throws Exception {
        Worker.WorkerType workerType = new Worker.WorkerType("DE");
        Worker.WorkerName workerName = new Worker.WorkerName("Workername1");
        Worker.WorkerServiceOriginalURI workerServiceOriginalURI = new Worker.WorkerServiceOriginalURI("TestworkerServiceOriginalURI");
        Worker.WorkerId workerId = new Worker.WorkerId(UUID.randomUUID().toString());
        Worker.InputData inputData = new Worker.InputData("Input Data Example testRetrieveWorkerFromWorkerListByStatusAndType");
        Worker.OutputData outputData = new Worker.OutputData("Output Data Example testRetrieveWorkerFromWorkerListByStatusAndType");
        Worker.WorkerStatus workerStatus = new Worker.WorkerStatus(Worker.Status.FREE);

        Worker workerStub = new Worker(workerId, workerName, workerType, inputData, outputData, workerServiceOriginalURI, workerStatus);

        given(retrieveWorkerFromWorkerListUseCase.retrieveWorkerByTypeAndStatusFromWorkerList(Mockito.any(WorkerList.class), Mockito.any()))
            .willReturn(workerStub);

        String workerJson = WorkerJsonRepresentation.serialize(workerStub);

        mockMvc.perform(get("/workerby/")
                .param("type", workerType.getValue())
                .param("status", workerStatus.getValue().name()))
            .andExpect(status().isOk())
            .andExpect(header().string(HttpHeaders.CONTENT_TYPE, WorkerJsonRepresentation.MEDIA_TYPE))
            .andExpect(content().json(workerJson));
    }

    @Test
    void testRetrieveWorkerFromWorkerListByStatusAndTypeFail() throws Exception {

        given(retrieveWorkerFromWorkerListUseCase.retrieveWorkerByTypeAndStatusFromWorkerList(Mockito.any(WorkerList.class), Mockito.any()))
            .willThrow(new WorkerNotFoundError());

        mockMvc.perform(get("/workerby/")
                .param("type", "joker")
                .param("status", "FREE"))
            .andExpect(status().isNotFound());
    }
}
