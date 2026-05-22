package ch.unisg.pitas.workerpool.application.service;



import ch.unisg.pitas.workerpool.application.port.in.AddNewWorkerToWorkerListCommand;

import ch.unisg.pitas.workerpool.application.port.in.AddNewWorkerToWorkerListUseCase;
import ch.unisg.pitas.workerpool.application.port.out.AddWorkerPort;
import ch.unisg.pitas.workerpool.application.port.out.WorkerAddedEventPort;
import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerList;
import ch.unisg.pitas.workerpool.application.port.out.WorkerListLock;
import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerList;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;


import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.*;

public class AddNewWorkerToWorkerListServiceTest {

    private final AddWorkerPort addWorkerPort = Mockito.mock(AddWorkerPort.class);
    private final WorkerListLock workerListLock = Mockito.mock(WorkerListLock.class);
    private final WorkerAddedEventPort workerAddedEventPort = Mockito.mock(WorkerAddedEventPort.class);
    private final AddNewWorkerToWorkerListService addNewWorkerToWorkerListService = new AddNewWorkerToWorkerListService(addWorkerPort,workerAddedEventPort, workerListLock);

    @Test
    void retrievingSucceeds() {
        Worker newWorker = givenAJobWithNameAndTypeAndCreditAndInput(new Worker.WorkerName("hola"),
            new Worker.WorkerType("hola-type"), new Worker.WorkerServiceOriginalURI("hola.com"));

        WorkerList.WorkerListName workerListName = new WorkerList.WorkerListName("hola-worker-list");

        WorkerList testWorkerList = givenAnEmptyWorkerList(workerListName);

        AddNewWorkerToWorkerListCommand addNewWorkerToWorkerListCommand = new AddNewWorkerToWorkerListCommand(newWorker.getWorkerName(), newWorker.getWorkerType(), newWorker.getWorkerServiceOriginalURI());

        givenAddingWillSucceed(testWorkerList, newWorker);

        String addedWorrkerId = addNewWorkerToWorkerListService.addNewWorkerToWorkerList(testWorkerList,addNewWorkerToWorkerListCommand);

        assertThat(addedWorrkerId).isNotNull();

        then(workerListLock).should().lockWorkerList(eq(testWorkerList.getWorkerListName()));

    }

    private WorkerList givenAnEmptyWorkerList(WorkerList.WorkerListName workerListName) {
        WorkerList workerList = Mockito.mock(WorkerList.class);
        given (workerList.getWorkerListName()).willReturn(workerListName);
        return workerList;
    }

    private void givenAddingWillSucceed(WorkerList workerList, Worker worker) {

        given(workerList.addNewWorkerWithNameAndTypeAndWorkerServiceOriginalURI(worker.getWorkerName(), worker.getWorkerType(), worker.getWorkerServiceOriginalURI()))
            .willReturn(worker);
    }

    private Worker givenAJobWithNameAndTypeAndCreditAndInput(Worker.WorkerName workerName, Worker.WorkerType workerType, Worker.WorkerServiceOriginalURI workerServiceOriginalURI){

        Worker worker = Mockito.mock(Worker.class);
        given(worker.getWorkerName()).willReturn(workerName);
        given(worker.getWorkerType()).willReturn(workerType);

        given(worker.getWorkerServiceOriginalURI()).willReturn(workerServiceOriginalURI);
        given(worker.getWorkerId()).willReturn(new Worker.WorkerId("1007"));
        return worker;
    }


}
