# Rewrite AI Web - Selenium POM Framework

Automated tests for the web version of Rewrite AI, the app that rewrites a sentence in
six styles (Correct, Professional, Simple, Natural, Shorten, Vocabulary).

App under test: https://rewrite-ai-web.pages.dev (the demo is behind a passcode gate).

Built with Java 17, Selenium 4, TestNG, the Page Object Model, Extent Reports,
RestAssured and GitHub Actions. 17 tests, all green on a full local run.

---

## What the tests cover

| Area | Test | What it proves |
| --- | --- | --- |
| Passcode gate | `wrongPasscodeIsRejected` | A wrong passcode shows the error and the app stays locked |
| Passcode gate | `correctPasscodeOpensTheApp` | The real passcode opens the rewrite screen with all six styles |
| Passcode gate | `emptyPasscodeDoesNotUnlock` | Pressing Unlock with an empty box does nothing |
| Rewrite screen | `characterCounterFollowsTypedText` | The counter counts what you type and stops at 2000 characters |
| Rewrite screen | `emptyInputIsBlocked` | Rewrite with no text shows an error and no result |
| Rewrite screen | `whitespaceOnlyInputIsBlocked` | Spaces on their own count as empty |
| Rewrite screen | `everyStyleReturnsADifferentRewrite` | The six styles return six different rewrites, and the pressed chip matches |
| Rewrite screen | `shortenIsShorterThanCorrect` | Shorten really produces a shorter result than Correct for the same text |
| Result panel | `resultPanelAppearsAfterRewrite` | The panel is hidden until a rewrite comes back |
| Result panel | `copyButtonConfirmsTheCopy` | Copy says "Copied" and goes back to "Copy" |
| Result panel | `timingReadoutIsShown` | The "1.4 s" timing readout appears and is a real duration |
| API | `healthAcceptsCorrectPasscode` / `healthRejectsWrongPasscode` | `/api/health` returns 200 for the real passcode, 401 for a wrong one |
| API | `rewriteRejectsEmptyText` | `/api/rewrite` returns 400 `empty` |
| API | `rewriteRejectsTooLongText` | `/api/rewrite` returns 413 `too long` for over 2000 characters |
| API | `rewriteRejectsWrongPasscode` | `/api/rewrite` returns 401 `unauthorized` |
| API | `everyStyleIsAcceptedAndReported` | All six styles are accepted, each response reports the style it used, and the six results differ |

---

## How to run it

```bash
PASSCODE=your-passcode mvn test
```

The browser, the driver and the report are handled for you. The passcode is the one
thing you have to supply: it is deliberately not in this repository, so a run without it
stops immediately with "No passcode configured" before any browser opens.

What happens:

- Every UI test opens a fresh Chrome window (headless by default), loads the app, and closes the window afterwards.
- The API tests need no browser at all.
- The report is written to `target/extent-report/index.html`. Open it in any browser.
- Without `PASSCODE` set, the run stops at the first test with a clear message and no
  browser is opened, which is why a fresh clone cannot do anything until the passcode is
  supplied.

To watch the run instead of running headless:

```bash
mvn test -Dheadless=false
```

Any setting in `src/test/resources/config.properties` can be overridden on the command
line (`-Dkey=value`) or with an environment variable (`BASE_URL`, `PASSCODE`, `BROWSER`,
`HEADLESS`, `TIMEOUT_SECONDS`). Nothing in the repository is a credential: the passcode
lives only in the environment, and in CI it comes from the `REWRITE_PASSCODE` repository
secret.

---

## The layers, and how to explain each one

The framework is split by responsibility. Each layer has one job, which is the whole point
of the Page Object Model: when the page changes, only one class should need editing.

### 1. Configuration - `src/main/java/com/rewriteai/config/ConfigReader.java`

**What it does:** reads `config.properties` and hands out the URL, passcode, browser,
headless flag and timeouts.

**Why it exists:** nothing that changes between machines is hardcoded in a test. The same
test code runs against a local build or the live site, headless in CI or visible on your
laptop, without edits.

**In an interview:** "All environment values come from one config class. System property
wins over environment variable, which wins over the properties file, so CI can inject a
secret without the file ever holding it."

### 2. Browser creation - `src/main/java/com/rewriteai/config/DriverFactory.java`

**What it does:** starts Chrome, Firefox or Edge based on config, applies window size and
the headless flag, and quits the browser.

**Why it exists:** the browser is created in exactly one place. Tests never say `new
ChromeDriver()`; they ask the factory. That is what makes switching browser a one-line
config change.

**In an interview:** "Selenium 4 has Selenium Manager, so the driver binary is downloaded
automatically and there is no driver path or WebDriverManager dependency to maintain. I set
the implicit wait to zero on purpose, because every wait in the framework is explicit."

### 3. Page objects - `src/main/java/com/rewriteai/pages/`

One class per screen, and locators live only here.

- **`BasePage.java`** - the shared browser helpers: wait for visible, click when clickable,
  type, read text, check shown/not shown. No locators of its own.
- **`PasscodeGatePage.java`** - screen 1, the passcode gate: `#pc`, `#unlock`, `#gateErr`.
  `unlockWithCorrectPasscode()` returns the next page object, so a test reads like the user's
  journey.
- **`RewritePage.java`** - screen 2, the rewrite screen: text box `#src`, counter `#count`,
  style chips `#styles .chip`, Rewrite button `#go`, inline error `#err`.
