# School Teacher & Faculty Android App

Production Kotlin + Jetpack Compose Android application wired live to the School ERP PHP/MySQL REST API (`/api/v1/`).

## Features
- **Dynamic School Branding**: Fetches active school name, tagline, logo, and theme from `auth.php?action=branding`.
- **Dual Authentication**: ID/Password Sign In, WhatsApp OTP / Email OTP Login, and OTP-based Password Reset (`staff` portal).
- **Teacher Dashboard**: Live assigned classes, self check-in/out, today's & full weekly timetable, staff notices, and alerts.
- **Classroom Attendance**: CameraX + ML Kit + offline GPU WebGL 128-D face recognition (`face_descriptors` verification) and fast manual roll-call entry, plus previous-day attendance correction requests routed via Admin Approval Center.
- **Exams & Marks**: Exam schedules, subject-scoped marks entry with draft save & portal publish, plus unit test creation.
- **Student Directory & Profiles**: Live search, class filters, attendance logs, marks history, guardian contacts, and behaviour logs.
- **Modules**: Homework & Daily Diary, Syllabus Tracker & Lesson Plans, Self Salary Slips, Leave Applications, Live Class/Staff Chat, and Active Sessions.

## Local Build & Test
```bash
gradle :shared-core:test :teacher-staff-app:testDebugUnitTest :teacher-staff-app:assembleDebug
```
