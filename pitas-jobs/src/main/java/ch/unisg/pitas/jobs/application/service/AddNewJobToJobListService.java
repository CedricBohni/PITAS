package ch.unisg.pitas.jobs.application.service;

import ch.unisg.pitas.jobs.application.port.in.AddNewJobToJobListCommand;
import ch.unisg.pitas.jobs.application.port.in.AddNewJobToJobListUseCase;
import ch.unisg.pitas.jobs.application.port.out.AddJobPort;
import ch.unisg.pitas.jobs.application.port.out.JobListLock;
import ch.unisg.pitas.jobs.application.port.out.NewJobAddedEvent;
import ch.unisg.pitas.jobs.application.port.out.NewJobAddedEventPort;
import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Transactional
@Service("AddNewJobToJobList")
public class AddNewJobToJobListService implements AddNewJobToJobListUseCase {

    private final NewJobAddedEventPort newJobAddedEventPort;

    private final AddJobPort addJobToRepositoryPort;

    @Autowired
    private final JobListLock jobListLock;


    @Override
    public String addNewJobToJobList(JobList jobList, AddNewJobToJobListCommand command) {

        jobListLock.lockJobList(jobList.getJobListName());
        Job newJob;

        // The buckpal project has some stubs for locking of the Account at this point. This would be the responsibility
        // of the service that implements the use case. For our implementation of the job list there is no immediate
        // reason to lock the list during the adding of a new job.

        if (command.getJobInput() != null) {
            newJob = jobList.addNewJobWithNameAndTypeAndCreditAndInput(command.getJobName(), command.getJobType(), command.getJobCredit(),
                command.getJobInput());
        } else {
            newJob = jobList.addNewJobWithNameAndTypeAndCredit(command.getJobName(), command.getJobType(), command.getJobCredit());
        }

        if (command.getOriginalJobUri() != null) {
            newJob.setOriginalJobUri(command.getOriginalJobUri());
        }

        addJobToRepositoryPort.addJob(newJob);

        jobListLock.releaseJobList(jobList.getJobListName());


        //Here we are using the application service to emit an event to the outside of the bounded context.
        //This event should be considered as a light-weight "integration event" to communicate side effects to other services.

        if (newJob != null) {
            NewJobAddedEvent newJobAdded = new NewJobAddedEvent(newJob.getJobId(), newJob.getJobType(), newJob.getJobStatus(), newJob.getInputData(),
                newJob.getOriginalJobUri(), jobList.getJobListName());
            newJobAddedEventPort.publishNewJobAddedEvent(newJobAdded);
        }

        return newJob.getJobId().value();
    }
}
