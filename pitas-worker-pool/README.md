# PITAS Worker Pool

Microservice for Managing Workers in a Worker List implemented following Hexagonal Architecture.

## HTTP API Overview

The code we provide includes a minimalistic uniform HTTP API for (i) creating a new worker, (ii) retrieving
a representation of the current state of a worker, and (iii) patching the representation of a worker, which
is mapped to an integration event.

The representations exchanged with the API use two media types:

* a JSON-based format for worker with the media type `application/worker+json`; this media type is defined
  in the context of our project, but could be [registered with IANA](https://www.iana.org/assignments/media-types)
  to promote interoperability (see [JobJsonRepresentation](src/main/java/ch/unisg/pitas/jobs/adapter/in/formats/JobJsonRepresentation.java) for more details)
* the [JSON Patch](http://jsonpatch.com/) format with the registered media type `application/json-patch+json`, which is
  also a
  JSON-based format (see sample HTTP requests below).

For further developing and working with your HTTP API, we recommend to use [Postman](https://www.postman.com/).

### Creating a new worker

A new worker is created via an `HTTP POST` request to the `/workers/` endpoint. The body of the request
must include a representation of the worker to be created using the content type `application/worker+json`
defined in the context of this project. A valid representation must include at least three required fields
(see [WorkerJsonRepresentation](src/main/java/ch/unisg/pitas/workerpool/adapter/in/formats/WorkerJsonRepresentation.java)
for more details):

* `workerName`: a string that represents the name of the worker to be created
* `workerType`: a string that represents the type of the worker to be created
* `workerServiceOriginalURI`: a string that contains the internal URL of the dedicated worker

A sample HTTP request with `curl`:

```shell
curl -i --location --request POST 'https://pitas-worker-pool.86-119-35-213.asse.scs.unisg.ch/workers/' \
--header 'Content-Type: application/worker+json' \
--data-raw '{
  "workerName" : "Norris",
  "workerType" : "joker",
  "workerServiceOriginalURI" : "http://worker-joker:8083"
}'

HTTP/1.1 201
Location: https://pitas-worker-pool.86-119-35-213.asse.scs.unisg.ch/workers/cef2fa9d-367b-4e7f-bf06-3b1fea35f354
Content-Length: 0

```

If the worker is created successfully, a `201 Created` status code is returned together with a
`Location` header field that points to the URI of the newly created worker.

### Retrieving a worker

The representation of a worker is retrieved via an `HTTP GET` request to the URI of worker.

A sample HTTP request with `curl`:

```shell
curl -i --location --request GET 'http://localhost:8082/workers/cef2fa9d-367b-4e7f-bf06-3b1fea35f354'

HTTP/1.1 200
Content-Type: application/worker+json
Content-Length: 170
Date: Sun, 17 Oct 2021 21:07:04 GMT

{
  "workerId":"cef2fa9d-367b-4e7f-bf06-3b1fea35f354",
  "workerName":"job1",
  "workerType":"computation",
  "workerStatus":"Free",
  "workerServiceOriginalURI": "http://worker-joker:8083",
  "inputData": "dev"
}
```

### Starting a worker

REST emphasizes the generality of interfaces to promote uniform interaction. For instance, we can use
the `HTTP PATCH` method to implement fine-grained updates to the representational state of a worker, which
may translate to various integration events. However, to conform to the uniform interface
constraint in REST, any such updates have to rely on standard knowledge — and thus to hide away the
implementation details of our service.

In addition to the `application/worker+json` media type we defined for our uniform HTTP API, a standard
representation format we can use to specify fine-grained updates to the representation of jobs
is [JSON Patch](http://jsonpatch.com/). In what follow, we provide a few examples of `HTTP PATCH` requests.
For further details on the JSON Patch format, see also [RFC 6902](https://datatracker.ietf.org/doc/html/rfc6902)).

```shell
curl -i --location --request PATCH 'http://localhost:8082/startworker/cef2fa9d-367b-4e7f-bf06-3b1fea35f354' \
--header 'Content-Type: application/worker-patch+json' \
--data-raw '[ {"op" : "replace", "path": "/inputData", "value" : "dev" },{"op" : "replace", "path": "/schedulerID",
"value" : "9ff9189-face-4f7f-ae8f-0f266f62a721" }]'

HTTP/1.1 200
Location: http://localhost:8081/jobs/cef2fa9d-367b-4e7f-bf06-3b1fea35f354
Content-Length: 0
Date: Sun, 17 Oct 2021 21:32:25 GMT

```



