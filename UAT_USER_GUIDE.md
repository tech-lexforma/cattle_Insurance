# Cattle Insurance App — UAT User Guide

Use this guide to demonstrate and test the cattle-insurance workflow from the Android app.

## Before starting

1. Install [app-debug.apk](app/build/outputs/apk/debug/app-debug.apk) on an Android phone or emulator.
2. Allow Internet access. Google Maps also needs Internet access.
3. Use the UAT accounts provided below. All listed accounts use PIN `1234`.
4. For evidence upload, keep a small PDF, JPG, PNG, or WebP file on the device. Maximum allowed size is 10 MB.

## UAT accounts

| Role | Phone |
|---|---|
| Farmer | `9876543210` |
| Office Assistant / Assigner | `7777777777` |
| Office Attender | `8888888888` |
| Veterinarian 1 | `9000004001` |
| Veterinarian 2 | `9000004002` |
| Veterinarian 3 | `9000004003` |
| Extension Agent 1 | `9000004101` |
| Extension Agent 2 | `9000004102` |
| Extension Agent 3 | `9000004103` |
| Camp In-charge | `9000004201` |
| Senior Officer | `9000004301` |

If a user has no assigned work, their queue correctly displays an empty state. Use another seeded UAT user or create a case first.

## Basic navigation

- **Home**: dashboard and summary cards.
- **Tasks / Requests / Claims**: your current queue, depending on role.
- **Profile**: user details, language, profile photo, and logout.
- Use the back button to return to the previous queue.
- Pull down a queue to refresh it from Supabase.

## Demo 1 — Office Attender creates a request with evidence

This demonstrates the live workflow and Supabase Storage upload.

1. Log in as **Office Attender**.
2. Open **New Request**.
3. Enter a registered ear tag and select the returned animal/farmer.
4. Select a request type, enter a subject and description.
5. Tap **Add Attachment** and select a PDF or image from the device.
6. Tap **Submit Request**.
7. Confirm the evidence-upload message and request-success dialog.

Result:

- A live `SERVICE_REQUEST` is created.
- The file is placed in Supabase Storage bucket `workflow-evidence`.
- Its metadata is saved in `workflow_documents`.
- The case becomes available for Office Assistant assignment.

## Demo 2 — Office Assistant assigns field staff

1. Log in as **Office Assistant / Assigner**.
2. Open pending requests/work.
3. Open the request created in Demo 1.
4. Select **Assign Personnel**.
5. Choose an Extension Agent for a field/service visit, or a Veterinarian where appropriate.
6. Confirm assignment.

Result:

- Backend validates the assignee role.
- The case owner and task assignee are updated.
- The case appears in the selected field worker’s live queue.

## Demo 3 — Extension Agent enrollment

Use an enrollment assigned to an Extension Agent.

1. Log in as **Extension Agent**.
2. Open **Tasks** and pull to refresh.
3. Open the enrollment task.
4. Complete the field/KYC details.
5. Tap **Muzzle Enrollment** and complete the capture.
6. Tap **BCS** and save the body-condition score.
7. Complete remaining required enrollment details.
8. Open **Review and Submit** and confirm farmer consent.
9. Submit the enrollment.

Result:

- Field Enrollment, Muzzle Enrollment, and BCS Capture are completed as separate server tasks.
- Submission is blocked until all three are completed.
- On success, status becomes `ENROLLMENT_SUBMITTED` and moves to Camp In-charge.

### Optional Vet support

If the EA needs help with enrollment, use **Send to Vet for Support**. The Vet completes support, then the enrollment returns to EA to continue. EA cannot request policy corrections directly.

## Demo 4 — Farmer raises a claim

1. Log in as **Farmer**.
2. Open **Claims**.
3. Tap **Start Claim**.
4. Select an insured animal, incident type, location, and description.
5. Submit the claim.
6. Return to **Claims** and refresh if needed.

Result:

- Backend confirms the farmer owns the selected animal.
- A `CLAIM_SUBMITTED` case is created.
- The claim moves to Office Assistant for Vet assignment.

## Demo 5 — Veterinarian submits postmortem/report

1. Log in as the Vet assigned by Office Assistant.
2. Open **Tasks** and refresh.
3. Open the assigned claim/postmortem task.
4. Complete the postmortem/report flow.
5. Submit the report.

Result:

- Status changes to `VET_REPORT_SUBMITTED`.
- The claim moves to Camp In-charge review.

## Demo 6 — Camp In-charge review

1. Log in as **Camp In-charge**.
2. Open the live review queue and refresh.
3. Open the submitted enrollment, service request, or vet report.
4. Choose the appropriate action:
   - **Approve**
   - **Return for correction** with a reason
   - **Reject** with a reason

Result:

- Enrollment approval activates the policy workflow.
- Service request approval resolves the request.
- Claim approval forwards the claim to Senior Officer.

## Demo 7 — Senior Officer decision and payout

1. Log in as **Senior Officer**.
2. Open the live task queue and refresh.
3. Open a claim approved by Camp In-charge.
4. Choose one of:
   - **Approve Claim**
   - **Reject Claim**
   - **Request Re-examination**
5. For an approved claim, open the approved-case screen and tap **Trigger Payout Demo**.

Result:

```text
CAMP_REVIEW_APPROVED
→ CLAIM_APPROVED
→ payout PENDING
→ CLAIM_PAID
```

For re-examination, the case returns to Office Assistant, who assigns a Vet again.

## Profile picture demo

1. Open **Profile**.
2. Tap the upload/photo icon.
3. Select **Choose from Gallery** or **Capture Photo**.
4. Select/capture an image.
5. Wait for the success message.

Result:

- Image is resized and uploaded to Supabase Storage bucket `user_profiles`.
- The user’s `profile_picture` record is updated.

Extension Agent profile upload opens the same live Profile upload screen.

## Live heatmap demo

1. Log in as **Senior Officer**.
2. Open the Senior Officer dashboard.
3. Wait for the Google Map to load.
4. View hotspot markers and the colour heatmap.

The map uses live operational case data from Supabase:

- last 30 days of Claims and Service Requests
- grouped by farmer village
- current case count and affected-farmer count
- severity based on active cases

The heatmap refreshes when the dashboard opens, when the filter is used, and every 30 seconds while the screen remains open.

## Expected status flow

```text
Farmer / Office Attender creates case
→ Office Assistant assigns EA or Vet
→ EA / Vet completes assigned work
→ Camp In-charge reviews
→ Senior Officer decides claim when required
→ Farmer sees final status
```

## If something does not appear

1. Pull down to refresh the queue.
2. Leave the queue and open it again.
3. Confirm the correct role account is logged in.
4. Confirm the case was assigned to that role/user.
5. Confirm Internet is enabled.
6. For map issues, confirm Google Maps services and Internet are available on the device.

## UAT scope

This is an MVP/UAT build. Payouts are demo status transitions, muzzle/BCS AI values are demo-generated, and map village coordinates are UAT coordinates around Mandya. The workflow, evidence uploads, queues, status transitions, and heatmap aggregation use the deployed Supabase backend.
