package ch.unisg.pitas.scheduler.application.port.out;

/**
 * Command for launching an auction in this auction house.
 */

public record ForwardJobToJobListCommand(String jobName, String jobType, String inputData, int jobCredit,
                                         String originalJobUri) {
    /**
     * Constructs the launch auction command.
     */
    public ForwardJobToJobListCommand {
    }
}