- **`ResultPanel.java`** - screen 3, the result panel: output `#out`, Copy `#copy`, timing
  `#ms`.

**Why it exists:** a test says `page.selectStyle("Shorten")`, not
`driver.findElement(By.cssSelector("#styles .chip")).click()`. If a selector changes, one
page class changes and the tests stay untouched.

**In an interview:** "Each page object exposes actions and questions about that screen. The
method that unlocks the app returns the rewrite page object, so the test can never forget to
wait for the next screen. Locators are private static final `By` fields, so a test can never
reach into the DOM directly."

One detail worth knowing, because it is a real bug the tests caught: waiting for the result
panel is not enough to know a *second* rewrite has finished, because the panel never
disappears once it is on screen. `clickRewriteExpectingResult()` therefore waits for the
app's own spinner (`#go .spinner`) to appear and then go away. Before that fix the suite
read stale results and failed - which is the sort of thing a good framework surfaces.

### 4. API layer - `src/main/java/com/rewriteai/api/RewriteApiClient.java`

**What it does:** calls `/api/health` and `/api/rewrite` with RestAssured and returns the raw
response.

**Why it exists:** the page can only send what fits in the text box and can only fail in the
ways the screen shows. Testing the endpoint directly covers the contract: the 401 for a bad
passcode, the 400 for empty text, and the 413 for text over 2000 characters that the text box
would never let you type.

**In an interview:** "I test the UI for what the user does and the API for what the UI cannot
do. Same endpoint, so a UI bug and a server bug are told apart by which layer fails."

### 5. Reporting - `src/main/java/com/rewriteai/report/`

- **`ExtentManager.java`** - one Extent report per run at `target/extent-report/index.html`,
  with the app URL, browser and Java version in the system info.
- **`ScreenshotUtils.java`** - saves a screenshot next to the report and returns the relative
  path the report needs.
- **`TestListener.java`** - a TestNG listener. It creates a report entry per test, marks pass
  or fail, and on failure attaches a screenshot taken at that moment.

**Why it exists:** a red build with a picture of the screen is a bug report; a red build with
a stack trace is homework.

**In an interview:** "The listener is registered in `testng.xml`, so no test contains
reporting code. It pulls the driver from the factory's ThreadLocal, which is how it
screenshots the browser that actually failed."

### 6. Tests - `src/test/java/com/rewriteai/tests/`

- **`BaseTest.java`** - `@BeforeMethod` opens the app in a fresh browser, `@AfterMethod`
  quits it. UI test classes extend it.
- **`PasscodeGateTest`, `RewritePageTest`, `ResultPanelTest`** - the browser tests, one class
  per screen.
- **`RewriteApiTest`** - the API tests. It does not extend `BaseTest`, because it needs no
  browser.

**In an interview:** "A test only contains the scenario and the assertions. Setup, teardown,
browser and reporting are handled by the base class and the listener, which is why the test
methods are short and readable."

### 7. CI - `.github/workflows/tests.yml`

On every push to `main`, every pull request and on demand, GitHub Actions sets up Java 17,
runs `mvn test` headless, and uploads the Extent report as a build artifact called
`extent-report` so it can be downloaded from the run page.

**In an interview:** "The pipeline runs the same command I run locally, headless, and keeps
the HTML report as an artifact, so a failure is diagnosable from the run page."

Note on cost: GitHub Actions minutes are free for public repositories. On a private
repository they are billed, and this account has billing switched off, so a run on the
private repo may fail to start until the repo is public or billing is enabled.

---

## Decisions worth defending

**Explicit waits, no sleeps.** There is no `Thread.sleep` anywhere. `BasePage` waits for a
specific condition with a timeout: element visible, element clickable, text equal to
something, element gone. Sleeps make a suite slow when things are fine and flaky when they
are not.

**No assertions in page objects.** A page object returns facts; the test decides what
matters. That is what lets the same page object serve many tests.

**Tests assert behaviour, not exact wording.** The text comes from a live AI model, so a test
that expected one exact sentence would break on every model update. The tests assert that
text comes back, that it is not the input, and that the grammar the input got wrong is fixed
(`has went` becomes `went`).

**The six styles must give six different rewrites.** The app sends the chosen style to the
model and returns the style it used, so `everyStyleReturnsADifferentRewrite` asserts that all
six results are different for the same input, and the API test asserts the `style` field of
each response matches what was requested. `shortenIsShorterThanCorrect` and the
shorten-versus-professional check inside the style test prove the style does more than change
wording: Shorten comes back materially shorter.

**A busy free tier is retried, visibly.** The demo runs on the free Gemini tier, which answers
HTTP 429 with `upstream_busy` when calls arrive too fast, and a test suite fires calls back to
back. `RetryHelper` waits and tries again, up to `retry.attempts` times, doubling the wait each
time from `retry.backoff.ms`. Every retry is written into the report as a line on the test
("Retry 1 of 3 for a rewrite in the shorten style"), so a retry is never silent. When the
retries run out the test fails on the real answer, so a genuine fault is never hidden behind a
retry. This is also the one place a fixed pause is correct: it waits for a rate limit to
clear, not for the page to catch up.

**Copy is verified through the button, not the clipboard.** Reading the system clipboard from
a headless browser is unreliable across platforms. The button saying "Copied" and going back
to "Copy" is the promise the UI makes, and that is what is asserted.

**No secrets, no company material.** Everything in the repository is this project: the demo
URL, the demo passcode and a sentence of deliberately broken English used as test data.
