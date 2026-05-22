package ch.unisg.pitas.workerpool.application.port.out;

import ch.unisg.pitas.workerpool.domain.Worker;

public record WorkerAddedEvent(Worker.WorkerId workerId, Worker.WorkerType workerType) { }
