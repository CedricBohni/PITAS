# 20. ADR: Credit System

Date: 2024-11-23

## Status

Accepted

## Context

To successfully implement auctions and their bidding system, a credit system is necessary. The auction house must
determine whether it has sufficient credits to start an auction for a new job. Additionally, user stories specify that
it should be possible to retrieve the current credit balance of the organization. Since no other application besides the
auction house requires the credit system, it is logical to integrate the credit functionality within the auction house.
Unlike other states managed by the auction house, a credit system requires persistent storage to maintain accurate
balances over time. We cannot afford to lose track of our balance on a system restart and are in need of data
consistency, integrity and fault tolance. Therefore, a database will be created to store the current credit balance of
the organization. This integration will also provide a clear external entry point, allowing external organizations to
monitor the current balance if needed.

## Decision

We decided to integrate the credit system into the auction house with the following features:

1. **Database Integration:** A database will be implemented to hold the persistent state of the organization's credit
   balance.
2. **API Endpoints:** New API endpoints will be added to retrieve, update, and interact with the credit balance.
3. **Auction Process Integration:** The auction process will be extended to include credit checks before starting an
   auction and to handle credit transfers as part of the bidding lifecycle.

## Consequences

Based of the decision to integrate the credit system into the auction house with a database the following consequences
were considered:

1. **Persistent Storage:** Implementing a database introduces the overhead of maintaining a persistent system but
   ensures data integrity and reliability for the credit balances.
2. **Enhanced Functionality:** External organizations can monitor the current credit balance through the provided API
   endpoints, increasing transparency and usability.
3. **Complexity in Auction Flow:** The auction process will require additional logic to handle credit checks and
   transfers, which may increase the complexity of implementation and testing.

Regarding possible future considerations we should look at:

1. **Security:** Sensitive financial data requires robust security measures to prevent unauthorized access or
   manipulation.


