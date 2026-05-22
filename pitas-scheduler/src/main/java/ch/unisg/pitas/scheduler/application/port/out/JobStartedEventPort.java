package ch.unisg.pitas.scheduler.application.port.out;

public interface JobStartedEventPort {

    void publishJobStartedEvent(JobStartedEvent event);

}
