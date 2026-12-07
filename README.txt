BloodLink
=========

Blood donor and emergency request network (course project back end).

How to run
----------

You need Java 17, Maven, and MySQL 8 running on localhost.

The app creates the database "bloodlink" and the tables by itself
(spring.sql.init.mode=always and createDatabaseIfNotExist=true).

Default connection, overridable by environment variables:

  DB_URL       jdbc:mysql://localhost:3306/bloodlink?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
  DB_USER      root
  DB_PASSWORD  root
  PORT         8080

Mail is off unless you set MAIL_ENABLED=true. Optional mail variables:
MAIL_HOST, MAIL_PORT, MAIL_USER, MAIL_PASSWORD.

  mvn test
  mvn spring-boot:run

Then open http://localhost:8080

Demo logins (created only when the users table is empty)
--------------------------------------------------------

  admin@bloodlink.test      Admin@123       ADMIN
  hospital@bloodlink.test   Hospital@123    HOSPITAL, Lahore, already verified
  donor1@bloodlink.test     Donor@123       O-, Gulberg, eligible
  donor2@bloodlink.test     Donor@123       A+, Gulberg, eligible
  donor3@bloodlink.test     Donor@123       B+, Johar Town, eligible
  donor4@bloodlink.test     Donor@123       O-, Model Town, donated 30 days ago (not eligible)

All four donors were born on 1998-05-10 and live in Lahore.
The seeded hospital is "Lahore General Hospital", 1 Mall Road.

Try this flow
-------------

1. Log in as the hospital and post a request (for example A+ in Gulberg, 1 unit).
2. Log in as the admin and approve it. donor1 (O-) and donor2 (A+) are alerted.
   donor3 has the wrong group. donor4 donated too recently.
3. Log in as donor2, pledge, then mark notifications seen.
4. Log in as the hospital, open the request, and confirm the pledge.
   The donor phone is shown on that page. The donor's next eligible date
   moves 90 days ahead, and a 1-unit request becomes FULFILLED.
5. A donor who opens /admin/dashboard or /hospital/dashboard is rejected.

Assumptions
-----------

- Urgency values are NORMAL, URGENT, and CRITICAL.
- Request statuses are PENDING, APPROVED, REJECTED, FULFILLED, and CLOSED.
- Donation statuses are PLEDGED, COMPLETED, and CANCELLED.
- Age is whole years from the birth date to today (18 and 65 are allowed).
- The donor dashboard lists APPROVED requests in the donor's city (any area) that the donor's blood group
  can serve and that the donor has no active pledge or donation for.
- "Same area" sorting ignores letter case. A blank request area does not prefer anyone. Area only matters as a tie
  breaker (and for donors without coordinates); distance decides the order when coordinates exist.
- nextEligible is null when the donor can donate today.
- A cancelled pledge stays in the table. If the donor pledges to the same request again, the same row is
  switched back to PLEDGED (the unique (donor, request) pair stays intact).
- A hospital can confirm a pledge only while the request is still APPROVED.
- A hospital sees donor phone numbers on its own request page, for donors who
  pledged (including completed or cancelled rows on that request).
- Dates use the server's local calendar date. The MySQL session timezone is UTC.
- mysql-connector-j is on the classpath because MySQL needs a JDBC driver.
  No other library was added.
- If root/root is not your MySQL account, set DB_USER and DB_PASSWORD before starting.
- SMTP timeouts are 5 seconds so a dead mail server cannot freeze an approval.
  When mail is disabled, the message is only written to the log.

Version 1.1 changes
-------------------

UPGRADING AN EXISTING DATABASE: version 1.1 adds a column (blood_requests.expires_at). The tables are only
created when they do not exist, so drop the old database once and let the app rebuild it with demo data:

  mysql -u root -proot -e "DROP DATABASE bloodlink;"

(Use your own password in place of root. All data in that database is lost, including requests you created.)

New or changed behaviour
  - Donor dashboard: "openRequests" now contains only requests the donor can answer.
  - Donor profile: GET /donor/profile shows a form; POST /donor/profile (phone, city, area) saves it.
  - Every page can use these model attributes: loggedIn (boolean), currentRole (DONOR, HOSPITAL, ADMIN or null)
    and unreadCount (unseen alerts for a donor, 0 for everyone else). They are NOT set on error pages,
    so templates must treat them as optional.
  - Change request CR-01: when an admin approves a request it gets expiresAt = now + app.request.expiry-hours
    (default 48, see Version 1.2 for the urgency rules). A job (RequestExpiryService, every app.request.expiry-check-ms, default 10 minutes, first run
    after 1 minute) cancels open pledges on expired requests and sets their status to EXPIRED.
    RequestStatus has a new value: EXPIRED.
  - A cancelled pledge can be made again.
  - A missing static file (for example /favicon.ico) now returns a 404 page instead of a 500 error.

Tests: version 1.1 runs 38 tests (it was 25).

Not done here (see the project plan): automated access tests (donor blocked from /admin), the real e-mail test,
the live deployment, and the legacy-matcher refactoring exercise for the report. See deployment/DEPLOYMENT.md.

Version 1.2 changes: location-based matching
--------------------------------------------

Donors, hospitals and requests now have a location (latitude and longitude).

  - Matching: a donor is matched when the request and the donor both have coordinates and the donor is inside the
    urgency radius: NORMAL 15 km, URGENT 40 km, CRITICAL 80 km. The nearest donor comes first. If either side has no
    coordinates, the old rule is used instead (same city, same area first). Blood group, availability and the
    90-day gap still apply.
  - The donor dashboard ("openRequests") uses the same rule and lists the nearest request first.
  - Alerts add "About 3.6 km from you." when the distance is known.
  - Expiry now depends on urgency: NORMAL = app.request.expiry-hours (48), URGENT = half (24), CRITICAL = a quarter
    (12), never less than 1 hour.
  - A request copies its hospital's location when it is created. When a hospital changes its location, its pending
    and approved requests move with it.
  - Donor sign-up, hospital sign-up and the donor profile now require latitude and longitude. Each page has a
    "Use my current location" button (browser location, works on localhost) and the two boxes can be typed by hand.
  - New page for hospitals: GET and POST /hospital/location (fields latitude, longitude).
  - The demo hospital and donors are seeded with coordinates in Lahore (hospital 31.5497, 74.3436).

UPGRADING: no need to drop the database. LocationSchemaPatch adds the six new columns on start and fills in the
coordinates of the demo hospital ("Lahore General Hospital") and of donors in the Lahore areas Gulberg, Johar Town and
Model Town. Donors and hospitals you registered yourself have no coordinates until they save their location (donors on
/donor/profile, hospitals on /hospital/location). Until then they are matched by city only.

For the front-end developer (contract changes)
  - New form fields: latitude and longitude on register-donor, register-hospital and donor/profile (th:field names
    "latitude" and "longitude"), and the new page hospital/location.html. static/js/location.js fills them from the
    browser when the page has a button with id "use-location", a span with id "location-status" and inputs with ids
    "latitude" and "longitude".
  - New values to show: req.distanceKm on donor/dashboard (null when unknown), hospital.latitude and
    hospital.longitude, and u.label for each urgency (for example "Urgent - donors within 40 km"), also
    u.radiusKm.
  - Unchanged: every other address, field and model attribute.

Tests: mvn test now runs 64 tests.
