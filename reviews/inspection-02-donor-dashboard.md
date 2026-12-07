# Inspection 02 — Donor Dashboard

**Project:** BloodLink  
**File inspected:** `src/main/resources/templates/donor/dashboard.html`  
**Supporting files inspected:**
- `src/main/resources/static/js/app.js`
- `src/main/resources/templates/fragments/layout.html`
- `src/main/resources/static/css/style.css`

**Reviewer:** Iffa Usman  
**Review type:** Static code inspection

## 1. Inspection objective

To inspect the donor dashboard for usability, validation, accessibility, navigation, and implementation issues.

## 2. Areas inspected

### 2.1 Usability
- The dashboard displays donor information, blood group, location, eligibility status, matching requests, alerts, and donation history.
- Empty-state messages are provided when there are no matching requests, notifications, or donations.
- Donors can edit their profiles and pause or resume alerts.
- Pledge buttons are disabled when the donor is unavailable or not eligible.
- Request cards display hospital, location, urgency, remaining units, and expiry information.

**Result:** No confirmed usability defect found during static inspection.

### 2.2 Validation and confirmation
- Pledge and cancellation forms include `data-confirm` messages.
- The shared `app.js` file listens for form submissions and displays a confirmation dialog.
- If the user cancels the dialog, form submission is prevented.
- The shared layout includes `app.js` through the footer fragment.
- The dashboard uses Thymeleaf conditions to disable actions when the donor is unavailable or ineligible.

**Result:** Confirmation handling is implemented and connected. Actual server-side validation was not verified as part of this inspection.

### 2.3 Accessibility
- A skip-to-content link is provided in the shared header.
- Navigation elements have accessible labels.
- Decorative SVG elements use `aria-hidden="true"`.
- The donation history table includes a caption and column headers with `scope="col"`.
- Flash messages use `role="status"` and `role="alert"`.
- CSS includes `:focus-visible` styling.

**Result:** Several accessibility practices are present. A complete screen-reader and keyboard accessibility test was not performed.

### 2.4 Navigation
- The shared layout provides desktop and mobile navigation.
- Logged-in users can access their dashboard and log out.
- Donors have a link to their alerts section.
- The mobile menu supports closing through its JavaScript behaviour.

**Result:** No confirmed navigation defect found during static inspection.

### 2.5 Responsive design
The stylesheet contains:
- A responsive dashboard grid.
- A wider-screen layout for request cards.
- Mobile-specific media queries.
- Reduced-motion preferences.

**Result:** Responsive styling is implemented. Actual device and browser behaviour still requires runtime testing.

## 3. Findings

| Finding ID | Area | Description | Severity | Status |
|---|---|---|---|---|
| None | — | No confirmed defect identified during the static inspection. | — | No fix required |

## 4. Recommendations

These are additional verification activities, not confirmed defects:

1. Test the dashboard at mobile, tablet, and desktop widths.
2. Test pledge and cancellation confirmation dialogs in a browser.
3. Verify that unavailable and ineligible donors cannot pledge through the backend, not only through disabled buttons.
4. Test keyboard navigation and screen-reader announcements.
5. Verify that long hospital names, notes, and notification messages do not break the layout.

## 5. Conclusion

The inspected donor dashboard includes useful donor information, conditional actions, empty states, confirmation handling, accessibility features, and responsive styling.

No confirmed defect was identified from the files inspected.

**Review outcome:** Inspection completed — no confirmed defects recorded.