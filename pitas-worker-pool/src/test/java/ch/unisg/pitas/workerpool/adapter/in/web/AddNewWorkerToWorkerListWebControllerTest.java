package ch.unisg.pitas.workerpool.adapter.in.web;

import ch.unisg.pitas.workerpool.adapter.in.formats.WorkerJsonRepresentation;
import ch.unisg.pitas.workerpool.adapter.out.persistence.mongodb.WorkerRepository;
import ch.unisg.pitas.workerpool.application.port.in.AddNewWorkerToWorkerListCommand;
import ch.unisg.pitas.workerpool.application.port.in.AddNewWorkerToWorkerListUseCase;
import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerList;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.batch.BatchProperties;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.BDDMockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(controllers = AddNewWorkerToWorkerListWebController.class)
public class AddNewWorkerToWorkerListWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AddNewWorkerToWorkerListUseCase addNewWorkerToWorkerListUseCase;

    @MockBean
    WorkerRepository workerRepository;

    @MockBean
    private WorkerList workerList;

    @Test
    void testAddNewWorkerToWorkerList() throws Exception {

        Worker.WorkerType workerType = new Worker.WorkerType("DE");
        Worker.WorkerName workerName = new Worker.WorkerName("Workername1");
        Worker.WorkerServiceOriginalURI workerServiceOriginalURI = new Worker.WorkerServiceOriginalURI("TestworkerServiceOriginalURI");

        String jsonPayLoad = new JSONObject()
            .put("workerName", workerName.getValue())
            .put("workerType", workerType.getValue())
            .put("workerServiceOriginalURI", workerServiceOriginalURI.getValue())
            .toString();

        Worker workerStub = Worker.createWorkerWithNameAndTypeAndWorkerServiceOriginalURI(workerName, workerType, workerServiceOriginalURI
        );

        AddNewWorkerToWorkerListCommand addNewWorkerToWorkerListCommand = new AddNewWorkerToWorkerListCommand(
            workerName, workerType, workerServiceOriginalURI);

        Mockito.when(addNewWorkerToWorkerListUseCase.addNewWorkerToWorkerList(eq(workerList), eq(addNewWorkerToWorkerListCommand)))
            .thenReturn(workerStub.getWorkerId().getValue());

        mockMvc.perform(post("/workers/")
                .contentType(WorkerJsonRepresentation.MEDIA_TYPE)
                .content(jsonPayLoad))
                .andExpect(status().isCreated());


        then(addNewWorkerToWorkerListUseCase).should()
            .addNewWorkerToWorkerList(any(WorkerList.class), eq(new AddNewWorkerToWorkerListCommand(
                new Worker.WorkerName(workerName.getValue()), new Worker.WorkerType(workerType.getValue()), new Worker.WorkerServiceOriginalURI(workerServiceOriginalURI.getValue()))
            ));


    }


}




