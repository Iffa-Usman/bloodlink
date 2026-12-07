# Personal Design Review – Iffa

**Project:** BloodLink – Blood Donor and Emergency Request Network  
**Review Type:** Personal Design Review  
**Reviewer:** Iffa  
**Review Scope:** UML Class Diagram, ER Diagram, Java Model Classes and Database Schema

## 1. Objective

The purpose of this review is to evaluate whether the UML Class Diagram and Entity Relationship (ER) Diagram accurately represent the BloodLink application's implementation.

The review compares the diagrams with the Java model classes and the database schema to identify missing relationships, inconsistencies and possible design improvements.

## 2. Artifacts Reviewed

- `diagrams/UML-Diagram.png`
- `diagrams/ER-Diagram.png`
- `src/main/java/com/bloodlink/model/`
- `src/main/resources/schema.sql`

## 3. UML Class Diagram Review

The UML Class Diagram represents the six main model classes:

- AppUser
- Donor
- Hospital
- BloodRequest
- Donation
- Notification

It also includes the enumerations Role, BloodGroup, Urgency, RequestStatus and DonationStatus.

### Positive observations

1. The main model classes and their attributes match the inspected Java implementation.
2. The relationships between users, donors and hospitals are represented.
3. The relationships between hospitals, blood requests, donors and donations are included.
4. The enumerations represent the application's predefined roles, blood groups, urgency levels and statuses.
5. The calculated `distanceKm` attribute is included in Donor and BloodRequest.

### Findings

| ID | Finding | Priority |
|---|---|---|
| DR-01 | The class diagram includes calculated `distanceKm` attributes, which are not persisted in the database. | Low |
| DR-02 | The diagram focuses on model classes and does not represent controllers, services or repositories. | Low |

**Recommendation:** Keep the model diagram focused on domain classes. If a complete architectural view is required, prepare a separate component or architecture diagram.

## 4. ER Diagram Review

The ER Diagram represents all six database tables:

- users
- donors
- hospitals
- blood_requests
- donations
- notifications

### Positive observations

1. Primary keys are identified for all six tables.
2. Foreign-key relationships are represented.
3. The unique email constraint on users is recognized.
4. The unique user relationship in donors and hospitals is represented.
5. The unique donor-request combination in donations is documented in the schema.
6. The optional relationship between notifications and blood requests is represented.

### Findings

| ID | Finding | Priority |
|---|---|---|
| DR-03 | The ER diagram should explicitly document the composite unique constraint on `(donor_id, request_id)` in donations. | Medium |
| DR-04 | The ER diagram should distinguish mandatory and optional foreign-key relationships, especially the nullable `notifications.request_id`. | Medium |

**Recommendation:** Preserve the database constraints in the diagram documentation so that the ER diagram communicates both relationships and integrity rules.

## 5. Design-to-Implementation Consistency

The reviewed diagrams generally match the Java model classes and SQL schema.

The following relationships were verified:

- A user can have a donor or hospital profile.
- A hospital can create multiple blood requests.
- A donor can make multiple donations.
- A blood request can receive multiple donations.
- A donor can receive multiple notifications.
- A notification may optionally reference a blood request.

The `distanceKm` fields are calculated at runtime and are not database columns.

## 6. Overall Assessment

The class and ER diagrams provide a useful representation of BloodLink's core domain model and database structure.

The main entities, attributes and relationships are consistent with the inspected implementation. A few documentation improvements are recommended, particularly around database constraints and optional relationships.

No major structural mismatch was identified in the reviewed artifacts.

## 7. Conclusion

The personal design review confirms that the two diagrams provide a generally accurate representation of the inspected BloodLink implementation.

The identified findings are primarily documentation improvements. They should be addressed by updating the diagrams or adding explanatory notes where necessary.

**Reviewer:** Iffa  
**Review Status:** Completed