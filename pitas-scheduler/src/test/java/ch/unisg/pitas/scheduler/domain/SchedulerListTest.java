package ch.unisg.pitas.scheduler.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

public class SchedulerListTest {

    @Test
    void addNewSchedulerToSchedulerListSuccess() {
        SchedulerList schedulerList = new SchedulerList();
        Scheduler newScheduler = schedulerList.addNewSchedulerWithJobLocationAndType(
            new Scheduler.SchedulerJobLocation("Location tested"),
            new Scheduler.SchedulerType("Type tested"));

        assertThat(newScheduler.getSchedulerJobLocation().getValue()).isEqualTo("Location tested");
        assertThat(schedulerList.getListOfScheduler().getValue()).hasSize(1);
        assertThat(schedulerList.getListOfScheduler().getValue().get(0)).isEqualTo(newScheduler);
    }

    @Test
    void addNewSchedulerWithInputDataSuccess() {
        SchedulerList schedulerList = new SchedulerList();
        Scheduler newScheduler = schedulerList.addNewSchedulerWithJobLocationAndTypeAndInput(
            new Scheduler.SchedulerJobLocation("JobLocationWithInput"),
            new Scheduler.SchedulerType("TestType"),
            new Scheduler.SchedulerInputData("TestInput"));

        assertThat(newScheduler.getSchedulerJobLocation().getValue()).isEqualTo("JobLocationWithInput");
        assertThat(newScheduler.getSchedulerInputData().getValue()).isEqualTo("TestInput");
        assertThat(schedulerList.getListOfScheduler().getValue()).hasSize(1);
        assertThat(schedulerList.getListOfScheduler().getValue().get(0)).isEqualTo(newScheduler);
    }

    @Test
    void addExistingSchedulerSuccess() {
        SchedulerList schedulerList = new SchedulerList();

        Scheduler scheduler = new Scheduler(
            new Scheduler.SchedulerId("id123"),
            new Scheduler.SchedulerJobLocation("Test1"),
            new Scheduler.SchedulerType("FR"),
            new Scheduler.SchedulerStatus(Scheduler.Status.OPEN),
            new Scheduler.SchedulerInputData("input data"),
            new Scheduler.SchedulerOutputData("output data"),
            new Scheduler.Callback("https://callmebaby.ch/test"),
            new Scheduler.SchedulerWorkerId("WId")
        );

        schedulerList.addExistingSchedulerToSchedulerList(scheduler);

        assertThat(scheduler.getSchedulerId().getValue()).isEqualTo("id123");
        assertThat(schedulerList.getListOfScheduler().getValue()).hasSize(1);
        assertThat(schedulerList.getListOfScheduler().getValue().get(0)).isEqualTo(scheduler);
    }

    @Test
    void retrieveSchedulerSuccess() {
        SchedulerList schedulerList = new SchedulerList();
        Scheduler newScheduler = schedulerList.addNewSchedulerWithJobLocationAndType(
            new Scheduler.SchedulerJobLocation("Test JobLocation"),
            new Scheduler.SchedulerType("TestType"));

        Scheduler retrievedScheduler;
        try {
            retrievedScheduler = schedulerList.retrieveSchedulerById(newScheduler.getSchedulerId());
        } catch (SchedulerNotFoundError e) {
            throw new RuntimeException(e);
        }

        assertThat(retrievedScheduler).isEqualTo(newScheduler);
    }

    @Test
    void retrieveSchedulerFailure() {
        SchedulerList schedulerList = new SchedulerList();
        schedulerList.addNewSchedulerWithJobLocationAndType(
            new Scheduler.SchedulerJobLocation("Test JobLocation"),
            new Scheduler.SchedulerType("TestType"));

        Scheduler.SchedulerId fakeId = new Scheduler.SchedulerId("fake-id");

        SchedulerNotFoundError thrown = Assertions.assertThrows(SchedulerNotFoundError.class, () -> {
            schedulerList.retrieveSchedulerById(fakeId);
        });

        assertThat(thrown).isInstanceOf(SchedulerNotFoundError.class);
    }

    @Test
    void changeSchedulerStatusSuccess() {
        SchedulerList schedulerList = new SchedulerList();
        Scheduler newScheduler = schedulerList.addNewSchedulerWithJobLocationAndType(
            new Scheduler.SchedulerJobLocation("Test JobLocation"),
            new Scheduler.SchedulerType("TestType"));

        assertThat(newScheduler.getSchedulerStatus().getValue()).isEqualTo(Scheduler.Status.OPEN);
        assertThat(newScheduler.getSchedulerWorkerId()).isEqualTo(null);
        assertThat(newScheduler.getSchedulerOutputData()).isEqualTo(null);

        try {
             schedulerList.changeSchedulerStatusToAssigned(newScheduler.getSchedulerId(),
                new Scheduler.SchedulerWorkerId("TestWorkerId1"));

            assertThat(newScheduler.getSchedulerStatus().getValue()).isEqualTo(Scheduler.Status.ASSIGNED);
            assertThat(newScheduler.getSchedulerWorkerId().getValue()).isEqualTo("TestWorkerId1");
            assertThat(newScheduler.getSchedulerOutputData()).isEqualTo(null);

            schedulerList.changeSchedulerStatusToRunning(newScheduler.getSchedulerId(),
                new Scheduler.SchedulerWorkerId("TestWorkerId2"));

            assertThat(newScheduler.getSchedulerStatus().getValue()).isEqualTo(Scheduler.Status.RUNNING);
            assertThat(newScheduler.getSchedulerWorkerId().getValue()).isEqualTo("TestWorkerId2");
            assertThat(newScheduler.getSchedulerOutputData()).isEqualTo(null);

            schedulerList.changeSchedulerStatusToExecuted(newScheduler.getSchedulerId(),
                new Scheduler.SchedulerWorkerId("TestWorkerId3"),
                new Scheduler.SchedulerOutputData("TestOutputData"));

            assertThat(newScheduler.getSchedulerStatus().getValue()).isEqualTo(Scheduler.Status.EXECUTED);
            assertThat(newScheduler.getSchedulerWorkerId().getValue()).isEqualTo("TestWorkerId3");
            assertThat(newScheduler.getSchedulerOutputData().getValue()).isEqualTo("TestOutputData");

        } catch (SchedulerNotFoundError e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void changeSchedulerStatusFailure() {
        SchedulerList schedulerList = new SchedulerList();

        Scheduler scheduler = new Scheduler(
            new Scheduler.SchedulerId("id123"),
            new Scheduler.SchedulerJobLocation("Test1"),
            new Scheduler.SchedulerType("FR"),
            new Scheduler.SchedulerStatus(Scheduler.Status.OPEN),
            new Scheduler.SchedulerInputData("input data"),
            new Scheduler.SchedulerOutputData("output data"),
            new Scheduler.Callback("https://callmebaby.ch/test"),
            new Scheduler.SchedulerWorkerId("WId")
        );

        schedulerList.addExistingSchedulerToSchedulerList(scheduler);

        Scheduler.SchedulerId fakeId = new Scheduler.SchedulerId("fake-id");
        Scheduler.SchedulerWorkerId fakeWorkerId = new Scheduler.SchedulerWorkerId("fake-worker-id");

        SchedulerNotFoundError thrown = Assertions.assertThrows(SchedulerNotFoundError.class,
            () -> {schedulerList.changeSchedulerStatusToAssigned(fakeId, fakeWorkerId);});

        assertThat(thrown).isInstanceOf(SchedulerNotFoundError.class);
    }
}
