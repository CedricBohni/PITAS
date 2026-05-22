# Exercise 7 & 8

## Group 2 – 1

**Cédric Dominique Bohni:** cedricdominique.bohni@student.unisg.ch  
**Rico Städeli:** rico.staedeli@student.unisg.ch

---

## Task 1

Let’s look at all the different API endpoints defined by the Taskforce for HTTP in the auction house, regarding their
usefulness and conformity to a unified API-Standard-design.

We publish an auction with the POST-request to `auctions/<jobtype>`. The request body includes the `auctionId` and a
`bidCallback`. However, we do not support including `jobType` in the path. To align with a unified design pattern,
`jobType` could instead be included in the request body. This approach would prevent path inconsistencies, such as with
`auctions/<auctionId>` which is later used for all other interactions. To keep a unified standard, it would have been
fine to add the `auctionId` into the path if a path-variable needs to be set.

Furthermore, we do not see the callback structure of the API as a modern standard. Rather, we would recommend the usage
of the `baseUri`, which is then used to communicate with the auction houses. But we also understand the benefits of a
`bidCallback` since it enables the integration of other endpoints used for bids. So, when another auction house sends a
`bidCallback` containing not the typical address, then this will still work and send a bid to this endpoint. Therefore,
we would prefer a different approach but accept the decision the taskforce made.

What we do not support is the limited content we provide in the requests. Information about the credits and deadline
would have been very beneficial since it would allow other auction houses to use their credit system to make bid
decisions and to maybe reduce the bid credits. Additionally, the deadline in the form of a timestamp would allow other
auction houses to manage the situation. This can be used to check incoming auction events if they're outdated, maybe due
to network latency or still open for bids. In a scenario where an auction house waits for a winner announcement, it can
assess if there may have been an issue or not depending on the current timestamp. It also allows for clean history
tracking to keep a clear registry.

Based on the unified API design, we have `GET auctions` which enables us to get a list of all current open auctions in
the form of their `auctionId` and `jobType`. This is good, and we see no issue with this approach.

To then get a specific auction, you can call `GET auctions/<auctionId>`, which only returns the `auctionId` and
`jobType` in the body. Since this API endpoint is used to gain in-depth information on the auction, we expected to get
more data like the deadline, status, bids, and maybe more detailed job information. This would allow the caller to
assess the auction and maybe gain more information for other purposes.

For an auction house to place bids, they use the PUT-call in `auctions/<auctionId>/bids`, containing a callback for the
winner announcement in the body. This is very compact, and we see no issue with this since it gives us enough
descriptive features to understand it. However, we would also expect the bidder to send a credit amount since this will
later enable the function of a non-random-based winner selection. Here we would reason the same way as for the
publishing of the auction regarding the callback usage.

The Winner is announced with the POST-request `auctions/<auctionId>/bids` containing a body with different information
to the job. Here we understand the sending of all needed job details. An alternative would have been that we send the
`JobUri` which then is used by the other auction house or scheduler to get the job from the respective joblist. This
would lower the direct load on the auction house network and allow the connection of the original job to the new job in
the external joblist. But we see the benefit of keeping the auction house as a single point of communication between the
different organizations. Not only does this prevent the need for further standards internally but it also keeps the
internal system safe from outside interactions.

Next to this, we see the POST as not adequate. The use of just a PATCH with `auctions/<auctionId>`. This is under the
assumption that auction houses would save their current open biddings in their own auction and then we would update
their auctions to have a status declared as a winner.

The sharing of the `jobResult` is done with the POST `auctions/<auctionId>/result` containing the output and the
`auctionId`. This is a sufficient way to keep the previously used standard of our API endpoints and is therefore
consistent. Both parties are expected to have an auction with a set ID and therefore be able to handle this request. But
with the same reasoning as before, we would recommend the usage of PATCH with `auctions/<auctionId>`. The PATCH would
contain the change information regarding the output and can be set up in a similar fashion to the status updates in the
internal system. Not covered issues were transactions of credits between auction houses, which could have been added to
the standard specifications.

---

## Task 4

In the following section, we analyzed the two protocols WebSub and MQTT.

