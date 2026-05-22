package ch.unisg.pitas.workerpool.domain;

import lombok.Getter;
import lombok.Value;
import org.springframework.stereotype.Component;

import java.util.LinkedList;
import java.util.List;


@Component
@Getter
public class WorkerList {

    @Getter
    private final WorkerListName workerListName;

    @Getter
    private final ListOfWorkers listOfWorkers;

    public WorkerList() {
        this.workerListName = new WorkerListName("pitas-workers-list");
        this.listOfWorkers = new ListOfWorkers(new LinkedList<>());
    }

    public Worker addNewWorkerWithNameAndTypeAndWorkerServiceOriginalURI(Worker.WorkerName name, Worker.WorkerType type, Worker.WorkerServiceOriginalURI workerServiceOriginalURI) {
        Worker newWorker = Worker.createWorkerWithNameAndTypeAndWorkerServiceOriginalURI(name, type, workerServiceOriginalURI);
        this.addNewWorkerToList(newWorker);

        return newWorker;
    }

    public boolean addExistingWorkerToWorkList(Worker existingWorker) {
        listOfWorkers.value.add(existingWorker);
        return true;
    }

    private void addNewWorkerToList(Worker newWorker) {
        listOfWorkers.value.add(newWorker);
    }

    public Worker retrieveWorkerById(Worker.WorkerId id)
        throws WorkerNotFoundError {

        for (Worker worker : listOfWorkers.value) {
            if (worker.getWorkerId().getValue().equalsIgnoreCase(id.getValue())) {
                return worker;
            }
        }
        throw new WorkerNotFoundError();
    }

    public Worker retrieveWorkerByTypeAndStatus(Worker.WorkerType type, Worker.WorkerStatus status)
        throws WorkerNotFoundError {
        if (listOfWorkers.value.isEmpty()) {
            throw new WorkerNotFoundError();
        }
        for (Worker worker : listOfWorkers.value) {
            if (worker.getWorkerType().getValue().equalsIgnoreCase(type.getValue()) && worker.getWorkerStatus().getValue().equals(status.getValue())) {
                return worker;
            }
        }
        throw new WorkerNotFoundError();
    }

    public boolean changeInputData(Worker.WorkerId id, Worker.InputData inputData)
        throws WorkerNotFoundError {
        Worker worker = retrieveWorkerById(id);
        worker.setInputData(inputData);
        return true;
    }

    public boolean changeOutputData(Worker.WorkerId id, Worker.OutputData outputData)
        throws WorkerNotFoundError {
        Worker worker = retrieveWorkerById(id);
        worker.setOutputData(outputData);
        return true;
    }

    public boolean changeWorkerStatusToBusy(Worker.WorkerId id)
        throws WorkerNotFoundError {
        return changeWorkerStatus(id, new Worker.WorkerStatus(Worker.Status.BUSY));
    }

    public boolean changeWorkerStatusToFree(Worker.WorkerId id)
        throws WorkerNotFoundError {
        return changeWorkerStatus(id, new Worker.WorkerStatus(Worker.Status.FREE));
    }

    public boolean changeWorkerStatusToUnavailable(Worker.WorkerId id) throws WorkerNotFoundError {
        return changeWorkerStatus(id, new Worker.WorkerStatus(Worker.Status.UNAVAILABLE));
    }

    private boolean changeWorkerStatus(Worker.WorkerId id, Worker.WorkerStatus status) throws WorkerNotFoundError {
        Worker worker = retrieveWorkerById(id);
        worker.setWorkerStatus(status);
        return true;
    }

    @Value
    public static class WorkerListName {
        private String value;
    }

    @Value
    public static class ListOfWorkers {
        private List<Worker> value;
    }
}
