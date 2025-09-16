Farmer Panel Features

🔑 Priority: Mid (after Officer panel is functional)

✅ Farmer dashboard with request status

✅ Farmer submits request for equipment (active season only)

✅ Farmer submits feedback after season

✅ Farmer views announcements

✅ Farmer sees warehouse assigned (if linked)

🟡 Optional: Allocation history with status

Entities/Views Required:

farmer_dashboard.html

equipment_request_form.html

feedback_form.html

request_status.html

Java Backend Required:

FarmerController.java

Request filtering by season/farmer

FeedbackService, SeasonService, RequestService

Business Rule Logic Enhancements

🔑 Priority: Critical (code-level enforcements)

✅ Only one request per farmer per equipment per season

✅ Reusable tools must be marked "returned" before new request

✅ Prevent approval if stock not enough

✅ Auto-decrement stock on approval

✅ Feedback must be season-bound

✅ Season must be active for any operation

Farmer Features

Submit equipment requests (already functional in backend).

View allocation history.

Submit feedback (UI integration with backend).

Seasonal restrictions (no duplicate allocation in the same season → validate in service layer).

Deliverables:

Farmer dashboard (farmer_home.html) populated with request history + feedback section.

Request-equipment form styled + validated.

Feedback submission + display.

Farmer workflows:
Requests agricultural inputs (based on available seasonal stock).

Views allocation history.

Submits public feedback about the process.

