# Cattle Insurance MVP — UAT Handover

Android cattle-insurance workflow application backed by Supabase. The application supports Farmer, Office Attender, Office Assistant/Assigner, Extension Agent, Veterinarian, Camp In-charge, and Senior Officer journeys.

This document is the implementation and UAT handover reference as of 2 December 2026.

## What is delivered

### Android frontend

The Android app is in `CattleInsurance/` and is built with Kotlin, Android Views/Data Binding, Retrofit, OkHttp, coroutines, and RecyclerView-based role queues.

The active cloud API base URL is:

`https://xfhjzhfyucmahbjosqhf.supabase.co/functions/v1/`

The role-facing UI is connected to the canonical `WorkflowRepository` for the following paths:

| Role | Delivered live screens and actions |
|---|---|
| Farmer | Live claims queue, live service-request queue, submit claim |
| Office Attender | Create live service request for a selected registered animal |
| Office Assistant / Assigner | Live personnel roster and live `ASSIGN` workflow action |
| Extension Agent | Live assigned queue, case-detail context, muzzle completion, BCS completion, field-enrollment completion, submit enrollment |
| Veterinarian | Live assigned task queue and postmortem/veterinary report submission |
| Camp In-charge | Role queue, approve/reject/review actions |
| Senior Officer | Role queue, approve, reject, request re-examination, demo payout |

The app has loading, empty, and API-error feedback on the live queues/actions added during the integration. Enrollment draft data is retained locally while the device is in use; the authoritative workflow status is stored on the server.

### Backend and database

Supabase project reference: `xfhjzhfyucmahbjosqhf`

Backend source is in `/Users/aakash/Desktop/lexforma`.

The backend uses Supabase Edge Functions and PostgreSQL. The workflow system is implemented in:

- Edge Function: `supabase/functions/workflow/index.ts`
- Migration: `supabase/migrations/20261202000100_workflow_cases.sql`
- Android API layer: `app/src/main/java/com/example/cattleinsurance/repository/WorkflowRepository.kt`

The deployed backend functions include login/registration, profile, villages/MPCS, animal and farmer lookups, farmer dashboard/requests/claims, assigner roster/work, and the canonical workflow function.

## Database model

The pre-existing application database includes users, farmers, animals, insurance policies, MPCS, villages, and operational records. The canonical workflow migration adds the following tables.

| Table | Purpose |
|---|---|
| `workflow_cases` | Parent case for Enrollment, Service Request, Claim, or Re-examination |
| `workflow_tasks` | Child work items such as field enrollment, muzzle, BCS, postmortem, and vet support |
| `workflow_events` | Immutable timeline/audit events for each state change |
| `workflow_documents` | Metadata for evidence stored in Supabase Storage |
| `workflow_payouts` | Claim payout amount, status, reference, and timestamps |

Useful case fields include `case_number`, `case_type`, `farmer_id`, `animal_id`, `status`, ownership/assignee fields, priority, notes, correction/rejection reasons, payment status, and timestamps.

Indexes exist for owner queues, farmer history, task lookup, and event timelines.

### Security model

All workflow writes go through the `workflow` Edge Function. It authenticates the caller and checks the role before applying a transition. The public Data API is not used by the mobile workflow.

For the MVP, the canonical workflow tables have RLS disabled and grants for the function credentials so deployed Edge Functions can execute workflow operations. Before production, replace this with RLS policies and a dedicated server-only database role; do not expose direct table access to untrusted clients.

## API contract

All workflow API calls require the app authorization header plus the Supabase publishable API key managed by `RetrofitInstance`.

| Method | Route | Use |
|---|---|---|
| `GET` | `/workflow?queue=mine` | User-specific assigned queue |
| `GET` | `/workflow?queue=role` | Camp/Senior role queue |
| `GET` | `/workflow?queue=all` | Farmer’s own cases; the server scopes results to the authenticated farmer |
| `POST` | `/workflow` | Create Enrollment, Service Request, Claim, or Re-examination case |
| `POST` | `/workflow/{caseId}/action` | Server-authorized transition/action |
| `POST` | `/workflow-evidence` | Upload JPEG, PNG, WebP, or PDF evidence and create its `workflow_documents` record |
| `GET` | `/disease-heatmap` | Senior Officer live operational case aggregation by farmer village |

