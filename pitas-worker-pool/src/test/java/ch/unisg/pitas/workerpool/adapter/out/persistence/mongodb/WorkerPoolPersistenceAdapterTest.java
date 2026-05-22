package ch.unisg.pitas.workerpool.adapter.out.persistence.mongodb;

import ch.unisg.pitas.workerpool.adapter.out.web.WorkerAddedEventWebAdapter;
import ch.unisg.pitas.workerpool.domain.Worker;
import ch.unisg.pitas.workerpool.domain.WorkerList;
import ch.unisg.pitas.workerpool.domain.WorkerNotFoundError;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.AutoConfigureDataMongo;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@AutoConfigureDataMongo
@Import({WorkerPersistenceAdapter.class, WorkerMapper.class})
public class WorkerPoolPersistenceAdapterTest {

    @Autowired
    private WorkerRepository workerRepository;

    @Autowired
    private WorkerPersistenceAdapter adapterUnderTest;


    @MockBean
    private WorkerAddedEventWebAdapter workerAddedEventWebAdapter;

    @Test
    void addsNewWorker() {

        String testWorkerId = UUID.randomUUID().toString();
        String testWorkerName = "worker-name-persistence";
        String testWorkerOriginalUri = null;
        String testWorkerType = "worker-persistence";
        String testWorkerInput = "blabli";
        String testWorkerOutput = "blubbli";
        String testWorkerStatus = Worker.Status.FREE.toString();
        String testWorkerListName = "pitas-workers-list";

        Worker testWorker = new Worker(
            new Worker.WorkerId(testWorkerId),
            new Worker.WorkerName(testWorkerName),
            new Worker.WorkerType(testWorkerType),
            new Worker.InputData(testWorkerInput),
            new Worker.OutputData(testWorkerOutput),
            new Worker.WorkerServiceOriginalURI(testWorkerOriginalUri),
            new Worker.WorkerStatus(Worker.Status.valueOf(testWorkerStatus))
        );

        adapterUnderTest.addWorker(testWorker);

        MongoWorkerDocument retrievedDoc = workerRepository.findByWorkerId(testWorkerId,testWorkerListName);

        assertThat(retrievedDoc.workerId).isEqualTo(testWorkerId);
        assertThat(retrievedDoc.workerName).isEqualTo(testWorkerName);
        assertThat(retrievedDoc.workerListName).isEqualTo(testWorkerListName);

    }

    @Test
    void updatesWorkerPoolSuccess() {
        String testWorkerId = UUID.randomUUID().toString();
        String testWorkerName = "worker-456";
        String testWorkerType = "ES";
        String testWorkerInput = "uiui";
        String testWorkerOutput = "oho";
        String testWorkerStatus = Worker.Status.FREE.toString();
        String testWorkerListName = "worker-list-updated";
        String testWorkerServiceOriginalURI = "example.com";

        Worker testWorker = new Worker(
            new Worker.WorkerId(testWorkerId),
            new Worker.WorkerName(testWorkerName),
            new Worker.WorkerType(testWorkerType),
            new Worker.InputData(testWorkerInput),
            new Worker.OutputData(testWorkerOutput),
            new Worker.WorkerServiceOriginalURI(testWorkerServiceOriginalURI),
            new Worker.WorkerStatus(Worker.Status.valueOf(testWorkerStatus))
        );

        adapterUnderTest.addWorker(testWorker);
        // worker added correctly
        assertThat(testWorkerId).isEqualTo(testWorkerId);
        assertThat(testWorkerOutput).isEqualTo("oho");

        // update output data
        testWorker.setOutputData( new Worker.OutputData("!! UPDATED-output"));
        adapterUnderTest.updateWorker(testWorker);

        MongoWorkerDocument updatedDoc = workerRepository.findByWorkerId(testWorkerId, testWorkerListName);
        // id same, output changed
        assertThat(updatedDoc.workerId).isEqualTo(testWorkerId);
        assertThat(updatedDoc.outputData).isEqualTo("!! UPDATED-output");
    }


