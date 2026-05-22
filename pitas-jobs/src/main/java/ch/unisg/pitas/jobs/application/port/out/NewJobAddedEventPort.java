package ch.unisg.pitas.jobs.application.port.out;

public interface NewJobAddedEventPort {

    void publishNewJobAddedEvent(NewJobAddedEvent event);

}
