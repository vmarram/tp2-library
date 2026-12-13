# UC-07 Register a return

- **Goal:** record that a member brings a copy back.
- **Primary actor:** Librarian
- **Secondary actor:** Mail server (notification)
- **Preconditions:** the librarian is authenticated; the copy has an open loan.
- **Postconditions (success):** the loan is closed with a return date; the copy is
  available again, or kept aside if it is reserved.
- **Trigger:** a member brings back a copy.

## Main scenario
1. The librarian enters the inventory number of the copy.
2. The system finds the open loan.
3. The system closes the loan (return date = today).
4. The system checks whether the copy is reserved: no.
5. The system marks the copy available and confirms the return.

## Extensions
- 2a. No open loan for this copy: the system displays an error; end of the use case.
- 3a. The copy is returned late (extension point *late return*): the system runs the
  use case **Suspend the member**, then continues at step 4.
- 4a. The copy is reserved: the system keeps the copy aside and notifies the member
  who reserved it (through the Mail server); end of the use case.

## Rules
- A loan is late if the return date is after the due date (start date + 14 days).