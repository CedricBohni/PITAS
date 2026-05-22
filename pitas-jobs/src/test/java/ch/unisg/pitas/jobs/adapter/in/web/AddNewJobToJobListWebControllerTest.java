package ch.unisg.pitas.jobs.adapter.in.web;

import ch.unisg.pitas.jobs.adapter.in.formats.JobJsonRepresentation;
import ch.unisg.pitas.jobs.adapter.out.persistence.mongodb.JobRepository;
import ch.unisg.pitas.jobs.application.port.in.AddNewJobToJobListCommand;
import ch.unisg.pitas.jobs.application.port.in.AddNewJobToJobListUseCase;
import ch.unisg.pitas.jobs.domain.Job;
import ch.unisg.pitas.jobs.domain.JobList;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.BDDMockito.any;
import static org.mockito.BDDMockito.eq;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(controllers = AddNewJobToJobListWebController.class)
public class AddNewJobToJobListWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AddNewJobToJobListUseCase addNewJobToJobListUseCase;

    @MockBean
    JobRepository jobRepository;

    @MockBean
    private JobList jobList;

    @Test
    void testAddNewJobToJobList() throws Exception {

        String jobName = "test-request";
        String originalJobUri = "test-request-original-job-uri";
        String jobType = "test-request-type";
        Integer jobCredit = 0;
        String jsonPayLoad = new JSONObject()
            .put("jobName", jobName )
            .put("jobType", jobType)
            .put("jobCredit", jobCredit)
            .put("originalJobUri", originalJobUri)
            .toString();

        Job jobStub = Job.createJobWithNameAndTypeAndCredit(new Job.JobName(jobName),
            new Job.JobType(jobType), new Job.JobCredit(jobCredit));

        AddNewJobToJobListCommand addNewJobToJobListCommand = new AddNewJobToJobListCommand(
            new Job.JobName(jobName), new Job.OriginalJobUri(originalJobUri), new Job.JobType(jobType), new Job.JobCredit(jobCredit), null
        );

        Mockito.when(addNewJobToJobListUseCase.addNewJobToJobList(jobList,addNewJobToJobListCommand))
            .thenReturn(jobStub.getJobId().value());

        mockMvc.perform(post("/jobs/")
                .contentType(JobJsonRepresentation.MEDIA_TYPE)
                .content(jsonPayLoad))
                .andExpect(status().isCreated());


        then(addNewJobToJobListUseCase).should()
            .addNewJobToJobList(any(JobList.class), eq(new AddNewJobToJobListCommand(
                new Job.JobName(jobName), new Job.OriginalJobUri(originalJobUri), new Job.JobType(jobType), new Job.JobCredit(jobCredit), null)
            ));


    }


}




