package ch.unisg.pitas.workerpool.application.service;

import ch.unisg.pitas.workerpool.application.port.in.RetrieveWorkerByStatusAndTypeFromWorkerListQuery;
import ch.unisg.pitas.workerpool.application.port.in.RetrieveWorkerFromWorkerListQuery;
import ch.unisg.pitas.workerpool.application.port.out.LoadWorkerPort;
import ch.unisg.pitas.workerpool.application.service.RetrieveWorkerFromWorkerListService;
import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerList;
import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.times;

public class RetrieveWorkerFromWorkerListServiceTest {

    private final LoadWorkerPort loadWorkerPort = Mockito.mock(LoadWorkerPort.class);
    private final RetrieveWorkerFromWorkerListService retrieveWorkerFromWorkerListService = new RetrieveWorkerFromWorkerListService(loadWorkerPort);

    // worker not found in memory (worker List), but found in repo -> update of in memory worker list
    @Test
    void retrievedFromRepositorySuccess() throws WorkerNotFoundError {
        // mock empty worker list
        WorkerList.WorkerListName workerListName = new WorkerList.WorkerListName("bonjour-worker-list");
        WorkerList testWorkerList = givenAnEmptyWorkerList(workerListName);

        Worker.WorkerId testWorkerId = new Worker.WorkerId("test-107");
        Worker testWorker = new Worker(
                testWorkerId,
                new Worker.WorkerName("Name1"),
                new Worker.WorkerType("Type1"),
                new Worker.InputData("Input1"),
                new Worker.OutputData("Output1"),
                new Worker.WorkerServiceOriginalURI("test1.com"),
                new Worker.WorkerStatus(Worker.Status.FREE)
        );

        // not found in memory (list)
        given(testWorkerList.retrieveWorkerById(testWorkerId)).willThrow(new WorkerNotFoundError());

        // repo
        given(loadWorkerPort.loadWorkerById(eq(testWorkerId), eq(workerListName)))
                .willReturn(testWorker);

        Worker retrievedWorker = retrieveWorkerFromWorkerListService.retrieveWorkerFromWorkerList(testWorkerList, new RetrieveWorkerFromWorkerListQuery(testWorkerId));

        //repo called
        then(loadWorkerPort).should(times(1)).loadWorkerById(testWorkerId, workerListName);

        // get from repo and add to in-memory list
        then(testWorkerList).should(times(1)).addExistingWorkerToWorkList(retrievedWorker);
        assertThat(retrievedWorker.getWorkerId()).isEqualTo(testWorkerId);
        assertThat(retrievedWorker.getWorkerName().getValue()).isEqualTo("Name1");
    }


    @Test
    void retrievedFromWorkerListSuccess() throws WorkerNotFoundError {
        // mock empty worker list
        WorkerList.WorkerListName workerListName = new WorkerList.WorkerListName("bonjour-worker-list");
        WorkerList testWorkerList = givenAnEmptyWorkerList(workerListName);

        Worker.WorkerId testWorkerId = new Worker.WorkerId("test-107");
        Worker testWorker = new Worker(
                testWorkerId,
                new Worker.WorkerName("Name1"),
                new Worker.WorkerType("Type1"),
                new Worker.InputData("Input1"),
                new Worker.OutputData("Output1"),
                new Worker.WorkerServiceOriginalURI("test1.com"),
                new Worker.WorkerStatus(Worker.Status.FREE)
        );

        given(testWorkerList.retrieveWorkerById(testWorkerId)).willReturn(testWorker);

        Worker retrievedWorker = retrieveWorkerFromWorkerListService.retrieveWorkerFromWorkerList(testWorkerList, new RetrieveWorkerFromWorkerListQuery(testWorkerId));

        //repo called
        then(loadWorkerPort).should(times(0)).loadWorkerById(testWorkerId, workerListName);

        // get from repo and add to in-memory list
        then(testWorkerList).should(times(0)).addExistingWorkerToWorkList(retrievedWorker);
        assertThat(retrievedWorker.getWorkerId()).isEqualTo(testWorkerId);
        assertThat(retrievedWorker.getWorkerName().getValue()).isEqualTo("Name1");
    }

