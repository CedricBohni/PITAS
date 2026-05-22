package ch.unisg.pitas.workerpool.application.handler;


import ch.unisg.pitas.workerpool.application.port.in.WorkerExecutedEvent;
import ch.unisg.pitas.workerpool.application.port.in.WorkerExecutedEventHandler;
import ch.unisg.pitas.workerpool.application.port.out.UpdateWorkerPort;
import ch.unisg.pitas.workerpool.application.port.out.WorkerFinishedEvent;
import ch.unisg.pitas.workerpool.application.port.out.WorkerFinshedEventPort;
import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerList;
import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Transactional
public class WorkerExecutedHandler implements WorkerExecutedEventHandler {

    @Autowired
    private WorkerList workerList;

    private final UpdateWorkerPort updateWorkerInRepositoryPort;

    private final WorkerFinshedEventPort finishedEventPort;

    private static final Logger logger = LogManager.getLogger(WorkerExecutedHandler.class);


    @Override
    public void handleWorkerExecuted(WorkerExecutedEvent workerExecutedEvent) throws WorkerNotFoundError {
        logger.info("Worker finished: {}", workerExecutedEvent);

        try {

            workerList.changeWorkerStatusToFree(workerExecutedEvent.getWorkerId());
            workerList.changeOutputData(workerExecutedEvent.getWorkerId(), workerExecutedEvent.getOutputData());
            //Save Output

            Worker worker = workerList.retrieveWorkerById(workerExecutedEvent.getWorkerId());
            updateWorkerInRepositoryPort.updateWorker(worker);

            logger.info("Worker successfully saved: {}", worker.getOutputData());

            if (worker != null) {
                finishedEventPort.workerFinished(new WorkerFinishedEvent(worker.getWorkerId(), worker.getOutputData(), workerExecutedEvent.getSchedulerId()));
            }
        } catch (WorkerNotFoundError e) {
            throw new WorkerNotFoundError();
        }

    }
}
