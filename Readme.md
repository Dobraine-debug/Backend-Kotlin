**INSTALLATION AND STARTING**

The Project comes pre-packaged, so no installation is necessary. 

Simply run *Start\_linux* or *Start\_windows* depending on the operative system.


**TESTING FUNCTIONALITY**

The code has been somewhat modified to properly test all functionalities. Once
the service is running, go to http://localhost:8080/bootstrap. This will create
the rows in the database. To avoid duplicates, the service will now also check
if the database is already full and, if that is the case, skip inserting the
rows once again.
Once the database is confirmed, it will automatically redirect you to the
booking page.

**1. Searching for seats**
Simply select the number, row and click "check availability". The page will show
a message to indicate whether the seat is available or not.

**2. Unavailable seats**
To make testing easier, seat C 12 will always be unavailable when the database
is initialized. Searching for it should display a message that it is not available.

**3. Booking seats**
Additionally, an new post-endpoint has been made to book a seat once it has been
located. If you search for a seat and it is marked as available, an option will
appear to book it. Simply click the button "book" to confirm.
Now try searching for the same seat again, and it will marked as unavailable.
