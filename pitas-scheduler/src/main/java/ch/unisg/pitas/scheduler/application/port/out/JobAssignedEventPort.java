package ch.unisg.pitas.scheduler.application.port.out;

public interface JobAssignedEventPort {

    void publishJobAssignedEvent(JobAssignedEvent event);

}
