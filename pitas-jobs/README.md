# PITAS Jobs

Microservice for Managing Jobs in a Job List implemented following Hexagonal Architecture.

Based on examples from book "Get Your Hands Dirty on Clean Architecture" by Tom Hombergs

Technologies: Java, Spring Boot, Maven

**Note:** this repository contains an [EditorConfig](https://editorconfig.org/) file (`.editorconfig`)
with default editor settings. EditorConfig is supported out-of-the-box by the IntelliJ IDE. To help maintain
consistent code styles, we recommend to reuse this editor configuration file in all your services.

## HTTP API Overview
The code we provide includes a minimalistic uniform HTTP API for (i) creating a new job, (ii) retrieving
a representation of the current state of a job, and (iii) patching the representation of a job, which
is mapped to an integration event.

The representations exchanged with the API use two media types:
* a JSON-based format for job with the media type `application/job+json`; this media type is defined
  in the context of our project, but could be [registered with IANA](https://www.iana.org/assignments/media-types)
  to promote interoperability (see
  [JobJsonRepresentation](src/main/java/ch/unisg/pitas/jobs/adapter/in/formats/JobJsonRepresentation.java)
  for more details)
* the [JSON Patch](http://jsonpatch.com/) format with the registered media type `application/json-patch+json`, which is also a
  JSON-based format (see sample HTTP requests below).

For further developing and working with your HTTP API, we recommend to use [Postman](https://www.postman.com/).

### Creating a new job

A new job is created via an `HTTP POST` request to the `/jobs/` endpoint. The body of the request
must include a representation of the job to be created using the content type `application/job+json`
defined in the context of this project. A valid representation must include at least two required fields
(see [JobJsonRepresentation](src/main/java/ch/unisg/pitas/jobs/adapter/in/formats/JobJsonRepresentation.java)
for more details):
* `jobName`: a string that represents the name of the job to be created
* `jobType`: a string that represents the type of the job to be created

A sample HTTP request with `curl`:
```shell
curl -i --location --request POST 'https://pitas-jobs.86-119-34-23.asse.scs.unisg.ch/jobs/' \
--header 'Content-Type: application/job+json' \
--data-raw '{
  "jobName" : "job1",
  "jobType" : "computation",
  "inputData" : "1+1"
}'

HTTP/1.1 201
Location: https://pitas-jobs.86-119-34-23.asse.scs.unisg.ch/jobs/cef2fa9d-367b-4e7f-bf06-3b1fea35f354
Content-Length: 0
Date: Sun, 17 Oct 2021 21:03:34 GMT

```

If the job is created successfully, a `201 Created` status code is returned together with a
`Location` header field that points to the URI of the newly created job.

### Retrieving a job

The representation of a job is retrieved via an `HTTP GET` request to the URI of job.

A sample HTTP request with `curl`:
```shell
curl -i --location --request GET 'http://localhost:8081/jobs/cef2fa9d-367b-4e7f-bf06-3b1fea35f354'

HTTP/1.1 200
Content-Type: application/job+json
Content-Length: 170
Date: Sun, 17 Oct 2021 21:07:04 GMT

{
  "jobId":"cef2fa9d-367b-4e7f-bf06-3b1fea35f354",
  "jobName":"job1",
  "jobType":"computation",
  "jobStatus":"OPEN",
  "inputData":"1+1"
}
```

### Retrieving jobs by status

The collection representation of jobs is retrieved via an `HTTP GET` with a status query request.

A sample HTTP request with `curl`:
```shell
curl -i --location --request GET 'http://localhost:8081/jobsby/?status=OPEN'

HTTP/1.1 200
Content-Type: application/jobs+json
Content-Length: 273
Date: Fri, 25 Oct 2024 08:43:21 GMT

[
	{
		"jobId": "45db8df7-7a67-4ab6-b2c5-b97d82c1531c",
		"jobName": "job1",
		"jobType": "joker",
		"jobCredit": 20,
		"jobStatus": "OPEN",
		"inputData": "dev"
	},
	{
		"jobId": "45ca1798-8c45-44c2-baee-4dd4185b3f47",
		"jobName": "job2",
		"jobType": "adder",
		"jobCredit": 35,
		"jobStatus": "OPEN",
		"inputData": "4,5"
	}
]
```

### Patching a job

REST emphasizes the generality of interfaces to promote uniform interaction. For instance, we can use
the `HTTP PATCH` method to implement fine-grained updates to the representational state of a job, which
may translate to various integration events. However, to conform to the uniform interface
constraint in REST, any such updates have to rely on standard knowledge — and thus to hide away the
implementation details of our service.

In addition to the `application/job+json` media type we defined for our uniform HTTP API, a standard
representation format we can use to specify fine-grained updates to the representation of jobs
is [JSON Patch](http://jsonpatch.com/). In what follow, we provide a few examples of `HTTP PATCH` requests.
For further details on the JSON Patch format, see also [RFC 6902](https://datatracker.ietf.org/doc/html/rfc6902)).

#### Changing the status of a job to EXECUTED

Sample HTTP request that changes the status of the job to `EXECUTED` and adds an output result:

```shell
curl -i --location --request PATCH 'http://localhost:8081/jobs/cef2fa9d-367b-4e7f-bf06-3b1fea35f354' \
--header 'Content-Type: application/json-patch+json' \
--data-raw '[ {"op" : "replace", "path": "/jobStatus", "value" : "EXECUTED" },
  {"op" : "add", "path": "/outputData", "value" : "2" } ]'

HTTP/1.1 200
Location: http://localhost:8081/jobs/cef2fa9d-367b-4e7f-bf06-3b1fea35f354
Content-Length: 0
Date: Sun, 17 Oct 2021 21:32:25 GMT

```

Internally, this request is mapped to a
[JobExecutedEvent](src/main/java/ch/unisg/pitas/jobs/application/port/in/JobExecutedEvent.java).
The HTTP response returns a `200 OK` status code together with location of the resource.

## Working with MongoDB (Week 4)
The provided PITAS Jobs service is connected to a MongoDB as a repository for persisting data.

Here are some pointers to start integrating the MongoDB with the other microservices:
* [application.properties](src/main/resources/application.properties) defines the
    * URI of the DB server that Spring will connect to (`mongodb`service running in Docker container). Username and password for the server can be found in [docker-compose.yml](../docker-compose.yml).
    * Name of the database for the microservice (`pitas-jobs`)
* [docker-compose.yml](../docker-compose.yml) defines
    * in lines 72-80: the configuration of the mongodb service based on the mongodb container including the root username and password (once deployed this cannot be changed anymore!)
    * in lines 82-100: the configuration of a web application called `mongo-express` to manage the MongoDB server. The web app can be reached via the URI: [http://dbadmin.${PUB_IP}.asse.scs.unisg.ch]([http://dbadmin.${PUB_IP}.asse.scs.unisg.ch]). Login credentials for  mongo-express can be found in lines 89 and 90.
    * in lines 102-103: the volume to be used by the mongodb service for writing and storing data (do not forget!).
* The [pom.xml](./pom.xml) needs to have `spring-boot-starter-data-mongodb` and `spring-data-mongodb` as new dependencies.
* The [PitasJobsApplication.java](src/main/java/ch/unisg/pitas/PitasJobsApplication.java) specifies in line 9 the location of the MongoRepository classes for the microservice.
* The [persistence.mongodb](src/main/java/ch/unisg/pitas/jobs/adapter/out/persistence/mongodb) package has the relevant classes to work with MongoDB:
    * The [MongoJobDocument.java](src/main/java/ch/unisg/pitas/jobs/adapter/out/persistence/mongodb/MongoJobDocument.java) class defines the attributes of a Document for storing a job in the collection `jobs`.
    * The [JobRepository.java](src/main/java/ch/unisg/pitas/jobs/adapter/out/persistence/mongodb/JobRepository.java) class specifies the MongoRepository.
    * The [JobPersistenceAdapter.java](src/main/java/ch/unisg/pitas/jobs/adapter/out/persistence/mongodb/JobPersistenceAdapter.java) implements the two ports to add a new job ([AddJobPort](src/main/java/ch/unisg/pitas/jobs/application/port/out/AddJobPort.java)) and retrieve a job ([LoadJobPort](src/main/java/ch/unisg/pitas/jobs/application/port/out/LoadJobPort.java)). These ports are used in the classes [AddNewJobToJobListService.java](src/main/java/ch/unisg/pitas/jobs/application/service/AddNewJobToJobListService.java) and [RetrieveJobFromJobListService.java](src/main/java/ch/unisg/pitas/jobs/application/service/RetrieveJobFromJobListService.java).

#### General hints:
* To not overload the VMs we recommend to use only one MongoDB server that all microservices connect to. Per microservice you could use one database or one collection (discuss in your ADRs!). To use more than one MongoDB server you have to extend the [docker-compose.yml](../docker-compose.yml) file by basically replicating lines 59-90 and changing the names of the services and volumes to be unique (ask your tutors!).
* For running everything locally you can use the [docker-compose-local.yml](../docker-compose-local.yml) file or you have to install the MongoDB server locally on your computers and change the `spring.data.mongodb.uri` String in [application-local.properties](./src/main/resources/application-local.properties). MongoExpress can be reached via http://localhost:8089.

### Integration and System Testing:
* Be aware that when using [docker-compose-local.yml](../docker-compose-local.yml) or the deplyoment to the SwitchVM, the provided tests are not automatically executed during the Maven build process due to runtime dependencies on the MongoDB container.
* For integration testing with a live MongoDB system from your IDE we recommend to use the [docker-compose-local-mongo.yml](../docker-compose-local-mongo.yml) file which only starts up a MongoDB container on your machine that can be reached via localhost:27017. You can then run the integration test file with VM parameter ```-Dspring.profiles.active=local-mongo``` which activates the profile defined in [application-local-mongo.properties](./src/main/resources/application-local-mongo.properties).

### Chaos Tests (Week 5)
* As introduced in the lecture, we are using Chaos Monkey to test the resilience of our application.
* The application*-.properties files contain the configurations of Chaos Monkey that you can adjust to activate different types of assaults as documented, e.g., here https://www.baeldung.com/spring-boot-chaos-monkey.
* Be aware that if you want to run Chaos Monkey using the [docker-compose-local-mongo.yml](../docker-compose-local-mongo.yml) file which just spins up the database containers, you need to activate the "chaos-monkey" Spring profile when starting the application from IntelliJ or the terminal, e.g., by providing ```-ea -Dspring.profiles.active=local-mongo,chaos-monkey``` as VM parameters to start the main class with.
* You can also activate the different types of assaults at runtime via the Chaos Monkey REST API as described, e.g., here: https://softwarehut.com/blog/tech/chaos-monkey or https://codecentric.github.io/chaos-monkey-spring-boot/latest/
* An example request would look as follows:

```shell
curl --location --request POST 'http://127.0.0.1:8081/actuator/chaosmonkey/assaults' \
--header 'Content-Type: application/json' \
--data-raw '{
    "killApplicationActive": true,
    "runtimeAssaultCronExpression": "*/1 * * * * ?",
    "latencyActive": false,
    "exceptionsActive": false,
    "memoryActive": true
}'
```
### Performance Tests with JMeter (Week 5)
* We are using Apache JMeter to perform some load and performance tests for our applications.
* You can download the Java-based application here: https://jmeter.apache.org/download_jmeter.cgi and either use it via its GUI or CLI.
* Note that if you are using JMeter later on in the course to perform some load tests, you may run into limitations regarding the request rates of e.g., the MongoDB, MQTT or WebSub.
