package ch.unisg.pitas.scheduler.adapter.out.persistence.mongodb.persistence.mongodb;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Representation of a scheduler as a document in the mongo database
 */
@Data
@Document(collection = "scheduler")
public class MongoSchedulerDocument {

    @Id
    public String schedulerId;

    public String schedulerJobLocation;
    public String schedulerType;

    public String schedulerStatus;
    public String schedulerWorkerId;

    public String schedulerInputData;
    public String schedulerOutputData;

    public String callback;

    public String schedulerListName;

    public MongoSchedulerDocument(String schedulerId, String schedulerJobLocation, String schedulerType, String schedulerInputData,
                                  String schedulerOutputData, String schedulerStatus, String schedulerWorkerId, String callback, String schedulerListName) {
        this.schedulerId = schedulerId;
        this.schedulerJobLocation = schedulerJobLocation;
        this.schedulerType = schedulerType;
        this.schedulerStatus = schedulerStatus;
        this.schedulerWorkerId = schedulerWorkerId;
        this.schedulerInputData = schedulerInputData;
        this.schedulerOutputData = schedulerOutputData;
        this.callback = callback;
        this.schedulerListName = schedulerListName;
    }
}
