package ch.unisg.pitas.scheduler.application.service;

import ch.unisg.pitas.scheduler.application.port.in.AddNewJobToSchedulerListCommand;
import ch.unisg.pitas.scheduler.application.port.out.*;
import ch.unisg.pitas.scheduler.domain.Scheduler;
import ch.unisg.pitas.scheduler.domain.SchedulerList;
import ch.unisg.pitas.scheduler.domain.SchedulerNotFoundError;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.*;

public class AddNewJobToSchedulerListServiceTest {

    private final FindWorkerForSchedulerQueryPort findWorkerForSchedulerQueryPort = Mockito.mock(FindWorkerForSchedulerQueryPort.class);
    private final AddSchedulerPort addSchedulerPort = Mockito.mock(AddSchedulerPort.class);
    private final LoadSchedulerPort loadSchedulerPort = Mockito.mock(LoadSchedulerPort.class);
    private final UpdateSchedulerPort updateSchedulerPort = Mockito.mock(UpdateSchedulerPort.class);
    private final AddNewJobToSchedulerListService addNewJobToSchedulerListService = new AddNewJobToSchedulerListService(
        addSchedulerPort, findWorkerForSchedulerQueryPort, loadSchedulerPort, updateSchedulerPort);

    @Test
    void addingSucceeds() {
        try {

            Scheduler newScheduler = givenASchedulerWithLocationAndTypeAndInput(new Scheduler.SchedulerJobLocation("test-job"),
                new Scheduler.SchedulerType("test-type"), new Scheduler.SchedulerInputData("1+1"));

            SchedulerList.SchedulerListName schedulerListName = new SchedulerList.SchedulerListName("pitas-scheduler-tutors");

            SchedulerList testSchedulerList = givenAnEmptySchedulerList(schedulerListName);

            AddNewJobToSchedulerListCommand addNewJobToSchedulerListCommand = new AddNewJobToSchedulerListCommand(
                newScheduler.getSchedulerJobLocation(), newScheduler.getSchedulerType(), newScheduler.getSchedulerInputData(), null);


            givenFindExistingWillFail(schedulerListName, newScheduler);


            givenAddingWillSucceed(testSchedulerList, newScheduler);

            Scheduler.SchedulerId addedJobId = addNewJobToSchedulerListService.addNewJobToSchedulerList(testSchedulerList, addNewJobToSchedulerListCommand);

            assertThat(addedJobId).isNotNull();

            then(addSchedulerPort).should(times(1))
                .addScheduler(any(Scheduler.class));
            then(findWorkerForSchedulerQueryPort).should(times(1))
                .publishFindWorkerForSchedulerQuery(any(FindWorkerForSchedulerQuery.class));

        } catch (SchedulerNotFoundError e) {
            throw new RuntimeException("Unexpected exception in test setup", e);
        }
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

    private void givenAddingWillSucceed(SchedulerList schedulerList, Scheduler scheduler) {
        given(schedulerList.addNewSchedulerWithJobLocationAndTypeAndInput(scheduler.getSchedulerJobLocation(), scheduler.getSchedulerType(),scheduler.getSchedulerInputData()))
            .willReturn(scheduler);
    }

    private void givenFindExistingWillFail(SchedulerList.SchedulerListName schedulerList, Scheduler scheduler) throws SchedulerNotFoundError {
        given(loadSchedulerPort.loadScheduler(any(Scheduler.SchedulerId.class),eq(schedulerList))).willThrow(new SchedulerNotFoundError());
    }

}
