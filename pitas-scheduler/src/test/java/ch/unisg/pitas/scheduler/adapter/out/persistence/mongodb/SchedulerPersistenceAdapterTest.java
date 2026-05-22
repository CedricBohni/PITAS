package ch.unisg.pitas.scheduler.adapter.out.persistence.mongodb;

import ch.unisg.pitas.scheduler.adapter.out.persistence.mongodb.persistence.mongodb.MongoSchedulerDocument;
import ch.unisg.pitas.scheduler.adapter.out.persistence.mongodb.persistence.mongodb.SchedulerPersistenceAdapter;
import ch.unisg.pitas.scheduler.adapter.out.persistence.mongodb.persistence.mongodb.SchedulerMapper;

import ch.unisg.pitas.scheduler.adapter.out.persistence.mongodb.persistence.mongodb.SchedulerRepository;
import ch.unisg.pitas.scheduler.domain.Scheduler;
import ch.unisg.pitas.scheduler.domain.SchedulerList;
import ch.unisg.pitas.scheduler.domain.SchedulerNotFoundError;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.AutoConfigureDataMongo;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@AutoConfigureDataMongo
@Import({SchedulerPersistenceAdapter.class, SchedulerMapper.class})
public class SchedulerPersistenceAdapterTest {

    @Autowired
    private SchedulerRepository schedulerRepository;

    @Autowired
    private SchedulerPersistenceAdapter adapterUnderTest;

    @Test
    void addsNewScheduler() {

        String testSchedulerId = UUID.randomUUID().toString();
        String testJobLocation = "its me";
        String testJobType = "type of test";
        String testInput = "input for test";
        String testOutput = null;
        Scheduler.Status testStatus = Scheduler.Status.OPEN;
        String testWorkerId = null;
        String callback = "https://callmebaby.ch/test";
        String testSchedulerListName = "pitas-scheduler-tutors";

        Scheduler testScheduler = new Scheduler(
            new Scheduler.SchedulerId(testSchedulerId),
            new Scheduler.SchedulerJobLocation(testJobLocation),
            new Scheduler.SchedulerType(testJobType),
            new Scheduler.SchedulerStatus(testStatus),
            new Scheduler.SchedulerInputData(testInput),
            new Scheduler.SchedulerOutputData(testOutput),
            new Scheduler.Callback(callback),
            new Scheduler.SchedulerWorkerId(testWorkerId)
            );
        adapterUnderTest.addScheduler(testScheduler);

        MongoSchedulerDocument retrievedDoc = schedulerRepository.findBySchedulerId(testSchedulerId,testSchedulerListName);

        assertThat(retrievedDoc.schedulerId).isEqualTo(testSchedulerId);
        assertThat(retrievedDoc.schedulerType).isEqualTo(testJobType);
        assertThat(retrievedDoc.schedulerListName).isEqualTo(testSchedulerListName);

    }

    @Test
    void retrievesScheduler() {

        String testSchedulerId = UUID.randomUUID().toString();
        String testJobLocation = "its not me";
        String testJobType = "test type";
        String testInput = "test input";
        String testOutput = "Thats my output";
        String testStatus = Scheduler.Status.EXECUTED.toString();
        String testWorkerId = "I don't work";
        String callback = "https://callmebaby.ch/test";
        String testSchedulerListName = "pitas-scheduler-tutors";

        MongoSchedulerDocument mongoScheduler = new MongoSchedulerDocument(testSchedulerId, testJobLocation, testJobType,
            testInput, testOutput, testStatus, testWorkerId,callback, testSchedulerListName);
        schedulerRepository.insert(mongoScheduler);

        try {
        Scheduler retrievedScheduler = adapterUnderTest.loadScheduler(new Scheduler.SchedulerId(testSchedulerId),
            new SchedulerList.SchedulerListName(testSchedulerListName));
            assertThat(retrievedScheduler.getSchedulerId().getValue()).isEqualTo(testSchedulerId);
            assertThat(retrievedScheduler.getSchedulerType().getValue()).isEqualTo(testJobType);
            assertThat(retrievedScheduler.getSchedulerStatus().getValue()).isEqualTo(Scheduler.Status.valueOf(testStatus));
        } catch (SchedulerNotFoundError e) {
            System.out.println(e);
        }
    }

}
