# BloodLink Approval Workflow Walkthrough

## 1. Objective

To document the approval workflow of BloodLink and describe how hospitals and donors interact during the blood donation process.

## 2. Workflow Overview

1. Hospital logs into its account.
2. Hospital creates a blood request by providing the required details.
3. The request is submitted and stored with PENDING status.
4. An authorized administrator reviews the request.
5. The request is approved or rejected.
6. Approved requests become available for eligible donors.
7. Donors can respond to available requests by pledging donations.
8. The hospital confirms completed donations.
9. The system updates donation records and fulfilled blood units.

## 3. Expected System Behavior

- Requests should be stored with the correct information.
- Only authorized users should approve or reject requests.
- Donors should only respond to eligible requests.
- Donation confirmation should update the relevant records.
- Fulfilled requests should reflect the required number of units.

## 4. Walkthrough Observations

The hospital request creation workflow was accessed and tested successfully. A test request was created and verified in the database with PENDING status.

The remaining approval and donation workflow steps are documented as expected system behavior and were not verified during this walkthrough.

## 5. Conclusion

The walkthrough documents the intended approval and donation lifecycle of BloodLink. Hospital request creation and database persistence were verified, while the remaining workflow stages require separate verification.