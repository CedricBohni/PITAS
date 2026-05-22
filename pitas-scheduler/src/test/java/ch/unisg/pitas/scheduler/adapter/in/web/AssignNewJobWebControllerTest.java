package ch.unisg.pitas.scheduler.adapter.in.web;

import ch.unisg.pitas.scheduler.adapter.out.persistence.mongodb.persistence.mongodb.SchedulerRepository;
import ch.unisg.pitas.scheduler.application.port.in.AddNewJobToSchedulerListCommand;
import ch.unisg.pitas.scheduler.application.port.in.AddNewJobToSchedulerListUseCase;
import ch.unisg.pitas.common.format.JobJsonRepresentation;
import ch.unisg.pitas.scheduler.domain.Scheduler;
import ch.unisg.pitas.scheduler.domain.SchedulerList;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AddNewJobToSchedulerListWebController.class)
public class AssignNewJobWebControllerTest {
/*
    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AddNewJobToSchedulerListUseCase addNewJobToSchedulerListUseCase;

    @MockBean
    SchedulerRepository schedulerRepository;

    @MockBean
    private SchedulerList schedulerList;

    private JobJsonRepresentation validPayload;

    @BeforeEach
    void setUp() {
        validPayload = new JobJsonRepresentation("LocationTest", "TypeA");
    }

    @Test
    void testAddNewJobToSchedulerList() throws Exception {

        String jobLocation = "jobLocationTest";
        String inputData = "inputtest";
        String jobType = "test-request-type";
        String jobList = "test-job-list";
        String jsonPayLoad = new JSONObject()
            .put("jobLocation", jobLocation )
            .put("jobType", jobType)
            .put("inputData", inputData)
            .put("joblist", jobList)
            .toString();

        Scheduler schedulerStub = Scheduler.createSchedulerWithJobLocationAndTypeAndInput(new Scheduler.SchedulerJobLocation(jobLocation),
            new Scheduler.SchedulerType(jobType),new Scheduler.SchedulerInputData(inputData));

        AddNewJobToSchedulerListCommand addNewJobToSchedulerListCommand = new AddNewJobToSchedulerListCommand(
            new Scheduler.SchedulerJobLocation(jobLocation),
            new Scheduler.SchedulerType(jobType),
            new Scheduler.SchedulerInputData(inputData));

        Mockito.when(addNewJobToSchedulerListUseCase.addNewJobToSchedulerList(schedulerList, addNewJobToSchedulerListCommand))
            .thenReturn(schedulerStub.getSchedulerId());

        mockMvc.perform(post("/roster/newjob/")
                .contentType(JobJsonRepresentation.MEDIA_TYPE)
                .content(jsonPayLoad))
            .andExpect(status().isCreated());


        then(addNewJobToSchedulerListUseCase).should()
            .addNewJobToSchedulerList(any(SchedulerList.class), eq(new AddNewJobToSchedulerListCommand(
                new Scheduler.SchedulerJobLocation(jobLocation),
                new Scheduler.SchedulerType(jobType),
                new Scheduler.SchedulerInputData(inputData))
            ));
    }

    @Test
    public void testAddNewJobJobToJobList_NullInputData() throws Exception {

        String jobLocation = "jobLocationTest2";
        String jobType = "test-request-type2";
        String jobList = "test-job-list";
        String jsonPayLoad = new JSONObject()
            .put("jobLocation", jobLocation )
            .put("jobType", jobType)
            .put("joblist", jobList)
            .toString();

        Scheduler schedulerStub = Scheduler.createSchedulerWithJobLocationAndType(new Scheduler.SchedulerJobLocation(jobLocation),
            new Scheduler.SchedulerType(jobType));

        AddNewJobToSchedulerListCommand addNewJobToSchedulerListCommand = new AddNewJobToSchedulerListCommand(
            new Scheduler.SchedulerJobLocation(jobLocation),
            new Scheduler.SchedulerType(jobType),
            null);

        Mockito.when(addNewJobToSchedulerListUseCase.addNewJobToSchedulerList(schedulerList, addNewJobToSchedulerListCommand))
            .thenReturn(schedulerStub.getSchedulerId());

        mockMvc.perform(post("/roster/newjob/")
                .contentType(JobJsonRepresentation.MEDIA_TYPE)
                .content(jsonPayLoad))
            .andExpect(status().isCreated());


        then(addNewJobToSchedulerListUseCase).should()
            .addNewJobToSchedulerList(any(SchedulerList.class), eq(new AddNewJobToSchedulerListCommand(
                new Scheduler.SchedulerJobLocation(jobLocation),
                new Scheduler.SchedulerType(jobType),
                null)
            ));
    }*/
}


