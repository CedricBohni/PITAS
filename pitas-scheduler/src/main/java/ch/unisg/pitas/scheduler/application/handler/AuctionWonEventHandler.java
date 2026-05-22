package ch.unisg.pitas.scheduler.application.handler;

import ch.unisg.pitas.common.ConfigProperties;
import ch.unisg.pitas.scheduler.adapter.in.web.AuctionWonEventListenerHttpAdapter;
import ch.unisg.pitas.scheduler.application.port.in.ForwardJobToJobListEvent;
import ch.unisg.pitas.scheduler.application.port.in.ForwardJobToJobListEventHandler;
import ch.unisg.pitas.scheduler.application.port.out.ForwardJobToJobListCommand;
import ch.unisg.pitas.scheduler.application.port.out.ForwardJobToJobListCommandPort;
import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@Component
@RequiredArgsConstructor
public class AuctionWonEventHandler implements ForwardJobToJobListEventHandler {
    private static final Logger LOGGER = LogManager.getLogger(AuctionWonEventListenerHttpAdapter.class);

    private final ConfigProperties config;

    private final ForwardJobToJobListCommandPort forwardJobToJobListCommandPort;

    @Override
    public void forwardJobToJobList(ForwardJobToJobListEvent event) {
        LOGGER.info("Forward job to job list");
        ForwardJobToJobListCommand command = new ForwardJobToJobListCommand(event.getJobName(), event.getJobType(), event.getInputData(), event.getJobCredit(), event.getOriginalJobUri());
        forwardJobToJobListCommandPort.forwardJobToJobListCommand(command);
    }
}
