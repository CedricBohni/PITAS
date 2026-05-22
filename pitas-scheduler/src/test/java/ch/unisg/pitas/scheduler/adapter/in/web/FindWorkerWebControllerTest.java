package ch.unisg.pitas.scheduler.adapter.in.web;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import ch.unisg.pitas.common.ConfigProperties;
import ch.unisg.pitas.scheduler.application.port.in.AssignWorkerToSchedulerCommand;
import ch.unisg.pitas.scheduler.application.port.in.AssignWorkerToSchedulerUseCase;
import ch.unisg.pitas.scheduler.application.port.out.FindWorkerForSchedulerQuery;
import ch.unisg.pitas.scheduler.application.port.out.StartAuctionEventPort;
import ch.unisg.pitas.scheduler.domain.Scheduler;
import ch.unisg.pitas.scheduler.domain.SchedulerList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;


// Mocking web HTTP request not working... still trying to send it to workerpool
@TestPropertySource(properties = {"baseuri.PitasWorkerPool=http://localhost:8080"})
public class FindWorkerWebControllerTest {

    @Mock
    private AssignWorkerToSchedulerUseCase assignWorkerToSchedulerUseCase;

    @Mock
    private SchedulerList schedulerList;

    @Mock
    private HttpClient httpClient;

    @Mock
    private StartAuctionEventPort startAuctionEventPort;

    @Mock
    private ConfigProperties configProperties;

    @InjectMocks
    private FindWorkerForSchedulerWebController findWorkerForSchedulerWebController;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        // Manually inject the mocked HttpClient into the controller
        when(configProperties.getWrokerPoolUri()).thenReturn(URI.create("http://localhost:8080"));

        findWorkerForSchedulerWebController = new FindWorkerForSchedulerWebController(assignWorkerToSchedulerUseCase, configProperties, httpClient, startAuctionEventPort);
    }

    @Test
    public void testPublishFindWorkerForSchedulerQuerySuccess() throws Exception {

        Scheduler scheduler = new Scheduler(
            new Scheduler.SchedulerId("IDTest"),
            new Scheduler.SchedulerJobLocation("WHERE I come from"),
            new Scheduler.SchedulerType("typetest"),
            new Scheduler.SchedulerStatus(Scheduler.Status.OPEN),
            null,
            null,
            new Scheduler.Callback("https://callmebaby.ch/test"),
            null
        );
        FindWorkerForSchedulerQuery query = new FindWorkerForSchedulerQuery(scheduler);

        // deny Sending request
        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(mockResponse.statusCode()).thenReturn(200);
        when(mockResponse.body()).thenReturn("{\"workerId\":\"123\"}");
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
            .thenReturn(mockResponse);


        ArgumentCaptor<AssignWorkerToSchedulerCommand> captured = ArgumentCaptor.forClass(AssignWorkerToSchedulerCommand.class);

        // Act
        findWorkerForSchedulerWebController.publishFindWorkerForSchedulerQuery(query);

        // Assert
        verify(assignWorkerToSchedulerUseCase, times(1))
            .assignWorker(any(), captured.capture());

        AssignWorkerToSchedulerCommand command = captured.getValue();

        assertEquals("123", command.getSchedulerWorkerId().getValue());
    }

    @Test
    public void testPublishFindWorkerForSchedulerQueryWorkerNotFound() throws Exception {

        Scheduler scheduler = new Scheduler(
            new Scheduler.SchedulerId("IDTest"),
            new Scheduler.SchedulerJobLocation("WHERE I come from"),
            new Scheduler.SchedulerType("typetest"),
            new Scheduler.SchedulerStatus(Scheduler.Status.OPEN),
            null,
            null,
            new Scheduler.Callback("https://callmebaby.ch/test"),
            null
        );
        FindWorkerForSchedulerQuery query = new FindWorkerForSchedulerQuery(scheduler);

        HttpResponse<String> mockResponse = mock(HttpResponse.class);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
            .thenReturn(mockResponse);
        when(mockResponse.body()).thenReturn(null);
        when(mockResponse.statusCode()).thenReturn(404);

        ArgumentCaptor<AssignWorkerToSchedulerCommand> captured = ArgumentCaptor.forClass(AssignWorkerToSchedulerCommand.class);

        findWorkerForSchedulerWebController.publishFindWorkerForSchedulerQuery(query);

        verify(assignWorkerToSchedulerUseCase, times(1))
            .assignWorker(any(), captured.capture());

        AssignWorkerToSchedulerCommand command = captured.getValue();

        assertNull(command.getSchedulerWorkerId().getValue(), "SchedulerWorkerId should be null when no worker is found.");
    }

    @Test
    public void testPublishFindWorkerForSchedulerQueryExeception() throws Exception {
        // Arrange
        Scheduler scheduler = new Scheduler(
            new Scheduler.SchedulerId("IDTest"),
            new Scheduler.SchedulerJobLocation("WHERE I come from"),
            new Scheduler.SchedulerType("typetest"),
            new Scheduler.SchedulerStatus(Scheduler.Status.OPEN),
            null,
            null,
            new Scheduler.Callback("https://callmebaby.ch/test"),
            null
        );
        FindWorkerForSchedulerQuery query = new FindWorkerForSchedulerQuery(scheduler);

        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
            .thenThrow(IOException.class);

        assertThrowsExactly(RuntimeException.class, () -> findWorkerForSchedulerWebController.publishFindWorkerForSchedulerQuery(query));

        verify(assignWorkerToSchedulerUseCase, never()).assignWorker(any(), any());
    }
}

