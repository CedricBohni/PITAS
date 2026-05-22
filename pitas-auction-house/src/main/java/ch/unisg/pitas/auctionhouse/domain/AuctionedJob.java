package ch.unisg.pitas.auctionhouse.domain;

import lombok.Getter;
import lombok.Setter;

@Getter
public class AuctionedJob {

    private final JobId jobId;

    private final JobName jobName;

    private final JobType jobType;

    private final JobCredit credits;

    private final InputData inputData;

    @Setter
    private OutputData outputData;

    public AuctionedJob(JobId jobId, JobName jobName, JobType jobType, JobCredit credits, InputData input) {
        this.jobId = jobId;
        this.jobName = jobName;
        this.jobType = jobType;
        this.credits = credits;
        this.inputData = input;
    }


    public record JobId(String value) {
    }

    public record JobName(String value) {
    }

    public record JobType(String value) {
    }

    public record JobCredit(Integer value) {
    }

    public record InputData(String value) {
    }

    public record OutputData(String value) {
    }
}
