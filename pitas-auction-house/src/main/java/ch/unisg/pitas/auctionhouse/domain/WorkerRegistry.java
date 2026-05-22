package ch.unisg.pitas.auctionhouse.domain;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.*;

/**
 * Registry that keeps a track of workers internal to the PITAS application and the types of jobs
 * they can achieve. One worker may correspond to multiple job types. This mapping is used when
 * bidding for jobs: the auction house will only bid for jobs for which there is a known worker.
 * This class is a singleton.
 */

public class WorkerRegistry {
    private static final Logger LOGGER = LogManager.getLogger(WorkerRegistry.class);
    private static WorkerRegistry registry;

    private final Map<AuctionedJob.JobType, Set<WorkerIdentifier>> workers;

    private WorkerRegistry() {
        this.workers = new Hashtable<>();
    }

    public static synchronized WorkerRegistry getInstance() {
        if (registry == null) {
            registry = new WorkerRegistry();
        }

        return registry;
    }

    /**
     * Adds an worker to the registry for a given job type.
     *
     * @param jobType          the type of the job
     * @param workerIdentifier the identifier of the worker (can be any string)
     */
    public void addWorker(AuctionedJob.JobType jobType, WorkerIdentifier workerIdentifier) {
        Set<WorkerIdentifier> jobTypeExecs = workers.getOrDefault(jobType,
            Collections.synchronizedSet(new HashSet<>()));

        jobTypeExecs.add(workerIdentifier);
        workers.put(jobType, jobTypeExecs);

        LOGGER.info("Added worker {} for job type {}", workerIdentifier.value(), jobType.value());

    }

    /**
     * Removes an worker from the registry. The worker is disassociated from all known job types.
     *
     * @param workerIdentifier the identifier of the worker (can be any string)
     */
    public void removeWorker(WorkerIdentifier workerIdentifier) {
        Iterator<AuctionedJob.JobType> iterator = workers.keySet().iterator();

        while (iterator.hasNext()) {
            AuctionedJob.JobType jobType = iterator.next();
            Set<WorkerIdentifier> set = workers.get(jobType);

            set.remove(workerIdentifier);

            if (set.isEmpty()) {
                iterator.remove();
            }
        }

    }

    /**
     * Checks if the registry contains an worker for a given job type. Used during an auction to
     * decide if a bid should be placed.
     *
     * @param jobType the job type being auctioned
     * @return true if there is a mapping for the given job type
     */
    public boolean containsJobType(AuctionedJob.JobType jobType) {
        return workers.containsKey(jobType);
    }

    // Value Object for the worker identifier

    public record WorkerIdentifier(String value) {
    }
}
