package ch.unisg.pitas.jobs.adapter.out.persistence.mongodb;

import ch.unisg.pitas.jobs.application.port.out.*;
import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;
import ch.unisg.pitas.jobs.domain.JobNotFoundError;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JobPersistenceAdapter implements
    AddJobPort,
    UpdateJobPort,
    LoadJobPort,
    LoadJobsPort,
    LoadJobsByStatusPort {

    @Autowired
    private final JobRepository jobRepository;

    private final JobMapper jobMapper;

    @Override
    public void addJob(Job job) {
        MongoJobDocument mongoJobDocument = jobMapper.mapToMongoDocument(job);
        jobRepository.insert(mongoJobDocument);
    }

    @Override
    public void updateJob(Job job) {
        MongoJobDocument mongoJobDocument = jobMapper.mapToMongoDocument(job);
        jobRepository.save(mongoJobDocument);
    }

    @Override
    public Job loadJob(Job.JobId jobId, JobList.JobListName jobListName) throws JobNotFoundError {
        MongoJobDocument mongoJobDocument = jobRepository.findByJobId(jobId.value(), jobListName.value());
        if (mongoJobDocument == null) {
            throw new JobNotFoundError();
        }
        Job job = jobMapper.mapToDomainEntity(mongoJobDocument);
        return job;
    }

    @Override
    public List<Job> loadJobs() {
        List<Job> jobs = new ArrayList<Job>();
        List<MongoJobDocument> mongoJobs = jobRepository.findAll();
        for (MongoJobDocument mongoJob : mongoJobs) {
            Job job = jobMapper.mapToDomainEntity(mongoJob);
            jobs.add(job);
        }

        return jobs;
    }

    @Override
    public List<Job> loadJobsByStatus(Job.JobStatus status) {
        List<Job> jobs = new ArrayList<>();
        List<MongoJobDocument> mongoJobs;
        if( status == null){
            mongoJobs = jobRepository.findAll();
        }else{
            mongoJobs = jobRepository.findByJobStatus(status.getValue().toString());
        }

        for (MongoJobDocument mongoJob : mongoJobs) {
            Job job = jobMapper.mapToDomainEntity(mongoJob);
            jobs.add(job);
        }

        return jobs;
    }
}
