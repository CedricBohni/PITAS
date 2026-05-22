package ch.unisg.pitas.scheduler.application.port.out;

public interface JobExecutedEventPort {

    boolean publishJobExecutedEvent(JobExecutedEvent event);

}
