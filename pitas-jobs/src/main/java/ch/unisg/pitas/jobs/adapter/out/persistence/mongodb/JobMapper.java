package ch.unisg.pitas.jobs.adapter.out.persistence.mongodb;

import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
class JobMapper {

    @Autowired
    private JobList jobList;

    Job mapToDomainEntity(MongoJobDocument job) {
        return Job.createWithIdNameUriTypeInputOutputStatusProvider(
            new Job.JobId(job.jobId),
            new Job.JobName(job.jobName),
            new Job.OriginalJobUri(job.originalJobUri),
            new Job.JobType(job.jobType),
            new Job.JobCredit(job.jobCredit),
            new Job.InputData(job.inputData),
            new Job.OutputData(job.outputData),
            new Job.JobStatus(Job.Status.valueOf(job.jobStatus)),
            new Job.ServiceProvider(job.serviceProvider)
        );
    }

    MongoJobDocument mapToMongoDocument(Job job) {

        String originalJobUri =
            (job.getOriginalJobUri() == null) ? ""
                : job.getOriginalJobUri().getValue();

        String serviceProvider =
            (job.getServiceProvider() == null) ? ""
                : job.getServiceProvider().getValue();

        String jobInputData =
            (job.getInputData() == null) ? ""
                : job.getInputData().getValue();

        String jobOutputData =
            (job.getOutputData() == null) ? ""
                : job.getOutputData().getValue();

        return new MongoJobDocument(
            job.getJobId().value(),
            job.getJobName().getValue(),
            originalJobUri,
            job.getJobType().getValue(),
            job.getJobCredit().getValue(),
            jobInputData,
            jobOutputData,
            job.getJobStatus().getValue().toString(),
            serviceProvider,
            jobList.getJobListName().value()
        );
    }
}