    private WorkerList givenAnEmptyWorkerList(WorkerList.WorkerListName workerListName) {
        WorkerList workerList = Mockito.mock(WorkerList.class);
        given(workerList.getWorkerListName()).willReturn(workerListName);
        return workerList;
    }



    @Test
    void retrievedFromRepositoryByTypeAndIdSuccess() throws WorkerNotFoundError {
        // mock empty worker list
        WorkerList.WorkerListName workerListName = new WorkerList.WorkerListName("bonjour-worker-list");
        WorkerList testWorkerList = givenAnEmptyWorkerList(workerListName);

        Worker.WorkerId testWorkerId = new Worker.WorkerId("test-107");
        Worker.WorkerType testWorkerType= new Worker.WorkerType("Type1");
        Worker.WorkerStatus testWorkerStatus = new Worker.WorkerStatus(Worker.Status.FREE);
        Worker testWorker = new Worker(
                testWorkerId,
                new Worker.WorkerName("Name1"),
                testWorkerType,
                new Worker.InputData("Input1"),
                new Worker.OutputData("Output1"),
                new Worker.WorkerServiceOriginalURI("test1.com"),
                testWorkerStatus
        );

        // not found in memory (list)
        given(testWorkerList.retrieveWorkerByTypeAndStatus(testWorkerType, testWorkerStatus)).willThrow(new WorkerNotFoundError());

        // repo
        given(loadWorkerPort.loadWorkerByStatusAndType(eq(workerListName), eq(testWorkerType), eq(testWorkerStatus)))
                .willReturn(testWorker);

        Worker retrievedWorker = retrieveWorkerFromWorkerListService.retrieveWorkerByTypeAndStatusFromWorkerList(testWorkerList, new RetrieveWorkerByStatusAndTypeFromWorkerListQuery(testWorkerStatus, testWorkerType));

        //repo called
        then(loadWorkerPort).should(times(1)).loadWorkerByStatusAndType(workerListName, testWorkerType, testWorkerStatus);

        // get from repo and add to in-memory list
        then(testWorkerList).should(times(1)).addExistingWorkerToWorkList(retrievedWorker);
        assertThat(retrievedWorker.getWorkerId()).isEqualTo(testWorkerId);
        assertThat(retrievedWorker.getWorkerName().getValue()).isEqualTo("Name1");
    }



    @Test
    void retrievedFromWorkerListByTypeAndIdSuccess() throws WorkerNotFoundError {
        // mock empty worker list
        WorkerList.WorkerListName workerListName = new WorkerList.WorkerListName("bonjour-worker-list");
        WorkerList testWorkerList = givenAnEmptyWorkerList(workerListName);

        Worker.WorkerId testWorkerId = new Worker.WorkerId("test-107");
        Worker.WorkerType testWorkerType= new Worker.WorkerType("Type1");
        Worker.WorkerStatus testWorkerStatus = new Worker.WorkerStatus(Worker.Status.FREE);
        Worker testWorker = new Worker(
                testWorkerId,
                new Worker.WorkerName("Name1"),
                testWorkerType,
                new Worker.InputData("Input1"),
                new Worker.OutputData("Output1"),
                new Worker.WorkerServiceOriginalURI("test1.com"),
                testWorkerStatus
        );

        given(testWorkerList.retrieveWorkerByTypeAndStatus(testWorkerType, testWorkerStatus)).willReturn(testWorker);

        Worker retrievedWorker = retrieveWorkerFromWorkerListService.retrieveWorkerByTypeAndStatusFromWorkerList(testWorkerList, new RetrieveWorkerByStatusAndTypeFromWorkerListQuery(testWorkerStatus, testWorkerType));

        //repo called
        then(loadWorkerPort).should(times(0)).loadWorkerByStatusAndType(workerListName, testWorkerType, testWorkerStatus);

        // get from repo and add to in-memory list
        then(testWorkerList).should(times(0)).addExistingWorkerToWorkList(retrievedWorker);
        assertThat(retrievedWorker.getWorkerId()).isEqualTo(testWorkerId);
        assertThat(retrievedWorker.getWorkerName().getValue()).isEqualTo("Name1");
    }

}

