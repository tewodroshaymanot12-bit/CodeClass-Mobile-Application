# CodeClass (Kotlin version)

Native Android app (Kotlin + Jetpack Compose). Same features as your old CodeClass:

- Timetable by day, Ethiopian clock, "Today" badge, add/delete classes (day or night class)
- Deadlines with the Ethiopian calendar (month, day, year), days-left color pills
- Courses page for Debre Markos University, 4th year, 1st semester
- Telegram group button
- Alerts: 20 minutes before each class and 08:00 the day before each deadline,
  with a notification and a voice that reads the text 3 times
- Light / dark theme
- Everything is saved inside the phone (no server)

## Open it
1. Install Android Studio (latest).
2. File > Open > choose this `CodeClass-Kotlin` folder.
3. Wait for "Gradle sync" to finish (needs internet the first time).
4. Press the green Run button with your phone connected (USB debugging on), or build an APK:
   Build > Build Bundle(s) / APK(s) > Build APK(s).

## Files (app/src/main/java/com/tewodros/codeclass)
- `MainActivity.kt` the app root: theme, tabs, saving, permissions
- `Ui.kt` all screens: Timetable, Deadlines, Courses, Telegram
- `Models.kt` data classes + your default classes, courses, Telegram link
- `Eth.kt` Ethiopian calendar conversion
- `Store.kt` saves/loads data inside the phone
- `Alerts.kt` alarms, notifications, voice, restart handling