Creation accepts `case_type`, `farmer_id`, `animal_id`, `policy_number`, `priority`, and `notes`.

For a signed-in Farmer, the server ignores the supplied farmer ID and resolves the farmer profile from the session. `animal_id` may be either the stable backend animal ID or the visible ear-tag number; the server resolves it and verifies ownership before creating the case.

Supported action names:

- `ASSIGN`
- `COMPLETE_TASK`
- `REQUEST_VET_SUPPORT`
- `VET_SUPPORT_COMPLETE`
- `SUBMIT_ENROLLMENT`
- `SUBMIT_VET_REPORT`
- `CAMP_APPROVE`, `CAMP_CORRECT`, `CAMP_REJECT`
- `SENIOR_APPROVE`, `SENIOR_REJECT`, `REQUEST_REEXAMINATION`
- `PAYOUT_INITIATE`, `PAYOUT_PAID`, `PAYOUT_FAILED`

`COMPLETE_TASK` accepts either a task ID or a task type. This allows the Muzzle and BCS screens to complete their live child task against the selected enrollment case.

### Evidence uploads

The `workflow-evidence` Edge Function accepts multipart uploads up to 10 MB for JPEG, PNG, WebP, and PDF evidence. It validates the authenticated caller’s relationship to the case, writes the object to the `workflow-evidence` Supabase Storage bucket, and inserts the immutable metadata record into `workflow_documents`.

The Office Attender request form uploads each file selected through **Add Attachment** immediately after the workflow case is created. UAT can demonstrate this using a PDF or image selected from the device. The upload has been verified against the deployed UAT project.

### Profile pictures and operational heatmap

Profile image upload is available through the shared Profile screen for Extension Agents as well as the generic user profile route. It supports gallery/camera image selection, image resizing, Supabase Storage upload to `user_profiles`, and `users.profile_picture` update. The deployed endpoint has been verified with an image upload.

The Senior Officer heatmap is live. `disease-heatmap` aggregates the latest 30 days of canonical Claim and Service Request cases by the farmer’s village, calculates active-case severity, and returns live hotspot coordinates/counts to the Google Maps heatmap renderer. The dashboard refreshes the live aggregation when opened or when the heatmap filter is selected.

## Canonical business workflow

### 1. Enrollment / new insured animal

1. Office workflow creates or assigns an `ENROLLMENT` case to an Extension Agent.
2. Server creates three required child tasks: `FIELD_ENROLLMENT`, `MUZZLE_ENROLLMENT`, and `BCS_CAPTURE`.
3. Extension Agent completes KYC/field data, captures muzzle enrollment, and records BCS.
4. Muzzle, BCS, and field completion are sent as individual live child-task actions.
5. If help is needed, EA can use `REQUEST_VET_SUPPORT`; Vet completes support with `VET_SUPPORT_COMPLETE`, returning ownership to EA.
6. EA submits only when all three required tasks are completed. The server rejects premature submission.
7. Case becomes `ENROLLMENT_SUBMITTED` and moves to Camp In-charge.
8. Camp In-charge approves (`ENROLLMENT_APPROVED`, policy active), requests correction, or rejects. EA cannot request corrections on their own.

### 2. Service request

1. Farmer or Office Attender creates a `SERVICE_REQUEST`.
2. Case starts as `REQUEST_SUBMITTED` and enters Office Assistant assignment.
3. Office Assistant assigns an Extension Agent or Veterinarian using `ASSIGN`.
4. Field work completes and moves to `REQUEST_AWAITING_REVIEW`.
5. Camp In-charge resolves, returns for correction, or rejects the request.
6. Farmer sees the final status in the live Requests queue.

### 3. Claim and postmortem

1. Farmer or Office Attender creates a `CLAIM` in `CLAIM_SUBMITTED`.
2. Office Assistant assigns a Veterinarian; the case becomes `VET_ASSIGNED`.
3. Vet completes postmortem/report submission with `SUBMIT_VET_REPORT`.
4. Case moves to Camp In-charge as `VET_REPORT_SUBMITTED`.
5. Camp approves to `CAMP_REVIEW_APPROVED` and sends it to Senior Officer, requests correction, or rejects.
6. Senior Officer approves (`CLAIM_APPROVED`, payout is `PENDING`), rejects, or requests re-examination.
7. Re-examination returns to Office Assistant for vet assignment, then follows Vet → Camp → Senior review again.
8. Payout moves through `PENDING` → `INITIATED` → `PAID`; final case status is `CLAIM_PAID`.

