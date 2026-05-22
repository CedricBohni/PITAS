package ch.unisg.pitas.workerpool.application.service;

import ch.unisg.pitas.workerpool.application.port.in.AddNewWorkerToWorkerListCommand;
import ch.unisg.pitas.workerpool.application.port.in.AddNewWorkerToWorkerListUseCase;
import ch.unisg.pitas.workerpool.application.port.out.AddWorkerPort;
import ch.unisg.pitas.workerpool.application.port.out.WorkerAddedEvent;
import ch.unisg.pitas.workerpool.application.port.out.WorkerAddedEventPort;
import ch.unisg.pitas.workerpool.application.port.out.WorkerListLock;
import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerList;
import ch.unisg.pitas.workerpool.domain.WorkerNotCreatedError;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Transactional
@Service("AddNewWorkerToWorkerListService")
public class AddNewWorkerToWorkerListService implements AddNewWorkerToWorkerListUseCase {

    private final AddWorkerPort addWorkerToRepositoryPort;

    private final WorkerAddedEventPort workerAddedEventPort;

    @Autowired
    private final WorkerListLock workerListLock;

    @Override
    public String addNewWorkerToWorkerList(WorkerList workerList, AddNewWorkerToWorkerListCommand command) {

        workerListLock.lockWorkerList(workerList.getWorkerListName());
        Worker newWorker;

        try {
            if (command.getWorkerName().getValue() != null && command.getWorkerType().getValue() != null && command.getWorkerServiceOriginalURI().getValue() != null) {
                newWorker = workerList.addNewWorkerWithNameAndTypeAndWorkerServiceOriginalURI(command.getWorkerName(), command.getWorkerType(),
                    command.getWorkerServiceOriginalURI());
            } else {
                throw new WorkerNotCreatedError();
            }

            addWorkerToRepositoryPort.addWorker(newWorker);

            workerListLock.releaseWorkerList(workerList.getWorkerListName());

            if (newWorker != null) {

                workerAddedEventPort.workerAdded(new WorkerAddedEvent(newWorker.getWorkerId(), newWorker.getWorkerType()));

                return newWorker.getWorkerId().getValue();
            }
            throw new WorkerNotCreatedError();

        } catch (WorkerNotCreatedError e) {
            throw new RuntimeException(e);
        }

    }
}
