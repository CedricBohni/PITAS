package ch.unisg.pitas.scheduler.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SchedulerTest {

    @Test
    void testSchedulerInitialized() {
        Scheduler.SchedulerId schedulerId = new Scheduler.SchedulerId("testid_5678");
        Scheduler.SchedulerJobLocation jobLocation = new Scheduler.SchedulerJobLocation("Test Job Location");
        Scheduler.SchedulerType schedulerType = new Scheduler.SchedulerType("EN");
        Scheduler.SchedulerInputData inputData = new Scheduler.SchedulerInputData("Sample input data");
        Scheduler.SchedulerOutputData outputData = new Scheduler.SchedulerOutputData("Sample output data");
        Scheduler.SchedulerWorkerId workerId = new Scheduler.SchedulerWorkerId("Worker Id");
        Scheduler.Callback callback = new Scheduler.Callback("https://callmebaby.ch/test");
        Scheduler.SchedulerStatus schedulerStatus = new Scheduler.SchedulerStatus(Scheduler.Status.ASSIGNED);

        Scheduler scheduler = new Scheduler(schedulerId, jobLocation, schedulerType, schedulerStatus, inputData, outputData, callback, workerId);

        assertEquals(schedulerId, scheduler.getSchedulerId());
        assertEquals(jobLocation, scheduler.getSchedulerJobLocation());
        assertEquals(schedulerType, scheduler.getSchedulerType());
        assertEquals(inputData, scheduler.getSchedulerInputData());
        assertEquals(outputData, scheduler.getSchedulerOutputData());
        assertEquals(workerId, scheduler.getSchedulerWorkerId());
        assertEquals(schedulerStatus, scheduler.getSchedulerStatus());
    }

    @Test
    void testCreateSchedulerWithJobLocationAndType() {
        Scheduler.SchedulerType schedulerType = new Scheduler.SchedulerType("EN");
        Scheduler.SchedulerJobLocation jobLocation = new Scheduler.SchedulerJobLocation("JobLocation1");

        Scheduler scheduler = Scheduler.createSchedulerWithJobLocationAndType(jobLocation, schedulerType);

        assertNotNull(scheduler.getSchedulerId()); // any scheduler id / scheduler id that is randomly generated
        assertEquals(jobLocation, scheduler.getSchedulerJobLocation());
        assertEquals(schedulerType, scheduler.getSchedulerType());
        assertNull(scheduler.getSchedulerInputData());
        assertEquals(Scheduler.Status.OPEN, scheduler.getSchedulerStatus().getValue());
    }

    @Test
    void testCreateSchedulerWithJobLocationTypeAndInput() {
        Scheduler.SchedulerJobLocation jobLocation = new Scheduler.SchedulerJobLocation("Test Job Location");
        Scheduler.SchedulerType schedulerType = new Scheduler.SchedulerType("EN");
        Scheduler.SchedulerInputData inputData = new Scheduler.SchedulerInputData("Input Data Example");

        Scheduler scheduler = Scheduler.createSchedulerWithJobLocationAndTypeAndInput(jobLocation, schedulerType, inputData);

        assertNotNull(scheduler.getSchedulerId());
        assertEquals(jobLocation, scheduler.getSchedulerJobLocation());
        assertEquals(schedulerType, scheduler.getSchedulerType());
        assertEquals(inputData, scheduler.getSchedulerInputData());
        assertEquals(Scheduler.Status.OPEN, scheduler.getSchedulerStatus().getValue());
    }

    @Test
    void testCreateWithIdJobLocationTypeInputOutputStatusWorkerId() {
        Scheduler.SchedulerId schedulerId = new Scheduler.SchedulerId("id123");
        Scheduler.SchedulerJobLocation jobLocation = new Scheduler.SchedulerJobLocation("Test1");
        Scheduler.SchedulerType schedulerType = new Scheduler.SchedulerType("FR");
        Scheduler.SchedulerInputData inputData = new Scheduler.SchedulerInputData("input data");
        Scheduler.SchedulerOutputData outputData = new Scheduler.SchedulerOutputData("output data");
        Scheduler.SchedulerWorkerId workerId = new Scheduler.SchedulerWorkerId("WId");
        Scheduler.SchedulerStatus schedulerStatus = new Scheduler.SchedulerStatus(Scheduler.Status.OPEN);
        Scheduler.Callback callback = new Scheduler.Callback("https://callmebaby.ch/test");

        Scheduler scheduler = Scheduler.createWithIdJobLocationTypeInputOutputStatusWorkerIdCallback(schedulerId, jobLocation, schedulerType, inputData, outputData, schedulerStatus, workerId, callback);
        assertEquals(schedulerId, scheduler.getSchedulerId());
        assertEquals(jobLocation, scheduler.getSchedulerJobLocation());
        assertEquals(schedulerType, scheduler.getSchedulerType());
        assertEquals(inputData, scheduler.getSchedulerInputData());
        assertEquals(outputData, scheduler.getSchedulerOutputData());
        assertEquals(workerId, scheduler.getSchedulerWorkerId());
        assertEquals(schedulerStatus, scheduler.getSchedulerStatus());
    }



        @Test
        void testCreateSchedulerWithNullValues() {
            // schedulerJobLocation is null
            assertThrows(NullPointerException.class, () -> {
                Scheduler.createSchedulerWithJobLocationAndType(null, new Scheduler.SchedulerType("EN"));
            }, "Expected NullPointerException when schedulerJobLocation is null");

            // schedulerType is null
            assertThrows(NullPointerException.class, () -> {
                Scheduler.createSchedulerWithJobLocationAndType(new Scheduler.SchedulerJobLocation("JobLocation1"), null);
            }, "Expected NullPointerException when schedulerType is null");

        }
    }


