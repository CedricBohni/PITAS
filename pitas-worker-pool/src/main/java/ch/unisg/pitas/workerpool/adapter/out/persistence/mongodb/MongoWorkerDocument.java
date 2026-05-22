package ch.unisg.pitas.workerpool.adapter.out.persistence.mongodb;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "workers")
public class MongoWorkerDocument {

    @Id
    public String workerId;
    public String workerName;
    public String workerType;
    public String serviceProvider;
    public String inputData;
    public String outputData;
    public String workerStatus;
    public String workerListName;

    public MongoWorkerDocument(String workerId, String workerName, String workerType,
                               String inputData, String outputData, String serviceProvider, String workerListName, String workerStatus) {
        this.workerId = workerId;
        this.workerName = workerName;
        this.workerType = workerType;
        this.inputData = inputData;
        this.outputData = outputData;
        this.serviceProvider = serviceProvider;
        this.workerListName = workerListName;
        this.workerStatus = workerStatus;
    }
}
