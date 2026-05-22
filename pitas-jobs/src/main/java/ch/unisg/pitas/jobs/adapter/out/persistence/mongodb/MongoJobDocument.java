package ch.unisg.pitas.jobs.adapter.out.persistence.mongodb;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "jobs")
public class MongoJobDocument {

    @Id
    public String jobId;

    public String jobName;
    public String originalJobUri;
    public String jobType;
    public Integer jobCredit;

    public String jobStatus;
    public String serviceProvider;

    public String inputData;
    public String outputData;

    public String jobListName;

    public MongoJobDocument(String jobId, String jobName, String originalJobUri, String jobType, Integer jobCredit,
                            String inputData, String outputData, String jobStatus, String serviceProvider, String jobListName) {
        this.jobId = jobId;
        this.jobName = jobName;
        this.originalJobUri = originalJobUri;
        this.jobType = jobType;
        this.jobCredit = jobCredit;
        this.inputData = inputData;
        this.outputData = outputData;
        this.jobStatus = jobStatus;
        this.serviceProvider = serviceProvider;
        this.jobListName = jobListName;
    }
}
