package ch.unisg.pitas.jobs.domain;

import lombok.Getter;
import lombok.Setter;
import lombok.Value;

import java.util.UUID;

/**
 * This is a domain entity
 **/
public class Job {
    public enum Status {
        OPEN, ASSIGNED, RUNNING, EXECUTED, UNASSIGNED
    }

    @Getter
    private final JobId jobId;

    @Getter
    private final JobName jobName;

    @Getter
    private final JobType jobType;

    @Getter
    private final JobCredit jobCredit;

    @Getter
    @Setter
    private OriginalJobUri originalJobUri;

    @Getter
    @Setter
    private JobStatus jobStatus;

    @Getter
    @Setter
    private ServiceProvider serviceProvider; // WebID to worker-pool entity

    @Getter
    @Setter
    private InputData inputData;

    @Getter
    @Setter
    private OutputData outputData;

    private Job(JobName jobName, JobType jobType, JobCredit jobCredit, InputData input) {
        this.jobId = new JobId(UUID.randomUUID().toString());
        this.jobName = jobName;
        this.jobType = jobType;
        this.jobCredit = jobCredit;
        this.inputData = input;
        this.jobStatus = new JobStatus(Status.OPEN);
    }

    //Constructor from repo
    public Job(JobId jobId, JobName jobName, OriginalJobUri originalJobUri, JobType jobType, JobCredit jobCredit,
               InputData input, OutputData output, JobStatus jobStatus, ServiceProvider serviceProvider) {
        this.jobId = jobId;
        this.jobName = jobName;
        this.originalJobUri = originalJobUri;
        this.jobType = jobType;
        this.jobCredit = jobCredit;
        this.inputData = input;
        this.outputData = output;
        this.jobStatus = jobStatus;
        this.serviceProvider = serviceProvider;
    }


    public static Job createJobWithNameAndTypeAndCredit(JobName name, JobType type, JobCredit credit) {
        return new Job(name, type, credit, null);
    }

    public static Job createJobWithNameAndTypeAndCreditAndInput(JobName name, JobType type, JobCredit credit, InputData input) {
        return new Job(name, type, credit, input);
    }

    //This is for recreating a job from a repository.
    public static Job createWithIdNameUriTypeInputOutputStatusProvider(JobId jobId,
                                                                       JobName jobName, OriginalJobUri jobUri, JobType jobType, JobCredit jobCredit, InputData input,
                                                                       OutputData output, JobStatus jobStatus, ServiceProvider provider) {
        return new Job(jobId, jobName, jobUri, jobType, jobCredit, input, output, jobStatus, provider);
    }


    public record JobId(String value) {
    }

    @Value
    public static class JobName {
        String value;
    }

    @Value
    public static class JobType {
        String value;
    }

    @Value
    public static class JobCredit {
        Integer value;
    }

    @Value
    public static class OriginalJobUri {
        String value;
    }

    @Value
    public static class JobStatus {
        Status value;
    }

    @Value
    public static class ServiceProvider {
        String value;
    }

    @Value
    public static class InputData {
        String value;
    }

    @Value
    public static class OutputData {
        String value;
    }
}
