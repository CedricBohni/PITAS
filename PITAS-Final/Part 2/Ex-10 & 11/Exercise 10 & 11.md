# Exercise 10 & 11

## Group 2 – 1

**Cédric Dominique Bohni:** cedricdominique.bohni@student.unisg.ch  
**Rico Städeli:** rico.staedeli@student.unisg.ch


---

## Reflection

In this assignment, we were tasked with implementing a decoupled worker to interact with the UFACTORY xArm7 Robot. The
implementation was based on the Thing Description (TD) of the robot.

### 1. Hard-Coded Information in the Worker

For each task, the following information had to be hard-coded into the worker:

- **Task 1:**
    - **Retrieving the URI of the Robot's TD:**  
      We hard-coded a POST request containing a SPARQL query to the search engine provided by the tutors. There we used
      the following curl request:
        ```bash
          curl -X POST 'https://api.interactions.ics.unisg.ch/search/searchEngine' \
          -H 'Content-Type: application/sparql-query' \
          --data-raw '
          @prefix td: <https://www.w3.org/2019/wot/td#>.
          select ?x
          where { ?x a td:Thing }
          '
    - **Sending New Positions to the Tool Center Point (TCP):**  
      The payload for the PUT request to send new positions to the TCP was hard-coded.
    - **Extracting TCP Values:**  
      For instance, extracting the `XCoordinate` value required hard-coding specific mappings, such as:
      ```java
      Double xCoordinate = (Double) coordinatesSchema.get("https://interactions.ics.unisg.ch/ufactory#XCoordinate");
      ```

- **Task 2:**  
  We hard-coded the complete method to retrieve humidity values using the Californium Library for CoAP requests.

- **Task 3:**  
  Similar to Task 1, we hard-coded the relevant parts for interacting with the Mirogate server's TD, including
  retrieving and processing specific parameters.

---

### 2. Advantages and Disadvantages of Using Hypermedia APIs

As we understand hypermedia APIs we think about HATEOAS. As an example we have a `GET Request` for orders:

```json
{
  "order_date": "2020-15-08T09:30:00",
  "total_price": 4.99,
  "status": "open",
  "payment_date": null,
  "items": [
  ],
  "links": [
    {
      "rel": "buyer",
      "href": "/customers/456"
    },
    {
      "rel": "payment",
      "href": "/orders/123/payment"
    },
    {
      "rel": "cancellation",
      "href": "/orders/123/cancellation"
    }
  ]
}
```

As we see here a client who requests the orders automatically gets the following links to request a buyer or the
corresponding payment.

#### **Advantages:**

1. **Loose coupling**

- Clients can interact with the API without knowing its internal structure or hardcoding endpoint paths, making them
  more resilient to changes.

2. **Dynamic Navigation**

- Hypermedia APIs guide clients through available actions via links embedded in responses.
- Reduces the need for clients to have hardcoded knowledge of endpoints.

#### **Disadvantages:**

1. **Complex Implementation**

- Creating and maintaining hypermedia-driven APIs is more complex than traditional REST APIs.
- The implementation complexity also increases on the client side because the client has to handle the logic.

By leveraging Hypermedia APIs, we can build robust, interoperable systems. However, careful consideration of the use
case is essential to balance the trade-offs between complexity and the benefits of decoupling.

---

### 3. Relation between Interface Definition Languages (IDLs) and Hypermedia APIs

Interface Definition Languages (IDLs) and Hypermedia APIs relate to one another as complementary approaches to defining
how clients and servers (or services) interact in a distributed system. While both aim to standardize communication,
they do so with fundamentally different philosophies and implications for coupling, flexibility, and evolution of
systems.
Interface Definition Languages (IDLs)
An IDL is a formalized way of defining the contract for client–server (or service–service) communication. It specifies
data structures (types) and methods (operations) that can be called. IDLs are often language-agnostic, enabling
automatic code generation in multiple programming languages. Examples of IDLs include:

1. **gRPC:** Uses .proto files, which define the data structures (via protocol buffers) and the RPC methods that can be
   invoked.
2. **Web Services:** Use WSDL (Web Services Description Language) as an IDL to define the structure of SOAP-based
   services.
3. **CORBA:** Uses its own IDL to define interfaces for distributed objects.

Implementations based on IDLs typically lead to a tightly coupled client-server relationship. This is because both the
client and the server must adhere to the predefined contract specified by the IDL. For example, in gRPC, any change to
the .proto file—such as modifying a method signature or data structure—requires corresponding updates in both the client
and server codebases to maintain compatibility. This tight coupling can hinder system evolution and make backward
compatibility challenging.

**Hypermedia APIs**

Hypermedia APIs, on the other hand, follow the principles of REST and focus on loose coupling and discoverability.
Instead of relying on a static contract like an IDL, they embed links and metadata within the responses themselves. This
enables clients to dynamically discover available actions and resources at runtime. Examples of Hypermedia APIs include:

1. **JSON API:** Uses a consistent JSON structure to provide resource representations and hypermedia links for
   navigation between related resources.
2. **HATEOAS (Hypermedia as the Engine of Application State):** A core principle of REST that emphasizes embedding
   actionable links and controls in resource representations.

Hypermedia APIs reduce coupling by allowing clients to interact with servers based on the runtime state of resources
rather than pre-defined contracts. For instance, if a server introduces a new feature or modifies a resource structure,
clients can adapt dynamically as long as the hypermedia links and semantics are preserved. This approach enables greater
flexibility and scalability but often requires more sophisticated client implementations capable of handling dynamic
behavior.

**Key Differences and Relationships**

The main differences between IDLs and Hypermedia APIs are:

1. **Coupling:** IDLs require both client and server to strictly adhere to a predefined contract, leading to tight
   coupling. Hypermedia APIs focus on loose coupling through runtime discoverability.
2. **Evolution:** IDLs make system evolution harder due to the need for synchronized updates, whereas Hypermedia APIs
   support gradual changes and backward compatibility.
3. **Complexity:** IDLs simplify client implementation by auto-generating client code. Hypermedia APIs require clients
   to be more dynamic and capable of interpreting links and metadata.

Despite these differences, the two approaches can complement each other. For example, a system might use an IDL like
gRPC for internal microservice communication (where high performance and strong typing are critical) while exposing a
RESTful Hypermedia API to external clients (to allow for greater flexibility and ease of use).

**Conclusion**

In summary, IDLs and Hypermedia APIs provide different methods for defining and facilitating client-server interactions.
IDLs like .proto files in gRPC or WSDL in SOAP prioritize performance and strong contracts but introduce tight coupling.
Hypermedia APIs, on the other hand, prioritize discoverability and loose coupling, enabling systems to evolve more
flexibly. The choice between the two depends on the specific requirements of the system, such as performance,
flexibility, and ease of maintenance.
