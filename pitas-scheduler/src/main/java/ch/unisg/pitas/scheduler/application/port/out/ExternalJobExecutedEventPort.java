package ch.unisg.pitas.scheduler.application.port.out;

public interface ExternalJobExecutedEventPort {

    boolean publishExternalJobExecutedEvent(ExternalJobExecutedEvent event);

}
