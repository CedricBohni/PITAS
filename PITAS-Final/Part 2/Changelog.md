# Changelog

**Group 2 - 1**

- **Cédric Dominique Bohni**: [cedricdominique.bohni@student.unisg.ch](mailto:cedricdominique.bohni@student.unisg.ch)
- **Rico Städeli**: [rico.staedeli@student.unisg.ch](mailto:rico.staedeli@student.unisg.ch)

---

This changelog contains all changes done in the second part of the course:

1. **Auction House:** In the second part of the course we implemented the auction house in the PITAS application.
2. **Scheduler adjustments:** To integrate the auction house into the existing PITAS application from the first part of
   the course we had to extend the capabilities of the existing scheduler. For this we implemented new endpoints to the
   scheduler handling external jobs sent by the auction house. Furthermore, we added the handling to send output data
   from a completed job to the auction house again.
3. **UUIDS:** In the implementation of the first part of the course we used different UUIDs for the different objects
   like jobs, scheduler and worker pool. With the implementation of the auction house, we changed the approach of UUIDs
   for the different representations of objects. In detail this is described in [ADR 21: UUIDs](ADR/ADR_21.md).
4. **Job UNASSIGNED status:** With the implementation of the auction house a new status for unassigned jobs was needed.
   Details in [ADR 38: Unassigned Jobs](ADR/ADR_38.md).
5. **Additional Workers:** In the implementation of the part 2 of the course we added additional workers to the PITAS
   application. This worker are capable to interact with a UFACTORY xArm7 Robot via it's thing description (TD). The
   second worker is capable to read sensor data via CoAP. Details can be found in [ADR 28](ADR/ADR_28.md)
   and [ADR 29](ADR/ADR_29.md).
6. **Credit System:** To handle auctions between auction houses we need credits to pay or get paid for jobs. We
   implemented a fully functional credit system capable to deposit and withdraw credits or request the current credit
   balance. Details in [ADR 20](ADR/ADR_20.md).
7. **Rerunning Jobs:** Unassigned jobs are rescheduled every 15 minutes. 
8. **Worker added event handling:** Worker pool sends new workers to auction house.