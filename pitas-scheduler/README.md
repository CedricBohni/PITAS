# PITAS Scheduler Service

The Scheduler is a microservice designed to manage the assignment of workers to jobs. It handles the process of finding
a suitable worker from the local worker pool for each new job and updates the current state in the database. If no
available worker matches the job type within the local pool, the Scheduler forwards the relevant job information to the
Auction House to ensure the job is addressed externally. Additionally, the Scheduler processes jobs received from the
Auction House by creating new entries in the job list and assigning them to workers in the local pool for completion.
This microservice ensures seamless coordination between local and external resources, maintaining an efficient system
for job assignment and execution.



