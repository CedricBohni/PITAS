package ch.unisg.pitas.jobs.application.service;

import ch.unisg.pitas.jobs.application.port.in.AddNewJobToJobListCommand;
import ch.unisg.pitas.jobs.application.port.out.AddJobPort;
import ch.unisg.pitas.jobs.application.port.out.NewJobAddedEvent;
import ch.unisg.pitas.jobs.application.port.out.NewJobAddedEventPort;
import ch.unisg.pitas.jobs.application.port.out.JobListLock;
import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.*;

public class AddNewJobToJobListServiceTest {

    private final AddJobPort addJobPort = Mockito.mock(AddJobPort.class);
    private final JobListLock jobListLock = Mockito.mock(JobListLock.class);
    private final NewJobAddedEventPort newJobAddedEventPort = Mockito.mock(NewJobAddedEventPort.class);
    private final AddNewJobToJobListService addNewJobToJobListService = new AddNewJobToJobListService(
        newJobAddedEventPort, addJobPort, jobListLock);

    @Test
    void addingSucceeds() {

        Job newJob = givenAJobWithNameAndTypeAndCreditAndInput(new Job.JobName("test-job"),
            new Job.JobType("test-type"), new Job.JobCredit(5), new Job.InputData("1+1"));

        JobList.JobListName jobListName = new JobList.JobListName("pitas-jobs-tutors");

        JobList testJobList = givenAnEmptyJobList(jobListName);

        AddNewJobToJobListCommand addNewJobToJobListCommand = new AddNewJobToJobListCommand(newJob.getJobName(),
            null, newJob.getJobType(), newJob.getJobCredit(), newJob.getInputData());

        givenAddingWillSucceed(testJobList, newJob);

        String addedJobId = addNewJobToJobListService.addNewJobToJobList(testJobList,addNewJobToJobListCommand);

        assertThat(addedJobId).isNotNull();

        then(jobListLock).should().lockJobList(eq(testJobList.getJobListName()));
        then(newJobAddedEventPort).should(times(1))
            .publishNewJobAddedEvent(any(NewJobAddedEvent.class));

    }

    private JobList givenAnEmptyJobList(JobList.JobListName jobListName) {
        JobList jobList = Mockito.mock(JobList.class);
        given (jobList.getJobListName()).willReturn(jobListName);
        return jobList;
    }

    private Job givenAJobWithNameAndTypeAndCreditAndInput(Job.JobName jobName, Job.JobType jobType, Job.JobCredit jobCredit,
                                                  Job.InputData inputData) {
        Job job = Mockito.mock(Job.class);
        given(job.getJobName()).willReturn(jobName);
        given(job.getJobType()).willReturn(jobType);
        given(job.getJobCredit()).willReturn(jobCredit);
        given(job.getInputData()).willReturn(inputData);
        given(job.getJobId()).willReturn(new Job.JobId("123"));
        return job;
    }

    private void givenAddingWillSucceed(JobList jobList, Job job) {

        given(jobList.addNewJobWithNameAndTypeAndCreditAndInput(job.getJobName(), job.getJobType(),job.getJobCredit(), job.getInputData()))
            .willReturn(job);
    }

}
