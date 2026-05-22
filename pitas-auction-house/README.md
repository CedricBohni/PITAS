# PITAS Auction House

The Auction House is the part of your PITAS application that is largely responsible for the interactions
between the PITAS environment. It is responsible for launching and managing auctions for jobs that your own workers
cannot accomplish. The Auction House is implemented following the Hexagonal Architecture (based on examples from book
"Get Your Hands Dirty on Clean Architecture" byTom Hombergs).

**Technologies:** Java, Spring Boot, Maven

## Interoperability Task force

The communication between different auction houses was defined in an interoperability task force between the different.
This decisions are written in the
document [PITAS Auction House](../PITAS-Final/Part%202/Task%20Force%20Documents/PITAS%20Auction%20Houses.pdf).

### Sample HTTP request for launching an auction

This request launches an auction. This request is mainly used in the internal communication by our scheduler.

```shell
curl -i --location --request POST 'https://pitas-auction-house.86-119-34-23.nip.io/auctions/' \
--header 'Content-Type: application/json' \
--data-raw '{
  "jobUri" : "http://example.org",
  "workerType" : "jobType1",
  "deadline" : 10000
}'

HTTP/2 201
date: Sun, 5 Nov 2023 18:35:12 GMT
location: https://pitas-auction-house.86-119-34-23.asse.scs.unisg.ch/auctions/3
content-length: 0
```

### Sample HTTP request for retrieving an auction

```shell
curl -i --location --request GET 'https://pitas-auction-house.86-119-34-23.asse.scs.unisg.ch/auctions/1'
HTTP/2 200
content-type: application/json
date: Sun, 5 Nov 2023 18:33:21 GMT
content-length: 186

{
  "auctionId":"1",
  "auctionHouseUri":"https://pitas-auction-house.86-119-34-23.asse.scs.unisg.ch/",
  "jobUri":"http://example.org",
  "workerType":"jobType1",
  "deadline":10000,
  "status":"CLOSED"
}
```

### Sample HTTP request for retrieving all auctions

This request returns all auctions.

```shell
curl -i --location --request GET 'https://pitas-auction-house.86-119-34-23.nip.io/auctions'

HTTP/2 200
content-type: application/json
date: Sun, 5 Nov 2023 18:50:17 GMT
content-length: 371

{
  "auctions": [
    {
      "auctionId": "123e4567-e89b-12d3-a456-426614174000",
      "jobType": "fibonacci"
    }
  ]
}
```

### Sample HTTP request for registering a worker worker

With this request a new worker is added to the worker registry of the auction house.

```shell
curl -i --location --request POST 'https://pitas-auction-house.86-119-34-23.nip.io/workers/jobType1/workerId'

HTTP/2 204
date: Sun, 5 Nov 2023 18:38:56 GMT
```

### Sample HTTP request for retrieving a specific autcion

With this request a new worker is added to the worker registry of the auction house.

```shell
curl -i --location --request GET 'https://pitas-auction-house.86-119-34-23.nip.io/auctions/123e4567-e89b-12d3-a456-426614174000'

HTTP/2 200
content-type: application/json
date: Sun, 5 Nov 2023 18:50:17 GMT
content-length: 371


{
  "auctionId": "123e4567-e89b-12d3-a456-426614174000",
  "jobType": "fibonacci"
}
```
