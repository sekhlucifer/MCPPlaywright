# Playwright Java Test (playwright.llm)

This module contains a TestNG test using Playwright Java that automates the OrangeHRM demo login and captures screenshots.

Files
- `src/test/java/playwright/llm/AI1.java` - TestNG test: navigates to the login page, asserts elements, logs in (Admin/admin123), and saves screenshots.

How to run (Windows, cmd.exe)
1. Ensure you have Java 17 and Maven installed and on your PATH.
2. From a command prompt, run:

```cmd
cd C:\Users\Anant\eclipse-workspace\playwright.llm
mvn test
```

Or to run only the AI1 test:

```cmd
mvn -f C:\Users\Anant\eclipse-workspace\playwright.llm\pom.xml -Dtest=AI1 test
```

Expected output
- Screenshots saved to `test-output/playwright.llm/`:
  - `login-page-<timestamp>.png`
  - `dashboard-page-<timestamp>.png`

Troubleshooting
- If you see `mvn` not recognized, install Maven and add it to your PATH.
- Playwright Java downloads browser binaries the first time it runs; ensure the machine has internet access.
- If selectors change on the OrangeHRM demo site, update selectors in `AI1.java` accordingly.

Notes
- The test is configured to run headless by default. Change `options.setHeadless(true)` to `false` in `AI1.java` to run headed for debugging.
