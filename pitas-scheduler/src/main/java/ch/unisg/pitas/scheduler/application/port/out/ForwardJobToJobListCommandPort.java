package ch.unisg.pitas.scheduler.application.port.out;

import ch.unisg.pitas.scheduler.application.port.in.ForwardJobToJobListEvent;

public interface ForwardJobToJobListCommandPort {

    void forwardJobToJobListCommand(ForwardJobToJobListCommand command);

}
