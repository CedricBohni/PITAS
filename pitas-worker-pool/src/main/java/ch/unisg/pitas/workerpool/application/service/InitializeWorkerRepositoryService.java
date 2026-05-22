package ch.unisg.pitas.workerpool.application.service;

import ch.unisg.pitas.workerpool.application.port.out.LoadWorkerPort;
import ch.unisg.pitas.workerpool.application.port.out.WorkerAddedEvent;
import ch.unisg.pitas.workerpool.application.port.out.WorkerAddedEventPort;
import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerList;
import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service("InitializeWorkerRepositoryService")
public class InitializeWorkerRepositoryService {

    private static final Logger LOGGER = LogManager.getLogger(InitializeWorkerRepositoryService.class);

    private final LoadWorkerPort loadWorkerFromRepositoryPort;

    private final WorkerAddedEventPort workerAddedEventPort;

    @Autowired
    private WorkerList workerList;

    @EventListener(ApplicationReadyEvent.class)
    public void initializeWorkerRepository(){

        LOGGER.info("Initializing worker repository");

        try {
            WorkerList.WorkerListName workerListName = workerList.getWorkerListName();

            List<Worker> workers = loadWorkerFromRepositoryPort.loadWorkerByWorkerListName(workerListName);

            for(Worker worker : workers){
                workerList.addExistingWorkerToWorkList(worker);
                workerAddedEventPort.workerAdded(new WorkerAddedEvent(worker.getWorkerId(), worker.getWorkerType()));
            }

        } catch (WorkerNotFoundError e) {
            LOGGER.warn("No Workers in the repository");
        }
    }

}
