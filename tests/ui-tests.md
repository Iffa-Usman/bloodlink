# BloodLink – UI Testing Report

## 1. Testing Overview

**Project:** BloodLink – Blood Donor and Emergency Request Network  
**Testing Type:** User Interface (UI), Responsive Design, Accessibility and Form Validation  
**Browser:** Google Chrome  
**Testing Tool:** Chrome Developer Tools  

### Objectives
- Verify that the application interface works across different screen sizes.
- Check navigation and usability.
- Test keyboard-only accessibility.
- Verify form validation and error messages.
- Evaluate accessibility using Lighthouse.

---

## 2. Responsive Design Testing

The application was tested using Chrome DevTools responsive mode at three viewport sizes:

| Device | Viewport Width | Viewport Height |
|---|---:|---:|
| Mobile | 360 px | 800 px |
| Tablet | 768 px | 1024 px |
| Desktop | 1280 px | 900 px |

### 2.1 Screenshot Evidence

**Evidence location:** `report/ui/screenshots/`

### 2.2 Responsive Layout Evaluation

The following elements were checked at each viewport size:

- Navigation and menus
- Text readability
- Dashboard cards and tables
- Form fields and buttons
- Horizontal scrolling and content overflow
- Alignment and spacing

## 3. Keyboard Accessibility Testing

### Objective
To verify that users can navigate the donor flow using a keyboard without relying on a mouse.

### Testing Procedure
1. Opened the BloodLink application.
2. Logged out of the application.
3. Used the Tab key to navigate between interactive elements.
4. Used Enter to activate links and buttons.
5. Used Space where appropriate to activate controls.
6. Logged in using donor credentials.
7. Navigated through the donor dashboard.

### Test Result

| Test ID | Test Description | Expected Result | Actual Result | Status |
|---|---|---|---|---|
| UI-09 | Navigate using Tab | Focus moves between interactive elements | Successfully navigated | PASS |
| UI-10 | Activate links using Enter | Selected link opens | Worked successfully | PASS |
| UI-11 | Navigate donor login form | User can reach and fill form fields | Successfully completed | PASS |
| UI-12 | Navigate donor dashboard using keyboard | Dashboard can be navigated without a mouse | Successfully completed | PASS |

**Overall Result:** PASS

**Observation:** The donor flow was successfully navigated using keyboard controls without using a mouse.

---

## 4. Form Validation Testing

The following validation scenarios should be executed on the relevant BloodLink forms.

| Test ID | Test Scenario | Test Input | Expected Result | Actual Result | Status |
|---|---|---|---|---|---|
| UI-13 | Submit form with empty required fields | Empty fields | Empty Required-field shown | page moves back to the empty required fields | pass |
| UI-14 | Enter an invalid phone number | Incorrect phone format | Phone number field highlited | phone  umber text field highlighted and user not created | Pass |
| UI-15 | Enter a short password | Password below minimum length | Password field highlighted | password field highlighted and page moves back | Pass |
| UI-16 | Register donor below minimum age | Age: 17 | Age field highlited | age field highlited as invalid input | Pass |
| UI-17 | Enter invalid blood request units | Units: 11 | Validation rejected | units field highlighted and page moves up | Pass |
| UI-18 | Enter invalid latitude | Latitude: 95 | Latitude filed highlited | latitude field highlighted | Pass |

---

## 5. Lighthouse Accessibility Testing

**Tool:** Google Chrome Lighthouse  
**Category:** Accessibility  
**Purpose:** Evaluate accessibility issues in the application interface.

| Audit | Accessibility Score | Evidence | Status |
|---|---|---|---|
| Before fixes | 100 | Lighthouse before-fixes screenshot | completed |
| After fixes | not required | not available | not applicable |

### Accessibility Checks
- Color contrast
- Accessible names for buttons and links
- Form labels
- Image alternative text
- Heading structure
- Keyboard accessibility

**Note:** Lighthouse scores and findings will be added after running the accessibility audit.

---

## 6. Defects and Observations

During the completed UI testing activities, no defects were identified.

| Defect ID | Description | Severity | Page | Status |
|---|---|---|---|---|
| - | No defects identified | - | - | - |


---

## 7. Conclusion

UI testing was performed on the BloodLink application using Google Chrome and Chrome Developer Tools.

The main application pages were captured at desktop, tablet and mobile viewport sizes. Keyboard-only testing of the donor flow was also completed successfully.

Keyboard-only testing of the donor flow was successfully completed using Tab, Enter and Space without relying on a mouse. The initial Lighthouse accessibility audit achieved a score of 100/100. No defects were identified during the completed UI testing activities.