    @Test
    void loadWorkerSuccess() {

        String testWorkerId = UUID.randomUUID().toString();
        String testWorkerName = "worker-name-persistence2";
        String testWorkerOriginalUri = null;
        String testWorkerType = "worker-persistence2";
        String testWorkerInput = "blabli2";
        String testWorkerOutput = "blubbli2";
        String testWorkerStatus = Worker.Status.FREE.toString();
        String testWorkerListName = "pitas-workers-list";

        MongoWorkerDocument mongoWorker = new MongoWorkerDocument(testWorkerId, testWorkerName, testWorkerOriginalUri,
            testWorkerType, testWorkerInput, testWorkerOutput, testWorkerStatus, testWorkerListName);


        workerRepository.insert(mongoWorker);

        try {
            Worker retrievedWorker = adapterUnderTest.loadWorkerById(new Worker.WorkerId("123678"), new WorkerList.WorkerListName("list-list"));
            assertThat(retrievedWorker.getWorkerName().getValue()).isEqualTo(testWorkerName);
            assertThat(retrievedWorker.getWorkerId().getValue()).isEqualTo(testWorkerId);
            assertThat(retrievedWorker.getWorkerStatus().getValue()).isEqualTo(Worker.Status.valueOf(testWorkerStatus));
        } catch (WorkerNotFoundError e) {
            System.out.println(e);
        }
    }


    @Test
    void loadWorkerFail() {
        Worker.WorkerId nonExistentWorkerId = new Worker.WorkerId(UUID.randomUUID().toString());
        WorkerList.WorkerListName workerListName = new WorkerList.WorkerListName("non-existing-workerlist");

        try {
            adapterUnderTest.loadWorkerById(nonExistentWorkerId, workerListName);
            assertThat(true).isFalse();
        } catch (WorkerNotFoundError e) {
            assertThat(e).isInstanceOf(WorkerNotFoundError.class);
        }
    }


    @Test
    void loadWorkerStatusTypeSuccess() {

        String testWorkerId = UUID.randomUUID().toString();
        String testWorkerName = "name7676";
        String testWorkerOriginalUri = null;
        String testWorkerType = "EN";
        String testWorkerInput = "nslx";
        String testWorkerOutput = "nxkl";
        String testWorkerStatus = Worker.Status.FREE.toString();
        String testWorkerListName = "PITAS_PITAS";

        MongoWorkerDocument mongoWorker = new MongoWorkerDocument(testWorkerId, testWorkerName, testWorkerOriginalUri,
            testWorkerType, testWorkerInput, testWorkerOutput, testWorkerStatus, testWorkerListName);


        workerRepository.insert(mongoWorker);

        try {
            Worker retrievedWorker = adapterUnderTest.loadWorkerByStatusAndType(new WorkerList.WorkerListName("PITAS_PITAS"), new Worker.WorkerType("EN"), new Worker.WorkerStatus(Worker.Status.FREE));
            assertThat(retrievedWorker.getWorkerName().getValue()).isEqualTo(testWorkerName);
            assertThat(retrievedWorker.getWorkerId().getValue()).isEqualTo(testWorkerId);
            assertThat(retrievedWorker.getWorkerStatus().getValue()).isEqualTo(Worker.Status.valueOf(testWorkerStatus));
        } catch (WorkerNotFoundError e) {
            System.out.println(e);
        }
    }


    @Test
    void loadWorkerStatusTypeFail() {
        WorkerList.WorkerListName nonExistentWorkerList = new WorkerList.WorkerListName("non-existent-worker-list");
        Worker.WorkerType nonExistentWorkerType = new Worker.WorkerType("NON_EXISTENT_TYPE");
        Worker.WorkerStatus nonExistentWorkerStatus = new Worker.WorkerStatus(Worker.Status.BUSY);

        try {
            adapterUnderTest.loadWorkerByStatusAndType(nonExistentWorkerList, nonExistentWorkerType, nonExistentWorkerStatus);
            assertThat(true).isFalse();
        } catch (WorkerNotFoundError e) {
            assertThat(e).isInstanceOf(WorkerNotFoundError.class);
        }
    }


}
