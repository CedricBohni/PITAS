package ch.unisg.pitas.scheduler.application.service;

import ch.unisg.pitas.scheduler.application.port.in.AssignWorkerToSchedulerCommand;
import ch.unisg.pitas.scheduler.application.port.out.*;
import ch.unisg.pitas.scheduler.domain.Scheduler;
import ch.unisg.pitas.scheduler.domain.SchedulerList;
import ch.unisg.pitas.scheduler.domain.SchedulerNotFoundError;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.mockito.BDDMockito.*;

public class AssignWorkerToSchedulerServiceTest {

    private final JobAssignedEventPort jobAssignedEventPort = Mockito.mock(JobAssignedEventPort.class);
    private final WorkerAssignedEventPort workerAssignedEventPort = Mockito.mock(WorkerAssignedEventPort.class);
    private final UpdateSchedulerPort updateSchedulerPort = Mockito.mock(UpdateSchedulerPort.class);
    private final StartAuctionEventPort startAuctionEventPort = Mockito.mock(StartAuctionEventPort.class);


    private final AssignWorkerToSchedulerService assignWorkerToSchedulerService = new AssignWorkerToSchedulerService(
        jobAssignedEventPort, workerAssignedEventPort, updateSchedulerPort, startAuctionEventPort);

    @Test
    void assigningSucceeds() throws Exception {

        Scheduler newScheduler = givenASchedulerWithLocationAndTypeAndInput(new Scheduler.SchedulerJobLocation("test-job-open"),
            new Scheduler.SchedulerType("worker"), new Scheduler.SchedulerInputData("34+12"));

        SchedulerList.SchedulerListName schedulerListName = new SchedulerList.SchedulerListName("pitas-scheduler-tutors");

        SchedulerList testSchedulerList = givenAnEmptySchedulerList(schedulerListName);

        Scheduler.SchedulerWorkerId workerId = new Scheduler.SchedulerWorkerId("I can do this");

        AssignWorkerToSchedulerCommand assignWorkerToSchedulerCommand = new AssignWorkerToSchedulerCommand(
            newScheduler,workerId);

        givenChangeWillSucceed(testSchedulerList, newScheduler, workerId);

        givenRetrieveWillSucceed(testSchedulerList, newScheduler);

        assignWorkerToSchedulerService.assignWorker(testSchedulerList,assignWorkerToSchedulerCommand);

        then(updateSchedulerPort).should(times(1))
            .updateScheduler(any(Scheduler.class));

        then(jobAssignedEventPort).should(times(1))
            .publishJobAssignedEvent(any(JobAssignedEvent.class));

        then(workerAssignedEventPort).should(times(1))
            .publishWorkerAssignedEvent(any(WorkerAssignedEvent.class));
    }

    private SchedulerList givenAnEmptySchedulerList(SchedulerList.SchedulerListName schedulerListName) {
        SchedulerList schedulerList = Mockito.mock(SchedulerList.class);
        given (schedulerList.getSchedulerListName()).willReturn(schedulerListName);
        return schedulerList;
    }

    private Scheduler givenASchedulerWithLocationAndTypeAndInput(Scheduler.SchedulerJobLocation jobLocation,
                                                                 Scheduler.SchedulerType schedulerType,
                                                                 Scheduler.SchedulerInputData inputData) {
        Scheduler scheduler = Mockito.mock(Scheduler.class);
        given(scheduler.getSchedulerJobLocation()).willReturn(jobLocation);
        given(scheduler.getSchedulerType()).willReturn(schedulerType);
        given(scheduler.getSchedulerInputData()).willReturn(inputData);
        given(scheduler.getSchedulerId()).willReturn(new Scheduler.SchedulerId("42"));
        return scheduler;
    }

    private void givenChangeWillSucceed(SchedulerList schedulerList, Scheduler scheduler, Scheduler.SchedulerWorkerId workerId) throws SchedulerNotFoundError {
        given(schedulerList.retrieveSchedulerById(scheduler.getSchedulerId()))
            .willReturn(scheduler);
        given(schedulerList.changeSchedulerStatusToAssigned(scheduler.getSchedulerId(), workerId))
            .willReturn(true);
    }

    private void givenRetrieveWillSucceed(SchedulerList schedulerList, Scheduler scheduler) throws SchedulerNotFoundError {
        given(schedulerList.retrieveSchedulerById(scheduler.getSchedulerId()))
            .willReturn(scheduler);
    }

}
