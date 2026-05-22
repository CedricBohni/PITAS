package ch.unisg.pitas.jobs.adapter.out.persistence.mongodb;

import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;
import ch.unisg.pitas.jobs.domain.JobNotFoundError;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.AutoConfigureDataMongo;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@AutoConfigureDataMongo
@Import({JobPersistenceAdapter.class, JobMapper.class})
public class JobPersistenceAdapterTest {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private JobPersistenceAdapter adapterUnderTest;

    @Test
    void addsNewJob() {

        String testJobId = UUID.randomUUID().toString();
        String testJobName = "adds-persistence-job-name";
        String testJobOriginalUri = null;
        String testJobType = "adds-persistence-job-type";
        String testJobInput = "bla";
        String testJobOutput = "blub";
        Integer testJobCredit = 50;
        String testJobStatus = Job.Status.OPEN.toString();
        String testJobServiceProvider = null;
        String testJobListName = "pitas-jobs-tutors";

        Job testJob = new Job(
            new Job.JobId(testJobId),
                new Job.JobName(testJobName),
                new Job.OriginalJobUri(testJobOriginalUri),
                new Job.JobType(testJobType),
                new Job.JobCredit(testJobCredit),
                new Job.InputData(testJobInput),
                new Job.OutputData(testJobOutput),
                new Job.JobStatus(Job.Status.valueOf(testJobStatus)),
                new Job.ServiceProvider(testJobServiceProvider)
            );
        adapterUnderTest.addJob(testJob);

        MongoJobDocument retrievedDoc = jobRepository.findByJobId(testJobId,testJobListName);

        assertThat(retrievedDoc.jobId).isEqualTo(testJobId);
        assertThat(retrievedDoc.jobName).isEqualTo(testJobName);
        assertThat(retrievedDoc.jobListName).isEqualTo(testJobListName);

    }

    @Test
    void retrievesJob() {

        String testJobId = UUID.randomUUID().toString();
        String testJobName = "reads-persistence-job-name";
        String testJobOriginalUri = null;
        String testJobType = "reads-persistence-job-type";
        String testJobInput = null;
        String testJobOutput = null;
        Integer testJobCredit = 50;
        String testJobStatus = Job.Status.OPEN.toString();
        String testJobServiceProvider = null;
        String testJobListName = "tapas-jobs-tutors";

        MongoJobDocument mongoJob = new MongoJobDocument(testJobId, testJobName, testJobOriginalUri,
            testJobType,testJobCredit, testJobInput, testJobOutput, testJobStatus, testJobServiceProvider, testJobListName);
        jobRepository.insert(mongoJob);

        try {
        Job retrievedJob = adapterUnderTest.loadJob(new Job.JobId(testJobId),
            new JobList.JobListName(testJobListName));
            assertThat(retrievedJob.getJobName().getValue()).isEqualTo(testJobName);
            assertThat(retrievedJob.getJobId().value()).isEqualTo(testJobId);
            assertThat(retrievedJob.getJobStatus().getValue()).isEqualTo(Job.Status.valueOf(testJobStatus));
        } catch (JobNotFoundError e) {
           System.out.println(e);
        }
    }

    @Test
    void retrievesJobsByStatus() {

        MongoJobDocument mongoJob1 = new MongoJobDocument(UUID.randomUUID().toString(), "reads-persistence-job-name1", null,
            "reads-persistence-job-type1",20, null, null, Job.Status.RUNNING.toString(),
            null, "pitas-jobs-tutors");
        MongoJobDocument mongoJob2 = new MongoJobDocument(UUID.randomUUID().toString(), "reads-persistence-job-name2", null,
            "reads-persistence-job-type2",30, null, null, Job.Status.RUNNING.toString(),
            null, "pitas-jobs-tutors");
        MongoJobDocument mongoJob3 = new MongoJobDocument(UUID.randomUUID().toString(), "reads-persistence-job-name3", null,
            "reads-persistence-job-type3",40, null, null, Job.Status.OPEN.toString(),
            null, "pitas-jobs-test");

        jobRepository.insert(mongoJob1);
        jobRepository.insert(mongoJob2);
        jobRepository.insert(mongoJob3);

        List<Job> retrievedRUNNINGJob = adapterUnderTest.loadJobsByStatus(new Job.JobStatus(Job.Status.RUNNING));
        assertThat(retrievedRUNNINGJob.size()).isGreaterThan(0);
        for (Job job : retrievedRUNNINGJob) {
            assertThat(job.getJobStatus().getValue()).isEqualTo(Job.Status.RUNNING);
        }

    }

}
