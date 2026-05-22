package ch.unisg.pitas.scheduler.application.port.out;

public interface JobUnassignedEventPort {

    void publishJobUnassignedEvent(JobUnassignedEvent event);

}
