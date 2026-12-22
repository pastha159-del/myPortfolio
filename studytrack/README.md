# StudyTrack

I built StudyTrack to answer two questions during a semester. What is due next? How much of my final grade have I earned?

This page documents the local prototype. The application source stays private.

## From outline to calendar

1. The Spring Boot course editor accepts manual entries or sends outline text to Qwen 2.5 1.5B through a local Ollama instance.
2. The model returns structured suggestions for assessment names, weights and dates. Students review and correct them before saving.
3. Java validates weights and group membership before writing to PostgreSQL.
4. The React dashboard reads `GET /api/courses`. Dated items appear on the calendar. Course cards also show work without dates, so an unscheduled final stays visible.

## How grading works

An 80% score on an assignment worth 15% earns 12 percentage points toward the final grade. An ungraded assignment stays pending. A recorded zero counts as a completed assessment.

For a best-three-of-four group with equally weighted scores of 60, 75, 85 and 95, the lowest score drops out and the group average is 85%. Java handles the calculation so both interfaces use the same result.

## Checks and limitations

I tested the dashboard with 69 assessments across four courses. Complex outlines can still produce incorrect dates or weights. The prototype runs locally with Docker Compose and lacks multi-user access controls.
