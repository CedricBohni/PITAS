package ch.unisg.pitas.scheduler.application.port.in;


public interface ForwardJobToJobListEventHandler {

    void forwardJobToJobList(ForwardJobToJobListEvent event);
}