Regarding the implementation of the protocols, we see that most of the services and handlers created can be used for
both approaches. The hexagonal architecture allows the easy implementation of the protocols and connects them to the
same services. We work with different profiles from the Spring Framework to designate which implementation should be
used while running the system.

The biggest difference between the implementations is the reusage of HTTP in WebSub. It allows the extension of
event-based interactions with minimal effort and only needs us to manage the directory/discovery of auction houses and
the subscription to these. After the initial publication of an auction, the communication is run on the existing HTTP
endpoints. The number of subscriptions is for WebSub equivalent to the number of auction houses we discover times the
number of hubs they use. So, in our case, it is 24 subscriptions of the 12 auction houses with 2 hubs in use. For the
discovery, we use a central auction house directory where we fetch a list containing all auction houses and we subscribe
to each one. In the subscription process, a verification request is sent which must return successful for the
subscription to be established. In the process of the publish, an auction is sent to the WebSub hub which then relays it
to the subscribed auction house. In our taskforce, we then decided to do an additional GET-request for all open auctions
of the publishing auction house and find the new auction. This would not have been necessary since the content of the
auction is already in the relayed POST of WebSub.

When looking at MQTT, we must create new endpoints, and no existing HTTP communication can be reused in the adapters.
This creates a huge implementation workload. When looking at the approach of MQTT, we have a central broker that handles
communication between the auction houses. In the case of MQTT, we create only as many subscriptions as job types we
have. So, for now, we have 2 `jobTypes` and therefore create 2 subscriptions to the auction queue. MQTT uses queues
where different participants can publish new content, which then is relayed to the subscribed auction houses. The
biggest difference here is that we do not need to discover the different auction houses but only need to know to what
broker and under which topic they all publish to. Therefore, the extension of new auction houses involves no action
needed of established auction houses. We can also regulate what `jobTypes` we want to subscribe to and can even say that
we want to receive every auction that is published, even if the `jobType` is not handled by our auction house. For the
communication between the auction houses, a publishing auction house also needs to subscribe to the callback queue for
set auction. This means for a successful workflow the publisher needs 2 subscriptions for the bid and the results, and
the winner would need an established subscription to receive the auction and then add an additional subscription for the
winner announcement. The implemented MQTT communication is run through an existing MQTT client handling all
communication between the broker and the auction house. In each subscription, a listener is associated with the
subscription where the published content is handled.

We defined pros and cons for both in the context of the PITAS application.

When decentralization is the focus, WebSub is the go-to approach when comparing the two protocols. Having the
possibility of distribution hubs and even removing the directory with a decentralized crawl approach decentralizes
communication best. Additionally, through the existing HTTP-endpoints, WebSub is a good approach when other services
with no usage of WebSub or MQTT want to communicate with your application since they do not require a subscription.

A good use case for MQTT would be when centralization does not matter, and throughput is the main goal to achieve. This
would, for example, be useful for internal event-based communication of an organization, which would benefit a lot from
an MQTT approach.

### WebSub

| Pros                                                                                          | Cons                                                                                     |
|-----------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------|
| WebSub is built on HTTP, making it simple to implement, especially in web-based applications. | Scalability depends on the hub implementation                                            |
| Efficient delivery of updates without polling, reducing bandwidth                             | Uses HTTP for transport, which can introduce latency and overhead                        |
| Supports a hub-and-spoke model, allowing flexibility in architecture                          | Managing subscriptions and hubs can become complex with many clients or frequent updates |

### MQTT

| Pros                                                                                                   | Cons                                                                                     |
|--------------------------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------|
| Extremely lightweight, suitable for environments with limited bandwidth or resources                   | Needs a dedicated broker (HiveMQ) to manage communication, adding complexity             |
| Built for high-throughput, real-time systems; handles thousands of concurrent connections efficiently. | Complex handling of subscription. Subscribe and unsubscribe for currently needed topics. |
| Maintains a persistent TCP connection for faster message delivery and reduced latency                  |                                                                                          |

Overall, we would opt for WebSub over MQTT for the PITAS application. This choice is primarily driven by the superior
integration capabilities offered by HTTP and the well-defined REST API provided by WebSub. Since high throughput and
real-time updates are not critical requirements for our use case, WebSub aligns well with our needs. Additionally, a key
advantage of WebSub is that it eliminates the need for a dedicated broker, further simplifying the implementation.
