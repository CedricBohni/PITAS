package ch.unisg.pitas.workerpool.application.service;

import ch.unisg.pitas.workerpool.application.port.in.RetrieveWorkerByStatusAndTypeFromWorkerListQuery;
import ch.unisg.pitas.workerpool.application.port.in.RetrieveWorkerFromWorkerListQuery;
import ch.unisg.pitas.workerpool.application.port.in.RetrieveWorkerFromWorkerListUseCase;
import ch.unisg.pitas.workerpool.application.port.out.LoadWorkerPort;
import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerList;
import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Transactional
@Service("RetrieveWorkerFromWorkerListService")
public class RetrieveWorkerFromWorkerListService implements RetrieveWorkerFromWorkerListUseCase {

    private static final Logger logger = LogManager.getLogger(RetrieveWorkerFromWorkerListService.class);

    private final LoadWorkerPort loadWorkerFromRepositoryPort;

    @Override
    public Worker retrieveWorkerFromWorkerList(WorkerList workerList, RetrieveWorkerFromWorkerListQuery query) throws WorkerNotFoundError {

        // Check if it is in the worker list in memory
        try {
            Worker worker = workerList.retrieveWorkerById(query.getWorkerId());
            return worker;
        } catch (WorkerNotFoundError e) {
            // Check if it is in the repo instead (not loaded) and add to current worker list
            Worker worker = loadWorkerFromRepositoryPort.loadWorkerById(query.getWorkerId(), workerList.getWorkerListName());
            workerList.addExistingWorkerToWorkList(worker);
            return worker;
        }
    }

    @Override
    public Worker retrieveWorkerByTypeAndStatusFromWorkerList(WorkerList workerList, RetrieveWorkerByStatusAndTypeFromWorkerListQuery query) throws WorkerNotFoundError {
        // Check if it is in the worker list in memory
        logger.info("Looking for a Worker with Type: {} and Status: {}", query.getWorkerType(), query.getWorkerStatus());

        try {
            Worker worker = workerList.retrieveWorkerByTypeAndStatus(query.getWorkerType(), query.getWorkerStatus());
            return worker;
        } catch (WorkerNotFoundError e) {

            logger.info("Looking for a Worker in Repository");
            // Check if it is in the repo instead (not loaded) and add to current worker list
            Worker worker = loadWorkerFromRepositoryPort.loadWorkerByStatusAndType(workerList.getWorkerListName(), query.getWorkerType(), query.getWorkerStatus());
            workerList.addExistingWorkerToWorkList(worker);

            logger.info("Found Worker in Repository: {}", worker.getWorkerName());

            return worker;
        }
    }
}