## Status and ownership overview

| Case type | Key statuses | Main ownership progression |
|---|---|---|
| Enrollment | `ENROLLMENT_IN_PROGRESS` → `ENROLLMENT_SUBMITTED` → `ENROLLMENT_APPROVED` | Extension Agent → Camp In-charge → System/active policy |
| Service Request | `REQUEST_SUBMITTED` → `EA_ASSIGNED`/`VET_ASSIGNED` → `REQUEST_AWAITING_REVIEW` → `REQUEST_RESOLVED` | Office Assistant → field role → Camp In-charge → Farmer |
| Claim | `CLAIM_SUBMITTED` → `VET_ASSIGNED` → `VET_REPORT_SUBMITTED` → `CAMP_REVIEW_APPROVED` → `CLAIM_APPROVED`/`CLAIM_PAID` | Office Assistant → Vet → Camp In-charge → Senior Officer → System |
| Re-examination | `REEXAMINATION_REQUESTED` → `VET_ASSIGNED` → review cycle | Senior Officer → Office Assistant → Vet |

## UAT data

The cloud project has demo/UAT data seeded for testing, including:

- 50 farmer accounts/animals/policies
- Five MPCS/village data groups
- Three UAT Veterinarians and three UAT Extension Agents
- Camp In-charge and Senior Officer test users
- Service-request and claim cases in varying lifecycle states

Known test credentials previously used for UAT include farmer phone `9876543210` with PIN `1234`, and Office Assistant phone `7777777777` with PIN `1234`. Use only in the UAT environment.

## Build and test

Prerequisite: Android Studio’s bundled JDK, or a compatible JDK 17 installation.

From the Android project:

```bash
JAVA_HOME='/Applications/Android Studio.app/Contents/jbr/Contents/Home' ./gradlew :app:testDebugUnitTest :app:assembleDebug
```

Latest verification:

- Unit tests: passed
- Debug APK assembly: passed
- Output APK: `app/build/outputs/apk/debug/app-debug.apk`

Installable artifact:

- [app-debug.apk](app/build/outputs/apk/debug/app-debug.apk)

## Supabase deployment

From the backend project:

```bash
supabase functions deploy workflow --project-ref xfhjzhfyucmahbjosqhf
```

The workflow migration is:

```text
supabase/migrations/20261202000100_workflow_cases.sql
```

Apply migrations to the linked UAT project before deploying a new environment.

## UAT checklist

1. Log in as Farmer and create a claim for a visible insured ear tag.
2. Confirm it appears in the Farmer Claims queue and Office Assistant queue.
3. Assign a Veterinarian and confirm it appears in that vet’s queue.
4. Submit the vet report, then approve through Camp In-charge and Senior Officer.
5. Trigger the demo payout and confirm the claim becomes paid.
6. Create/assign an enrollment case; complete muzzle, BCS, and field enrollment.
7. Confirm early EA submission is blocked until all three tasks are complete.
8. Submit enrollment and approve from Camp In-charge.
9. Create a service request and assign an EA or Vet; complete and review it.
10. Test error/empty states by using a user with no open queue items or by temporarily disabling network access.

## Known MVP constraints / production follow-up

- Muzzle and BCS AI results are currently demo values; the UI and workflow payloads are ready for a real AI service.
- Evidence uploads are available for selected Office Attender attachments. Extend the same upload component to every photo/document capture screen before production.
- Local enrollment drafts help UX and offline continuation; full resilient offline queue/cache/sync needs a production sync implementation.
- The display name/village on some canonical queue cards is derived from IDs until the workflow queue query is extended with farmer/animal joins.
- Village coordinates are deterministic UAT coordinates around Mandya until precise village GPS coordinates are collected.
- Replace the current MVP table-access configuration with RLS policies and server-only credentials before production.
- Payment is a demo state transition, not an integrated payment gateway.

# cattle_Insurance
