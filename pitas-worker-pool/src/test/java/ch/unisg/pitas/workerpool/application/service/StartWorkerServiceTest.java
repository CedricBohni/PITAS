package ch.unisg.pitas.workerpool.application.service;

import ch.unisg.pitas.workerpool.application.port.in.StartWorkerCommand;
import ch.unisg.pitas.workerpool.application.port.out.*;
import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerList;
import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.times;


public class StartWorkerServiceTest {

        private final WorkerList workerList = Mockito.mock(WorkerList.class);

        private final UpdateWorkerPort updateWorkerPort = Mockito.mock(UpdateWorkerPort.class);
        private final WorkerStartedEventPort workerStartedEventPort = Mockito.mock(WorkerStartedEventPort.class);
        private final ExecuteWorkerPort executeWorkerPort = Mockito.mock(ExecuteWorkerPort.class);
        private final LoadWorkerPort loadWorkerPort = Mockito.mock(LoadWorkerPort.class);
        private final StartWorkerService startWorkerService = new StartWorkerService(
            updateWorkerPort, workerStartedEventPort, executeWorkerPort, loadWorkerPort);

    @BeforeEach
    public void setUp() throws Exception {
        // Using reflection to manually inject the mocked workerList into StartWorkerService
        Field workerListField = StartWorkerService.class.getDeclaredField("workerList");
        workerListField.setAccessible(true);
        workerListField.set(startWorkerService, workerList);
    }

        @Test
        void startingSucceeds() throws WorkerNotFoundError {

            Worker worker = givenAWorkerWithIdAndInput(new Worker.WorkerId("987"), new Worker.InputData("9+3"));

            WorkerList.WorkerListName workerListName = new WorkerList.WorkerListName("pitas-worker-pool-tutors");

            given(workerList.getWorkerListName()).willReturn(workerListName);

            workerList.addExistingWorkerToWorkList(worker);

            StartWorkerCommand startWorkerCommand = new StartWorkerCommand(worker.getWorkerId(), worker.getInputData(), "schedulerId");

            givenRetrieveWorkerWillSucceed(workerList, worker);
            givenChangingInputWillSucceed(workerList, worker);
            givenChangingStatusWillSucceed(workerList, worker);

            startWorkerService.startWorker(startWorkerCommand);

            then(workerStartedEventPort).should(times(1))
                .workerStarted(any(WorkerStartedEvent.class));
            then(updateWorkerPort).should(times(1))
                .updateWorker(any(Worker.class));
            then(executeWorkerPort).should(times(1))
                .executeWorker(any(WorkerList.class), any(Worker.class), any(String.class));

        }

        private WorkerList givenAnEmptyWorkerList(WorkerList.WorkerListName workerListName) {
            WorkerList workerList = Mockito.mock(WorkerList.class);
            given (workerList.getWorkerListName()).willReturn(workerListName);
            return workerList;
        }

        private Worker givenAWorkerWithIdAndInput(Worker.WorkerId workerId, Worker.InputData inputData) {
            Worker worker = Mockito.mock(Worker.class);
            given(worker.getInputData()).willReturn(inputData);
            given(worker.getWorkerId()).willReturn(workerId);
            return worker;
        }

        private void givenRetrieveWorkerWillSucceed(WorkerList workerList, Worker worker) throws WorkerNotFoundError {

            given(workerList.retrieveWorkerById(worker.getWorkerId()))
                .willReturn(worker);
        }

        private void givenChangingStatusWillSucceed(WorkerList workerList, Worker worker) throws WorkerNotFoundError {

            given(workerList.changeWorkerStatusToBusy(worker.getWorkerId()))
                .willReturn(true);
        }

        private void givenChangingInputWillSucceed(WorkerList workerList, Worker worker) throws WorkerNotFoundError {

            given(workerList.changeInputData(worker.getWorkerId(), worker.getInputData()))
                .willReturn(true);
        }

}
