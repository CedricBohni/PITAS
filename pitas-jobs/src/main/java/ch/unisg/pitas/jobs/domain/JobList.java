package ch.unisg.pitas.jobs.domain;

import lombok.Getter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;

import java.util.LinkedList;
import java.util.List;


@Component
@Getter
public class JobList {

    private final JobListName jobListName;

    private final ListOfJobs listOfJobs;

    private static final Logger logger = LogManager.getLogger(JobList.class);

    public JobList() {
        this.jobListName = new JobListName("pitas-jobs-tutors");
        this.listOfJobs = new ListOfJobs(new LinkedList<>());
    }

    //Only the aggregate root is allowed to create new jobs and add them to the job list.
    //Note: Here we could add some sophisticated invariants/business rules that the aggregate root checks
    public Job addNewJobWithNameAndTypeAndCredit(Job.JobName name, Job.JobType type, Job.JobCredit credit) {
        Job newJob = Job.createJobWithNameAndTypeAndCredit(name, type, credit);
        this.addNewJobToList(newJob);

        return newJob;
    }

    public Job addNewJobWithNameAndTypeAndCreditAndInput(Job.JobName name, Job.JobType type, Job.JobCredit credit, Job.InputData input) {
        Job newJob = Job.createJobWithNameAndTypeAndCreditAndInput(name, type, credit, input);
        this.addNewJobToList(newJob);

        return newJob;
    }

    public boolean addExistingJobToJobList(Job existingJob) {
        listOfJobs.value.add(existingJob);
        return true;
    }

    private void addNewJobToList(Job newJob) {
        //Here we would also publish a domain event to other entities in the core interested in this event.
        //However, we skip this here as it makes the core even more complex (e.g., we have to implement a light-weight
        //domain event publisher and subscribers (see "Implementing Domain-Driven Design by V. Vernon, pp. 296ff).
        listOfJobs.value.add(newJob);
        //This is a simple debug message to see that the job list is growing with each new request
        logger.info("Number of jobs: {}", listOfJobs.value.size());
    }

    public Job retrieveJobById(Job.JobId id)
        throws JobNotFoundError {

        for (Job job : listOfJobs.value) {
            if (job.getJobId().value().equalsIgnoreCase(id.value())) {
                return job;
            }
        }
        throw new JobNotFoundError();
    }

    public boolean changeJobStatusToOpen(Job.JobId id)
        throws JobNotFoundError {
        return changeJobStatus(id, new Job.JobStatus(Job.Status.OPEN), null, null);
    }

    public boolean changeJobStatusToAssigned(Job.JobId id, Job.ServiceProvider serviceProvider)
        throws JobNotFoundError {
        return changeJobStatus(id, new Job.JobStatus(Job.Status.ASSIGNED), serviceProvider, null);
    }

    public boolean changeJobStatusToUnassigned(Job.JobId id, Job.ServiceProvider serviceProvider)
        throws JobNotFoundError {
        return changeJobStatus(id, new Job.JobStatus(Job.Status.UNASSIGNED), serviceProvider, null);
    }

    public boolean changeJobStatusToRunning(Job.JobId id, Job.ServiceProvider serviceProvider)
        throws JobNotFoundError {
        return changeJobStatus(id, new Job.JobStatus(Job.Status.RUNNING), serviceProvider, null);
    }

    public boolean changeJobStatusToExecuted(Job.JobId id, Job.ServiceProvider serviceProvider,
                                             Job.OutputData outputData) throws JobNotFoundError {
        return changeJobStatus(id, new Job.JobStatus(Job.Status.EXECUTED), serviceProvider, outputData);
    }

    private boolean changeJobStatus(Job.JobId id, Job.JobStatus status, Job.ServiceProvider serviceProvider,
                                    Job.OutputData outputData) throws JobNotFoundError {
        Job job = retrieveJobById(id);
        job.setJobStatus(status);
        job.setOutputData(outputData);

        if (serviceProvider != null) {
            job.setServiceProvider(serviceProvider);
        }

        return true;
    }

    public record JobListName(String value) {
    }

    public record ListOfJobs(List<Job> value) {
    }
}
