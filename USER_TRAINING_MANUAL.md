# User training manual

## Sign in and orient

Use the address provided by your administrator. Demo seed accounts are listed in README; the administrator sets the initial `SEED_PASSWORD`. Never enter real personal, hospital or clinical information. The top bar identifies the demo environment. The navigation shows operational pages and, for administrators, user and audit pages. Sign out from the control beside your profile.

## Patients

Open Patients, search by name/contact, and optionally filter department or ACTIVE/INACTIVE. Add patient opens a labeled form. Use `Synthetic ...` names, an `@example.com` address, and a phone such as `FAKE-00000421`. Ages must be 0–120. Duplicate phone/email is blocked; search for the existing record instead of changing identifiers to evade the duplicate rule. Edit changes the service profile; View opens related enquiries, appointments, follow-ups, and communication history. Record communication logs a fictional contact and does not send a message.

## Enquiries

Add enquiry requires an existing patient, source, service reason, department, active staff owner, priority, and status. Keep notes about service coordination only. Use NEW, CONTACTED, and QUALIFIED to describe progress; CLOSED/CANCELLED record a closure timestamp. Choose Convert to create an appointment and set APPOINTMENT_SCHEDULED. Do not manually select that stage before a booking exists. View opens enquiry details and links to patient history.

## Appointments

Choose a consultant in the selected department and an available :00 or :30 start time. All times use Asia/Kolkata. The table accepts From/To dates; a one-day range is the daily view, and a seven-day range is the weekly view. Edit can reschedule or change status. Cancel asks for confirmation and retains the record. A 409 conflict means the doctor or patient already occupies that slot; choose another. Appointment history remains linked to the originating enquiry after cancellation.

Notify records a mock confirmation. Test failure deliberately simulates a provider outage and saves a FAILED notification with an error. This demonstration sends no email. The booking remains available when notification fails.

## Follow-ups

Choose patient and related enquiry and/or appointment ID, eligible staff owner, due time, channel and notes. Parent IDs must belong to that patient; find them in patient history. Overdue shows only PENDING tasks before the current clock. Due today filters the current Asia/Kolkata calendar day. You can combine these filters. Complete sets the completion timestamp and removes the task from pending overdue work. Edit can reopen it. Remind records a simulated follow-up notification; no external message is sent.

## Role-specific tasks

Administrators create staff, set roles/departments, enable/disable accounts, and inspect audit history. Scoped Doctor/Coordinator users require a department. Do not remove your own administrator access; the API rejects this. Receptionists can coordinate all departments. Coordinators can operate only in their department. Doctors view their department records and cannot write. Managers review organization dashboards and directories without write access.

## Errors and assistance

Required/invalid fields appear in the form error summary. A 401 requires signing in again; a 403 means insufficient role or department scope. A duplicate/conflict 409 should be resolved by finding the existing record or choosing a free slot. Loading and empty states distinguish fetching from no results. Use Tab/Shift+Tab, Enter, and Escape in forms; tables scroll on narrow screens and navigation collapses behind a menu.

If the server is unavailable, preserve your synthetic notes outside the form before reloading. Report the action, error message and fictional record ID; do not report passwords or JWTs.
