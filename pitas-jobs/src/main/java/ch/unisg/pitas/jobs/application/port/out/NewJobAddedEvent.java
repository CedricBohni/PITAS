package ch.unisg.pitas.jobs.application.port.out;

import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;

public class NewJobAddedEvent {
    public Job.JobId jobId;
    public Job.JobType jobType;
    public Job.JobStatus jobStatus;
    public Job.InputData inputData;
    public Job.OriginalJobUri originalJobUri;
    public JobList.JobListName jobListName;

    public NewJobAddedEvent(Job.JobId jobId, Job.JobType jobType, Job.JobStatus jobStatus, Job.InputData inputData, Job.OriginalJobUri originalJobUri, JobList.JobListName jobListName) {
        this.jobId = jobId;
        this.jobType = jobType;
        this.jobStatus = jobStatus;
        this.inputData = inputData;
        this.originalJobUri = originalJobUri;
        this.jobListName = jobListName;
    }
}

