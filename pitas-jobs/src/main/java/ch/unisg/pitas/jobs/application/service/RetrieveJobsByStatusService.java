package ch.unisg.pitas.jobs.application.service;

import ch.unisg.pitas.jobs.application.port.in.RetrieveJobsByStatusQuery;
import ch.unisg.pitas.jobs.application.port.in.RetrieveJobsByStatusUseCase;
import ch.unisg.pitas.jobs.application.port.out.LoadJobsByStatusPort;
import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Transactional
@Service("RetrieveJobsByStatus")
public class RetrieveJobsByStatusService implements RetrieveJobsByStatusUseCase {

    private final LoadJobsByStatusPort loadJobsByStatusPort;

    /**
     * retrieves the all jobs with the requested status from the repository
     *
     * @param jobList the joblist of the Jobs
     * @param query   containing the status that is looked for
     * @return a List of Jobs with the status or an empty list
     */
    @Override
    public List<Job> retrieveJobByStatus(JobList jobList, RetrieveJobsByStatusQuery query) {
        List<Job> jobs = new ArrayList<>();
        if( query.getStatus() == null){
            jobs = loadJobsByStatusPort.loadJobsByStatus(null);
        }else{
            jobs = loadJobsByStatusPort.loadJobsByStatus(query.getStatus());
        }

        return jobs;
    }

}
