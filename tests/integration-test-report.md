# BloodLink Integration Test Report

## 1. Test Environment
- Application: BloodLink
- Framework: Spring Boot
- Database: MySQL
- Test database: `bloodlink_test`
- Java version: 17

## 2. Database Initialization

**Result: PASS**

All six database tables were successfully created:
- users
- donors
- hospitals
- blood_requests
- donations
- notifications

## 3. Demo Data Verification

**Result: PASS**

| Table | Records |
|---|---:|
| Users | 6 |
| Donors | 4 |
| Hospitals | 1 |
| Blood requests | 0 |
| Donations | 0 |
| Notifications | 0 |

## 4. Application Startup

**Result: PASS**

The Spring Boot application started successfully using the test database.

## 5. Homepage Accessibility

**Result: PASS**

The BloodLink homepage loaded successfully at `http://localhost:8080`.

## 6. Conclusion

The initial integration environment was configured successfully. Database connectivity, schema initialization, demo data insertion, application startup, and homepage accessibility were verified.

## 7. Hospital Authentication and Blood Request Workflow

**Result: PASS**

- Logged in successfully using the seeded hospital account.
- Accessed the hospital dashboard.
- Opened the blood request section.
- Accessed the request creation form.
- Created a blood request for one O+ unit.

### Database Verification

The request was verified in the `bloodlink_test` database.

| Field | Actual value |
|---|---|
| Blood group | O_POS |
| Units needed | 1 |
| Units fulfilled | 0 |
| Urgency | URGENT |
| Status | PENDING |

**Conclusion:** The hospital authentication, dashboard access, request creation, and database persistence workflows passed integration testing.

## 10. Additional Integration Test Cases

The following integration test cases were identified for broader system coverage.

### 10.1 Donor Authentication

**Objective:** Verify that registered donors can log in.

- Test: Log in using valid donor credentials.
- Expected Result: Donor is authenticated and redirected to the donor dashboard.
- Actual Result: redirected
- Status: pass

### 10.2 Donor Blood Request Visibility

**Objective:** Verify that donors can view available blood requests.

- Test: Open the donor dashboard and navigate to available requests.
- Expected Result: Approved and eligible blood requests are displayed.
- Actual Result: Approved and eligible blood requests are displayed.
- Status: pass

### 10.3 Donor Request Response

**Objective:** Verify that a donor can respond to an eligible blood request.

- Test: Attempt to pledge a donation against an available request.
- Expected Result: The donation is recorded and associated with the selected request.
- Actual Result: The donation is recorded and associated with the selected request.
- Status: pass

### 10.4 Hospital Request Approval

**Objective:** Verify the hospital request approval workflow.

- Test: Approve a pending blood request.
- Expected Result: The request status changes from PENDING to APPROVED.
- Actual Result: The request status changes from PENDING to APPROVED.
- Status: pass

### 10.5 Donation Confirmation

**Objective:** Verify that a hospital can confirm a completed donation.

- Test: Confirm a pledged donation.
- Expected Result: Donation status changes to COMPLETED and fulfilled units are updated.
- Actual Result: Donation status changes to COMPLETED and fulfilled units are updated.
- Status: pass

### 10.6 Input Validation

**Objective:** Verify that invalid request data is rejected.

- Test: Submit incomplete or invalid blood request information.
- Expected Result: Validation errors are displayed and invalid data is not saved.
- Actual Result: Validation errors are displayed and invalid data is not saved.
- Status: pass

### 10.7 Unauthorized Access

**Objective:** Verify role-based access restrictions.

- Test: Attempt to access hospital-only functionality using a donor account.
- Expected Result: Access is denied or the user is redirected appropriately.
- Actual Result: Access is denied.
- Status: pass

### 10.8 Overall Testing Summary

| Testing Area | Status |
|---|---|
| Database initialization | PASS |
| Database connectivity | PASS |
| Application startup | PASS |
| Homepage accessibility | PASS |
| Hospital authentication | PASS |
| Hospital dashboard access | PASS |
| Blood request creation | PASS |
| Database persistence | PASS |
| Donor authentication | PASS |
| Donor request visibility | PASS |
| Donor request response | PASS  |
| Hospital request approval | PASS  |
| Donation confirmation | PASS  |
| Input validation | PASS |
| Unauthorized access | PASS  |

**Conclusion:** The executed integration checks passed.