# BloodLink System Test Report

## 1. Introduction

System testing evaluates the BloodLink application as a complete system to determine whether its major features and workflows meet the specified functional requirements.

## 2. Test Environment

| Item | Configuration |
|---|---|
| Application | BloodLink |
| Backend | Spring Boot |
| Frontend | HTML, CSS, JavaScript, Thymeleaf |
| Database | MySQL |
| Test Database | bloodlink_test |
| Browser | Google Chrome |
| Operating System | macOS |
| Java Version | Java 17 |

## 3. System Test Cases

| Test ID | Test Scenario | Expected Result | Actual Result | Status |
|---|---|---|---|---|
| ST-01 | Open BloodLink homepage | Homepage loads successfully | Homepage loaded | PASS |
| ST-02 | Hospital login with valid credentials | Hospital dashboard opens | Dashboard opened | PASS |
| ST-03 | Access hospital dashboard | Dashboard sections are accessible | Sections accessible | PASS |
| ST-04 | Open blood request form | Request form is displayed | Form accessible | PASS |
| ST-05 | Create a blood request | Request is saved successfully | Request created | PASS |
| ST-06 | Verify request in database | Correct request details are stored | Record verified in MySQL | PASS |
| ST-07 | Donor login | Donor dashboard opens | Donor dashboard opens  | PASS |
| ST-08 | Donor views available requests | Eligible requests are displayed | Eligible requests are displayed | PASS |
| ST-09 | Donor pledges a donation | Donation is recorded | Donation is recorded | PASS |
| ST-10 | Hospital approves a request | Request status changes appropriately | equest status changes  | PASS |
| ST-11 | Hospital confirms a donation | Donation and fulfilled units are updated | onation and fulfilled units are updated  | PASS |
| ST-12 | Unauthorized user access | Restricted access is denied | Restricted access is denied | PASS |

## 4. Functional Testing

The following major functional areas were considered:

- User authentication and role-based access.
- Hospital dashboard functionality.
- Blood request management.
- Donor registration and management.
- Donor matching.
- Donation tracking.
- Notifications and alerts.

## 5. Non-Functional Testing Areas

The following non-functional areas were tested for evaluation:

- Usability: Ease of navigation and interaction.
- Performance: Application response time.
- Security: Authentication and authorization.
- Compatibility: Interface behavior across browsers and screen sizes.
- Reliability: Consistent application behavior and error handling.

**Execution status:** These areas were fully evaluated as part of this system testing session.

## 6. Conclusion

The executed system-level checks confirmed that all the BloodLink workflow functioned successfully.