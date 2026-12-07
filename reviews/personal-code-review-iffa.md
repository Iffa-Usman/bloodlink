# Personal Code Review – Iffa

**Project:** BloodLink – Blood Donor and Emergency Request Network  
**Reviewer:** Iffa Usman  
**Files Reviewed:**
- `DonationService.java`
- `DonorMatchingService.java`
- `DonationRepository.java`
- `BloodRequestRepository.java`
- `DonationServiceTest.java`
- `DonorMatchingServiceTest.java`

## 1. Review Objectives

The purpose of this review was to evaluate the readability, maintainability, correctness, error handling, and test coverage of the donation management and donor matching components of BloodLink.

## 2. Positive Observations

### DonationService.java
- Uses constructor-based dependency injection.
- Applies `@Transactional` to important donation operations.
- Validates donor availability, blood-group compatibility, and donation eligibility.
- Checks hospital ownership before confirming donations.
- Uses custom `BusinessRuleException` exceptions for business-rule violations.
- Handles duplicate database entries using `DuplicateKeyException`.
- Uses logging to record important donation operations.

### DonorMatchingService.java
- Validates required blood-request information.
- Filters donors based on availability and donation eligibility.
- Uses blood-group compatibility rules.
- Applies geographical distance calculations and urgency-based search radii.
- Prioritizes nearby donors and uses area and blood-group matching as additional sorting criteria.
- Uses meaningful method names and separates matching logic into manageable operations.

### Repository Layer
- Uses parameterized SQL queries through `JdbcTemplate`.
- Uses `Optional` for methods that may not find a record.
- Uses `GeneratedKeyHolder` when inserting records.
- The donations table has a unique constraint on `(donor_id, request_id)`, helping prevent duplicate donor-request records at database level.

## 3. Issues and Improvement Opportunities

| ID | Observation | Recommended Improvement | Priority |
|---|---|---|---|
| CR-01 | The fulfilled-unit update reads the current count and writes the incremented value separately. Concurrent confirmations could cause an incorrect count. | Use an atomic conditional database update and check affected rows. | High |
| CR-02 | `markCompleted()`, `reactivate()`, and `updateStatus()` do not check affected-row counts or enforce all expected previous states in their SQL updates. | Add appropriate status conditions and verify affected rows. | Medium |
| CR-03 | The class comment in `DonorMatchingService` describes same-city-then-same-area fallback, but the implementation only accepts same-city donors when coordinates are unavailable. | Update the implementation or correct the documentation to match the intended behaviour. | Medium |
| CR-04 | `DonorMatchingService` assumes `findAvailable()` returns a non-null list. | Ensure the repository contract guarantees a non-null result or handle unexpected null results. | Low |
| CR-05 | Some validation and boundary cases are not covered by the existing unit tests. | Add tests for invalid inputs, radius boundaries, expiration, and other edge cases. | Medium |

## 4. Existing Test Coverage

### DonationServiceTest.java

The existing tests cover:
- Rejection of recently donating donors.
- Rejection of incompatible blood groups.
- Rejection of unavailable donors.
- Rejection of unapproved requests.
- Duplicate pledge prevention.
- Handling of database duplicate-key exceptions.
- Reactivation of cancelled pledges.
- Rejection of an already active pledge.
- Filtering incompatible and already answered requests.
- Urgency-based distance filtering and nearest-first ordering.
- Successful donation confirmation.
- Rejection of confirmation by another hospital.

### DonorMatchingServiceTest.java

The existing tests cover:
- Exclusion of recently donating donors.
- Same-area ranking.
- Blood-group compatibility.
- Exclusion of donors from another city when coordinates are unavailable.
- Nearest-donor prioritization.
- Urgency-based distance radii.
- Matching nearby donors from another city when coordinates are available.
- Ranking donors without coordinates after donors with known distances.
- Exact blood-group matching as a tie-breaker.

## 5. Additional Testing Recommendations

The following cases could improve test coverage:

1. Test null requests, missing blood groups, and blank cities in donor matching.
2. Test donors exactly at and just beyond the urgency-radius boundary.
3. Test expired blood requests during pledge creation.
4. Test confirmation when fulfilled units have already reached the required quantity.
5. Test successful donation cancellation and unauthorized cancellation.
6. Test repository updates that affect zero rows.
7. Test concurrent donation confirmations.

These are recommended additional tests; they are not claimed to have failed in the current test suite.

## 6. Overall Assessment

The reviewed components demonstrate good separation of responsibilities, business-rule validation, database interaction, and use of automated unit tests.

The main areas for improvement are concurrency safety during donation confirmation, checking database update results, consistency between documentation and implementation, and expanding edge-case test coverage.

Overall, the reviewed code provides a solid foundation for BloodLink. Addressing the identified improvements would make the donation workflow more reliable and the donor matching logic easier to maintain.

**Review Status:** Completed – improvement recommendations documented.

## 8. Follow-up: Resolution of Review Findings

### CR-01: Concurrency issue in donation confirmation

**Original severity:** High  
**Status:** Fixed and retested

**Problem:** The previous implementation calculated fulfilled units in Java and then overwrote the database value. Concurrent confirmations could cause lost updates.

**Solution implemented:**
- Replaced the previous update with an atomic SQL increment.
- Added conditional status checks to prevent duplicate donation confirmations.
- Automatically marks a request as FULFILLED when its required units are reached.
- Used the existing transactional service method to ensure failed operations roll back.

**Verification:** Updated the corresponding unit test and successfully executed the Maven test suite.

**Result:** All 64 automated tests passed with zero failures and zero errors.