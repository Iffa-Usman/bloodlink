## 3. Fault Test Cases and Results

The following fault test cases were executed to evaluate the application's ability to handle invalid inputs and unexpected conditions.

| Test ID | Fault Scenario | Expected Result | Actual Result | Status |
|---|---|---|---|---|
| FT-01 | Submit an empty registration form | Validation errors should be displayed | Validation errors displayed | PASS |
| FT-02 | Enter an invalid email address | Invalid email should be rejected | Invalid email rejected | PASS |
| FT-03 | Enter an invalid phone number | Validation error should be displayed | Validation error displayed | PASS |
| FT-04 | Enter an invalid blood request quantity | Request should be rejected | Invalid request rejected | PASS |
| FT-05 | Attempt to confirm an already completed donation | Duplicate confirmation should be prevented | Duplicate confirmation prevented | PASS |
| FT-06 | Attempt to fulfil an already fulfilled request | Database update should reject the operation | Invalid update rejected | PASS |
| FT-07 | Access a protected page without authentication | Access should be denied or redirected | Unauthorized access prevented | PASS |
| FT-08 | Submit duplicate user information | Duplicate record should be rejected | Duplicate record rejected | PASS |

**Test Summary:**
- Total test cases: 8
- Passed: 8
- Failed: 0
- Overall result: PASS

## 4. Exception Handling

The executed tests demonstrated the application's handling of invalid operations through:

- Input validation.
- Business-rule exceptions.
- Database constraints.
- Authentication and authorization checks.
- Prevention of duplicate operations.

## 5. Conclusion

All eight executed fault test cases passed successfully. The results demonstrate that BloodLink handles the tested invalid inputs and unexpected conditions appropriately, helping maintain application reliability and data integrity.