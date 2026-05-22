package ch.unisg.pitas.workerpool.domain;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class WorkerListTest {

    @Test
    void addWorkerToWorkerListSuccess() {
        WorkerList workerList = new WorkerList();
        Worker newWorker = workerList.addNewWorkerWithNameAndTypeAndWorkerServiceOriginalURI(new Worker.WorkerName("worker worker worker"),
            new Worker.WorkerType("kuckkuck"),new Worker.WorkerServiceOriginalURI("hihi"));

        assertThat(newWorker.getWorkerName().getValue()).isEqualTo("worker worker worker");
        assertThat(workerList.getListOfWorkers().getValue()).hasSize(1);
        assertThat(workerList.getListOfWorkers().getValue().get(0)).isEqualTo(newWorker);
    }

    @Test
    void retrieveWorkerByIdSuccess() throws WorkerNotFoundError {
        WorkerList workerList = new WorkerList();
        Worker newJob = workerList.addNewWorkerWithNameAndTypeAndWorkerServiceOriginalURI(new Worker.WorkerName("WUUUSSAAAA"),
            new Worker.WorkerType("UHUHU"),new Worker.WorkerServiceOriginalURI("huhu"));

        Worker retrievedWorker = null;
        try {
            retrievedWorker = workerList.retrieveWorkerById(newJob.getWorkerId());
        } catch (WorkerNotFoundError e) {
            throw new RuntimeException(e);
        }

        assertThat(retrievedWorker).isEqualTo(newJob);

    }

    @Test
    void retrieveWorkerByIdFails() {
        WorkerList workerList = new WorkerList();
        Worker newworker = workerList.addNewWorkerWithNameAndTypeAndWorkerServiceOriginalURI(new Worker.WorkerName("OHHNEIN"),
            new Worker.WorkerType("RUUUAARRRR"),new Worker.WorkerServiceOriginalURI("hahahaha"));

        Worker.WorkerId fakeId = new Worker.WorkerId("fake-id");

        WorkerNotFoundError thrown = Assertions.assertThrows(WorkerNotFoundError.class, () -> {
            workerList.retrieveWorkerById(fakeId);
        });
    }

    @Test
    void changeWorkerStatusSuccess() throws WorkerNotFoundError {
        WorkerList workerList = new WorkerList();
        Worker newworker = workerList.addNewWorkerWithNameAndTypeAndWorkerServiceOriginalURI(new Worker.WorkerName("Need update to Busy"),
            new Worker.WorkerType("hihi"),new Worker.WorkerServiceOriginalURI("hoho"));

        workerList.changeWorkerStatusToBusy(newworker.getWorkerId());

        assertThat(newworker.getWorkerStatus().getValue()).isEqualTo(Worker.Status.BUSY);

        workerList.changeWorkerStatusToUnavailable(newworker.getWorkerId());

        assertThat(newworker.getWorkerStatus().getValue()).isEqualTo(Worker.Status.UNAVAILABLE);

        workerList.changeWorkerStatusToFree(newworker.getWorkerId());

        assertThat(newworker.getWorkerStatus().getValue()).isEqualTo(Worker.Status.FREE);
    }

    @Test
    void changeWorkerStatusFailed() throws WorkerNotFoundError {
        WorkerList workerList = new WorkerList();
        Worker newworker = workerList.addNewWorkerWithNameAndTypeAndWorkerServiceOriginalURI(new Worker.WorkerName("Need update to Busy"),
            new Worker.WorkerType("hihi"),new Worker.WorkerServiceOriginalURI("hoho"));

        Worker.WorkerId fakeId = new Worker.WorkerId("fake-id");

        WorkerNotFoundError thrown1 = Assertions.assertThrows(WorkerNotFoundError.class, () -> {
            workerList.changeWorkerStatusToUnavailable(fakeId);
        });

        WorkerNotFoundError thrown2 = Assertions.assertThrows(WorkerNotFoundError.class, () -> {
            workerList.changeWorkerStatusToFree(fakeId);
        });

        WorkerNotFoundError thrown3 = Assertions.assertThrows(WorkerNotFoundError.class, () -> {
            workerList.changeWorkerStatusToBusy(fakeId);
        });
    }

    @Test
    void changeData() throws WorkerNotFoundError {
        WorkerList workerList = new WorkerList();
        Worker newworker = workerList.addNewWorkerWithNameAndTypeAndWorkerServiceOriginalURI(new Worker.WorkerName("I need new data"),
            new Worker.WorkerType("lulu"),new Worker.WorkerServiceOriginalURI("lolo"));

        Worker.InputData inputData = new Worker.InputData("random input");

        workerList.changeInputData(newworker.getWorkerId(), inputData);

        assertThat(newworker.getInputData().getValue()).isEqualTo(inputData.getValue());

        Worker.OutputData outputData = new Worker.OutputData("random output");

        workerList.changeOutputData(newworker.getWorkerId(), outputData);

        assertThat(newworker.getOutputData().getValue()).isEqualTo(outputData.getValue());
    }

    @Test
    void addExistingWorkerToWorkList() {
        WorkerList workerList = new WorkerList();

        Worker.WorkerId workerId = new Worker.WorkerId("id random 42");
        Worker.WorkerName workerName = new Worker.WorkerName("GAGA");
        Worker.WorkerType workerType = new Worker.WorkerType("haha");
        Worker.WorkerServiceOriginalURI workerServiceOriginalURI = new Worker.WorkerServiceOriginalURI("Dada");
        Worker.InputData inputData = new Worker.InputData("nana");
        Worker.OutputData outputData = new Worker.OutputData("mama");
        Worker.WorkerStatus workerStatus = new Worker.WorkerStatus(Worker.Status.BUSY);

        Worker newWorker = new Worker(workerId, workerName, workerType, inputData, outputData, workerServiceOriginalURI, workerStatus);

        workerList.addExistingWorkerToWorkList(newWorker);

        assertThat(newWorker.getWorkerId().getValue()).isEqualTo("id random 42");
        assertThat(workerList.getListOfWorkers().getValue()).hasSize(1);
        assertThat(workerList.getListOfWorkers().getValue().get(0)).isEqualTo(newWorker);
    }
}


