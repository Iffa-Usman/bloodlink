# BloodLink – Test Execution Report

## 1. Overview

**Project:** BloodLink  
**Testing type:** Automated unit and service-level testing  
**Testing framework:** JUnit 5  
**Build tool:** Maven  
**Java version:** 17  
**Execution date:** 7 December 2026  
**Command:** `mvn clean test`

## 2. Test Execution Summary

| Metric | Result |
|---|---:|
| Total tests executed | 64 |
| Passed | 64 |
| Failed | 0 |
| Errors | 0 |
| Skipped | 0 |
| Overall result | PASS |
| Build status | BUILD SUCCESS |

## 3. Test Class Results

| Test class | Tests | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| BloodGroupTest | 5 | 0 | 0 | 0 |
| RequestServiceTest | 8 | 0 | 0 | 0 |
| DonorMatchingServiceTest | 9 | 0 | 0 | 0 |
| GlobalControllerAdviceTest | 4 | 0 | 0 | 0 |
| DonationServiceTest | 12 | 0 | 0 | 0 |
| RequestExpiryServiceTest | 2 | 0 | 0 | 0 |
| UrgencyTest | 5 | 0 | 0 | 0 |
| AccountServiceTest | 10 | 0 | 0 | 0 |
| GeoDistanceTest | 6 | 0 | 0 | 0 |
| DonorEligibilityTest | 3 | 0 | 0 | 0 |
| **Total** | **64** | **0** | **0** | **0** |

## 4. Testing Coverage by Area

The executed test classes cover the following areas:

- **Blood groups and urgency:** Validation of blood group and urgency-related model behaviour.
- **Request management:** Request creation and approval service behaviour.
- **Donor matching:** Matching donors against blood requests.
- **Donation management:** Donation pledging and hospital confirmation workflows.
- **Account management:** Donor profile and hospital location updates.
- **Donor eligibility:** Donor eligibility rules.
- **Geographical calculations:** Distance calculation logic.
- **Request expiry:** Expiration of requests and handling of open pledges.
- **Exception handling:** Global controller advice behaviour.

## 5. Execution Outcome

All 64 automated tests completed successfully. No test failures, errors, or skipped tests were reported.

Maven completed the clean test build with the status **BUILD SUCCESS**.

## 6. Defect Summary

No automated test failures or errors were observed during this execution.

This result does not establish that the entire application is defect-free. Manual system testing, browser testing, deployment verification, and additional edge-case testing should be considered separately.

## 7. Conclusion

The automated test execution was successful. All 64 tests passed, providing evidence that the tested application components behaved as expected under the tested conditions.
