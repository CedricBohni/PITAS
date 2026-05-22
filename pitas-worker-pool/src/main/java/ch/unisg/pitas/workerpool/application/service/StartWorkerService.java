package ch.unisg.pitas.workerpool.application.service;


import ch.unisg.pitas.workerpool.application.port.in.StartWorkerCommand;
import ch.unisg.pitas.workerpool.application.port.in.StartWorkerUseCase;
import ch.unisg.pitas.workerpool.application.port.out.*;
import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerList;
import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@RequiredArgsConstructor
@Service("StartWorkerService")
public class StartWorkerService implements StartWorkerUseCase {


    @Autowired
    private WorkerList workerList;

    private final UpdateWorkerPort updateWorkerInRepositoryPort;

    private final WorkerStartedEventPort workerStartedEventPort;

    private final ExecuteWorkerPort executeWorkerQueryPort;

    private final LoadWorkerPort loadWorkerFromRepositoryPort;

    @Async("AsyncExecutor")
    @Override
    public void startWorker(StartWorkerCommand command) throws WorkerNotFoundError {

        Worker worker = null;
        try {
            worker = workerList.retrieveWorkerById(command.getWorkerId());
        } catch (WorkerNotFoundError e) {
            // Check if it is in the repo instead (not loaded) and add to current worker list
            worker = loadWorkerFromRepositoryPort.loadWorkerById(command.getWorkerId(), workerList.getWorkerListName());
            workerList.addExistingWorkerToWorkList(worker);
        }

        if (worker == null) {
            throw new WorkerNotFoundError();
        }

        boolean statusChanged = workerList.changeWorkerStatusToBusy(command.getWorkerId());

        workerStartedEventPort.workerStarted(new WorkerStartedEvent(command.getWorkerId(), command.getSchedulerId()));

        Worker.InputData inputData = command.getInputData();

        boolean inputAdded = false;

        if (inputData != null) {
            inputAdded = workerList.changeInputData(command.getWorkerId(), command.getInputData());
        }

        if (statusChanged && (inputData == null || inputAdded)) {

            worker = workerList.retrieveWorkerById(command.getWorkerId());
            updateWorkerInRepositoryPort.updateWorker(worker);

            executeWorkerQueryPort.executeWorker(workerList, worker, command.getSchedulerId());
        }
    }
}
