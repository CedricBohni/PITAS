package ch.unisg.pitas.workerpool.domain;
import ch.unisg.pitas.workerpool.domain.Worker;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WorkerTest {

    @Test
    void testWorkerInitializedByConstructor() {
        Worker.WorkerId workerId = new Worker.WorkerId("testid_5678");
        Worker.WorkerName workerName = new Worker.WorkerName("Test Worker");
        Worker.WorkerType workerType = new Worker.WorkerType("EN");
        Worker.WorkerServiceOriginalURI workerServiceOriginalURI = new Worker.WorkerServiceOriginalURI("http://worker-service-uri");
        Worker.InputData inputData = new Worker.InputData("Sample input data");
        Worker.OutputData outputData = new Worker.OutputData("Sample output data");
        Worker.WorkerStatus workerStatus = new Worker.WorkerStatus(Worker.Status.BUSY);

        Worker worker = new Worker(workerId, workerName, workerType, inputData, outputData, workerServiceOriginalURI, workerStatus);
        assertEquals(workerId, worker.getWorkerId());
        assertEquals(workerName, worker.getWorkerName());
        assertEquals(workerType, worker.getWorkerType());
        assertEquals(workerServiceOriginalURI, worker.getWorkerServiceOriginalURI());
        assertEquals(inputData, worker.getInputData());
        assertEquals(outputData, worker.getOutputData());
        assertEquals(workerStatus, worker.getWorkerStatus());
    }

    @Test
    void testWorkerStatusAfterInitialization() {
        Worker.WorkerId workerId = new Worker.WorkerId("workerId123");
        Worker.WorkerName workerName = new Worker.WorkerName("WorkerNameTest");
        Worker.WorkerType workerType = new Worker.WorkerType("WorkerTypeTest");
        Worker.WorkerServiceOriginalURI workerServiceOriginalURI = new Worker.WorkerServiceOriginalURI("worker-uri");
        Worker.InputData inputData = new Worker.InputData("InputTest");
        Worker.OutputData outputData = new Worker.OutputData("OutputTest");
        Worker.WorkerStatus workerStatus = new Worker.WorkerStatus(Worker.Status.UNAVAILABLE);

        Worker worker = new Worker(workerId, workerName, workerType, inputData, outputData, workerServiceOriginalURI, workerStatus);

        assertEquals(Worker.Status.UNAVAILABLE, worker.getWorkerStatus().getValue());
    }

    @Test
    void testCreateWorkerWithNameAndTypeAndWorkerServiceOriginalURI() {
        Worker.WorkerType workerType = new Worker.WorkerType("DE");
        Worker.WorkerName workerName = new Worker.WorkerName("Workername1");
        Worker.WorkerServiceOriginalURI workerServiceOriginalURI = new Worker.WorkerServiceOriginalURI("TestworkerServiceOriginalURI");

        Worker worker = Worker.createWorkerWithNameAndTypeAndWorkerServiceOriginalURI(workerName, workerType, workerServiceOriginalURI);

        assertNotNull(worker.getWorkerId()); // any worker id / worker id that is randomly generated
        assertEquals(workerName, worker.getWorkerName());
        assertEquals(workerType, worker.getWorkerType());
        assertEquals(workerServiceOriginalURI, worker.getWorkerServiceOriginalURI());
        assertEquals(Worker.Status.FREE, worker.getWorkerStatus().getValue());
    }

    @Test
    void testCreateWithIdNameUriTypeInputOutputStatusProvider() {
        Worker.WorkerId workerId = new Worker.WorkerId("testid_1234");
        Worker.WorkerType workerType = new Worker.WorkerType("DE");
        Worker.WorkerName workerName = new Worker.WorkerName("Workername1");
        Worker.WorkerServiceOriginalURI workerServiceOriginalURI = new Worker.WorkerServiceOriginalURI("TestworkerServiceOriginalURI");
        Worker.InputData inputData = new Worker.InputData("Input Data Example");
        Worker.OutputData outputData = new Worker.OutputData("Output Data Example");
        Worker.WorkerStatus workerStatus = new Worker.WorkerStatus(Worker.Status.BUSY);

        Worker worker = Worker.createWithIdNameUriTypeInputOutputStatusProvider(
            workerId, workerName, workerType, inputData, outputData, workerServiceOriginalURI, workerStatus);

        assertEquals(workerId, worker.getWorkerId());
        assertEquals(workerName, worker.getWorkerName());
        assertEquals(workerType, worker.getWorkerType());
        assertEquals(workerServiceOriginalURI, worker.getWorkerServiceOriginalURI());
        assertEquals(inputData, worker.getInputData());
        assertEquals(outputData, worker.getOutputData());
        assertEquals(workerStatus, worker.getWorkerStatus());
    }

    @Test
    void testSetWorkerStatus() {
        Worker.WorkerType workerType = new Worker.WorkerType("DE");
        Worker.WorkerName workerName = new Worker.WorkerName("Workername1");
        Worker.WorkerServiceOriginalURI workerServiceOriginalURI = new Worker.WorkerServiceOriginalURI("TestworkerServiceOriginalURI");

        Worker worker = Worker.createWorkerWithNameAndTypeAndWorkerServiceOriginalURI(workerName, workerType, workerServiceOriginalURI);

        Worker.WorkerStatus newStatus = new Worker.WorkerStatus(Worker.Status.BUSY);
        worker.setWorkerStatus(newStatus);
        assertEquals(newStatus, worker.getWorkerStatus());
    }

    @Test
    void testCreateWorkerWithNullValues() {
        assertThrows(NullPointerException.class, () -> {
            Worker.createWorkerWithNameAndTypeAndWorkerServiceOriginalURI(null, new Worker.WorkerType("DE"), new Worker.WorkerServiceOriginalURI("TestURI"));
        });

        assertThrows(NullPointerException.class, () -> {
            Worker.createWorkerWithNameAndTypeAndWorkerServiceOriginalURI(new Worker.WorkerName("Worker1"), null, new Worker.WorkerServiceOriginalURI("TestURI"));
        });
    }

}
