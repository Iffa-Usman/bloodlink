# Personal Code Review – Farda

**Project:** BloodLink – Blood Donor and Emergency Request Network  
**Reviewer:** Farda  
**Review Area:** Frontend Code  
**Files Reviewed:** HTML templates, CSS stylesheets and JavaScript files

## 1. Introduction

The purpose of this review is to evaluate the quality, readability, maintainability and consistency of the frontend code developed for BloodLink. The review was carried out on the final templates, `style.css` and `app.js` in the repository.

## 2. Code Review Checklist

| Review Area | What Was Evaluated |
|---|---|
| HTML Structure | Proper organization of HTML elements and page structure |
| CSS Organization | Consistency of styling, spacing and layout |
| JavaScript | Organization and functionality of client-side scripts |
| Naming Conventions | Meaningful names for classes, IDs and variables |
| Reusability | Reuse of common layouts and styling |
| Responsiveness | Support for mobile, tablet and desktop layouts |
| Accessibility | Labels, keyboard navigation and accessible controls |
| Maintainability | Code readability and ease of future modifications |

## 3. Frontend Files Reviewed

The review covered the following frontend areas:

- Home page and shared layout
- Login and registration pages
- Donor dashboard and profile
- Hospital dashboard and related pages
- Blood request form
- Administrator dashboard
- Shared CSS and JavaScript resources

## 4. Review Findings

| No. | Review Area | Observation | Recommendation | Status |
|---|---|---|---|---|
| 1 | HTML Structure | The generated design repeated the same header, navigation and footer in all 12 pages. | Keep them in one shared layout file. | Fixed: `fragments/layout.html` provides header, messages and footer. |
| 2 | Reusability | Status and urgency badges and blood-group stamps were repeated in every table and card. | Use shared fragments. | Fixed: the `badge` fragment is used 8 times and the `stamp` fragment is used on cards and tables. |
| 3 | CSS Organization | The dark-mode and profile-card corrections were added at the end of `style.css` as separate blocks that override earlier rules. | Merge these rules into the main sections when the stylesheet is next maintained. | Open (low). |
| 4 | HTML Structure | Three inline `style` attributes remain: two in `donor/dashboard.html` and one in `hospital/request-detail.html`. | Move them into named CSS classes. | Open (low). |
| 5 | JavaScript | `app.js` handles confirmations, the phone menu, the birth-date range, the units buttons and the note counter. Each feature checks that its element exists, and the pages still work with JavaScript turned off. | No change needed. | No defect. |
| 6 | Validation | The browser requires a password of at least 8 characters, but the server only checks that the password is not empty. | Add the same length check on the server. | Open: reported to the back-end owner. |
| 7 | Data display | After a validation error, the date input would lose the birth date because of the date format. | Write the value explicitly as `yyyy-MM-dd`. | Fixed in `register-donor.html`. |
| 8 | Responsiveness | Tables turn into stacked cards on phones, and the layout was captured at 360, 768 and 1280 pixel widths. | No change needed. | No defect. |
| 9 | Accessibility | Every input has a label, a skip link and visible focus styling are present, and urgency and status are written as words as well as colours. The Lighthouse accessibility score was 100. | No change needed. | No defect. |
| 10 | Naming Conventions | CSS classes use consistent lower-case hyphenated names, and file names follow the page names. | No change needed. | No defect. |

## 5. Overall Assessment

The frontend code is consistent and reusable after the shared layout and the badge and stamp fragments were introduced. Three low-risk items remain open: the appended CSS blocks, the three inline styles and the server-side password length check.

## 6. Conclusion

The personal code review found no blocking defects. Three findings were fixed during development and the remaining open items are recorded above for future maintenance.