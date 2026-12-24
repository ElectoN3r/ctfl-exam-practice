# CTFL Exam Practice

A study app for the **ISTQB® Certified Tester Foundation Level (CTFL) v4.0** exam, available as a web app and as an Android app.

**Try it in the browser:** https://electon3r.github.io/ctfl-exam-practice/
**Download for Android:** [latest release (APK)](https://github.com/ElectoN3r/ctfl-exam-practice/releases/latest)

## What it does

- **Mock exam:** a timed simulation of the real exam with 40 questions in 60 minutes, or 75 minutes with the +25% allowance for non-native speakers. Questions are drawn only from the official sample exams, following the same blueprint each sample exam uses: 8 / 6 / 4 / 11 / 9 / 2 questions for chapters 1–6, and 8 K1 / 24 K2 / 8 K3. No answers are shown until you finish. You can pause and continue later, even on another day: the clock counts only the time you spend in the exam. When the time runs out you can keep going, and the app counts how long you are overdue. You can change answers, flag questions for review and use an answer sheet to jump around. The pass mark is 26/40 (65%), and you get a chapter breakdown and a review of every question.
- Practice sessions of 20 questions, drawn from the official ISTQB CTFL v4.0 sample exams A–D plus 18 extra questions.
- **Questions & answers:** filter the question bank by one or more syllabus chapters. Each chapter shows its question count and how many of the 40 exam questions come from it, and the matching questions are grouped by topic with the correct answers and explanations.
- **Key points:** a short summary of each chapter in simple words, with everyday examples, small diagrams, worked sums and a “Remember” line for each topic. Written from the syllabus, not official.
- After each answer you see an explanation and the syllabus section it relates to.
- Questions and syllabus text can be read aloud. The browser uses Web Speech; Android uses the phone's own text-to-speech engine.
- Progress is kept in the browser's local storage. The app has no server, no account and no tracking.
- **Appearance:** choose Light, Dark or System and adjust the blue light filter. Display preferences are saved in the browser.
- Designed to look like a machine-read exam answer sheet with filled-in bubbles.

## How it is built

| Part | Files | Notes |
|---|---|---|
| Web app | [`CTFL-practice.html`](CTFL-practice.html) | One self-contained HTML file (questions, figures, styles and script inline) that also works offline. |
| Android app | [`android-app/`](android-app/) | A minimal Java `WebView` shell (min SDK 26, target SDK 35) that loads the same HTML from the APK's assets. |
| Speech bridge | [`SpeechBridge.java`](android-app/src/org/personal/ctflpractice/SpeechBridge.java) | Gives the page Android's text-to-speech through a JavaScript interface, because Android's WebView has no `speechSynthesis`. |

The Android build uses no Gradle or Android Studio. [`Build-Apk.ps1`](android-app/Build-Apk.ps1) calls the SDK tools directly (`aapt2` → `javac` → `d8` → `zipalign` → `apksigner`):

```powershell
./android-app/Build-Apk.ps1 `
  -SourceHtml  ./CTFL-practice.html `
  -AndroidJar  "$env:ANDROID_HOME/platforms/android-35/android.jar" `
  -BuildTools  "$env:ANDROID_HOME/build-tools/35.0.0" `
  -OutputApk   ./CTFL-Exam-Practice.apk
```

The script signs with a local development key it generates itself, so the APK is for sideloading and is not a Play Store build.

## Study documents

These are the official ISTQB documents the questions come from, kept in [`istqb-documents/`](istqb-documents/):

| Document | Questions | Answers |
|---|---|---|
| CTFL Syllabus v4.0.1 | [Syllabus (PDF)](istqb-documents/syllabus/ISTQB_CTFL_Syllabus_v4.0.1.pdf) | |
| Sample Exam A v1.7 | [Questions](istqb-documents/sample-exams/ISTQB_CTFL_v4.0_Sample-Exam-A-Questions_v1.7.pdf) | [Answers](istqb-documents/sample-exams/ISTQB_CTFL_v4.0_Sample-Exam-A-Answers_v1.7.pdf) |
| Sample Exam B v1.7 | [Questions](istqb-documents/sample-exams/ISTQB_CTFL_v4.0_Sample-Exam-B-Questions_v1.7.pdf) | [Answers](istqb-documents/sample-exams/ISTQB_CTFL_v4.0_Sample-Exam-B-Answers_v1.7.pdf) |
| Sample Exam C v1.6 | [Questions](istqb-documents/sample-exams/ISTQB_CTFL_v4.0_Sample-Exam-C-Questions_v1.6.pdf) | [Answers](istqb-documents/sample-exams/ISTQB_CTFL_v4.0_Sample-Exam-C-Answers_v1.6.pdf) |
| Sample Exam D v1.5 | [Questions](istqb-documents/sample-exams/ISTQB_CTFL_v4.0_Sample-Exam-D-Questions_v1.5.pdf) | [Answers](istqb-documents/sample-exams/ISTQB_CTFL_v4.0_Sample-Exam-D-Answers_v1.5.pdf) |

The documents are unchanged copies. ISTQB publishes them for free, and the latest versions are always on [istqb.org](https://www.istqb.org/).

## Sources and disclaimer

Questions and syllabus extracts come from the ISTQB® Certified Tester Foundation Level Syllabus v4.0.1 and the ISTQB® CTFL v4.0 Sample Exams A v1.7, B v1.7, C v1.6 and D v1.5. © International Software Testing Qualifications Board and the authors named in those documents. They are used here for non-commercial study. ISTQB® is a registered trademark of the International Software Testing Qualifications Board. ISTQB has not made or approved this project. The official documents are available from [istqb.org](https://www.istqb.org/).
