# Selenium + Java + TestNG Framework (Page Object Model, Excel data-driven)

A learning-friendly **Selenium WebDriver framework** that contains:

1. A real **Page Object Model (POM)** framework (config file, driver factory, Excel reader, reporting, listeners, retry).
2. An **Amazon end-to-end (E2E) test**: search a product and validate its details, with test data coming from an Excel sheet.
3. **11 learning classes**, one per Selenium concept (locators, interactions, dropdowns, mouse/keyboard, iFrames,
   waits, alerts, windows, JavaScript executor, web tables, file upload). Each line shows which concept it uses in a
   comment such as `// [LOCATOR: By.id]` or `// [WAIT: FLUENT]`.

> **Honest expectations.** The learning classes run against the public practice site
> `https://the-internet.herokuapp.com` and are stable. The Amazon tests run against a live third-party site that
> changes its HTML often and shows CAPTCHAs to automation. They can be **skipped** (CAPTCHA) or need a locator update
> (see [Amazon notes](#amazon-e2e-notes)). Use them for learning and keep the volume low; automated access
> may be restricted by Amazon's terms of use.

---

## 1. Tech stack

| Tool | Version | Purpose |
|---|---|---|
| Java | 17+ | Language |
| Maven | 3.8+ | Build and dependencies |
| Selenium WebDriver | 4.21.0 | Browser automation (Selenium Manager downloads the browser driver for you) |
| TestNG | 7.10.2 | Test runner, assertions, data providers, listeners, retry |
| Apache POI | 5.2.5 | Reads the `.xlsx` test data |
| ExtentReports | 5.1.1 | HTML report with failure screenshots |

Prerequisites: JDK 17+, Maven, and Chrome (or Firefox / Edge). An internet connection is needed.

---

## 2. Project structure

```
selenium-testng-pom-framework
├── pom.xml
├── testng.xml                  full suite (Amazon E2E + all learning demos)
├── testng-e2e.xml              Amazon E2E only
├── testng-learning.xml         learning demos only
├── README.md
├── .gitignore
└── src
    ├── main
    │   ├── java/com/ameya/framework
    │   │   ├── config/ConfigReader.java
    │   │   ├── driver/DriverFactory.java
    │   │   ├── listeners/{TestListener, RetryAnalyzer}.java
    │   │   ├── pages/{BasePage, HomePage, SearchResultsPage, ProductDetailsPage}.java
    │   │   └── utils/{ExcelUtils, LocatorReader, WaitUtils, ExtentManager, ScreenshotUtils}.java
    │   └── resources
    │       ├── config.properties
    │       └── locators/amazon-locators.properties
    └── test
        ├── java/com/ameya/tests
        │   ├── base/BaseTest.java
        │   ├── dataproviders/TestDataProvider.java
        │   ├── e2e/AmazonSearchE2ETest.java
        │   └── learning/  (11 concept classes)
        └── resources/testdata/TestData.xlsx
```

**Why this split?** `src/main` = reusable framework code (what you would reuse in any project).
`src/test` = the actual tests and test data. Test classes contain only steps and assertions;
all locators and page behaviour live in page classes (the POM idea).

---

## 3. How to run

```bash
# Full suite (default testng.xml)
mvn clean test

# Only the Amazon E2E tests
mvn clean test -DsuiteXml=testng-e2e.xml

# Only the learning demos
mvn clean test -DsuiteXml=testng-learning.xml

# One class or one method
mvn clean test -DsuiteXml=testng-learning.xml -Dtest=WaitsDemoTest
mvn clean test -DsuiteXml=testng-learning.xml -Dtest=WaitsDemoTest#fluentWait

# Other browsers / headless (any config.properties key can be overridden with -D)
mvn clean test -Dbrowser=firefox
mvn clean test -Dbrowser=chrome -Dheadless=true
```

> If `-Dtest=...` is used together with `-DsuiteXml=...`, Maven runs the selected class directly. If your
> TestNG listener is missing from the report in that case, run the class from the suite XML instead.

**Reports after a run**
- `target/extent-report/index.html` : Extent HTML report (open in a browser; failures include a screenshot)
- `target/screenshots/` : PNG screenshots of failed tests
- `target/surefire-reports/` : standard TestNG / JUnit XML and HTML reports

---

## 4. File-by-file explanation

### 4.1 Build and suite files

| File | What it does | What to expect |
|---|---|---|
| `pom.xml` | Declares Java 17, dependencies (Selenium, TestNG, POI, Extent, slf4j) and configures Maven Surefire to run the TestNG suite file given in the `suiteXml` property (default `testng.xml`). | `mvn clean test` downloads dependencies and runs the full suite. |
| `testng.xml` | Full suite: one `<test>` for the Amazon E2E class and one for the whole `learning` package. Registers `TestListener`. | All tests run sequentially. |
| `testng-e2e.xml` | Same as above but only `AmazonSearchE2ETest`. | Fast way to run just the Amazon tests. |
| `testng-learning.xml` | Only the `com.ameya.tests.learning` package. | Stable demos against the practice site. |
| `.gitignore` | Keeps `target/`, IDE files and logs out of Git. | |

### 4.2 Properties files (`src/main/resources`)

| File | What it does |
|---|---|
| `config.properties` | Central settings: `browser`, `headless`, `implicit.wait.seconds`, `explicit.wait.seconds`, `page.load.timeout.seconds`, `retry.count`, `amazon.base.url`, `practice.base.url`, `testdata.path`. Anything here can be overridden with `-Dkey=value`. |
| `locators/amazon-locators.properties` | All Amazon locators outside Java code. Format `key=strategy=value` (strategies: `id`, `name`, `css`, `xpath`, `linktext`, `partiallinktext`, `classname`, `tagname`). Use `||` to list fallback locators; the first one that matches wins. When Amazon changes its HTML you edit this file only. |

### 4.3 Framework classes (`src/main/java/com/ameya/framework`)

| File | Purpose | Key ideas |
|---|---|---|
| `config/ConfigReader.java` | Loads `config.properties`; `get`, `getInt`, `getBoolean`. | Command-line `-D` values override the file. |
| `driver/DriverFactory.java` | Creates Chrome / Firefox / Edge according to config; applies implicit wait and page-load timeout; maximises window when not headless; `getDriver()` and `quitDriver()`. | `ThreadLocal<WebDriver>` keeps one browser per thread (parallel-safe). |
| `pages/BasePage.java` | Parent of all page classes: explicit-wait helpers `find`, `click`, `type`, `getText`, `hover`, `scrollIntoView`, `isDisplayedNow`, `isVisibleWithinWait`, `firstNonBlankText`, and `failIfCaptcha()`. | Central place for waits and interactions. CAPTCHA detection throws `SkipException` so the test is reported as skipped, not failed. |
| `pages/HomePage.java` | Amazon home page: `open()`, `searchFor(keyword)`, `hoverOverAccountMenu()`, `isSignInFlyoutDisplayed()`. | Returns the next page object (`SearchResultsPage`), which is how POM chains a flow. |
| `pages/SearchResultsPage.java` | `getResultCount()`, `getResultTitles()`, `openFirstResultContaining(keyword)`. | Uses `findElements`, explicit waits, scroll via JS, normal click with JS-click fallback. |
| `pages/ProductDetailsPage.java` | `getProductTitle()`, `getPrice()`, `getRating()`, `getAvailability()`, `isAddToCartOrBuyNowDisplayed()`. | Reads hidden price text through `textContent`; uses fallback locator lists. |
| `utils/ExcelUtils.java` | `readSheet(path, sheetName)` returns `List<Map<columnName, value>>`. Row 1 = headers; blank rows are skipped. | Everything is read as text through `DataFormatter`. |
| `utils/LocatorReader.java` | Converts the locator properties file into Selenium `By` objects (`by(key)` and `list(key)`). | Shows every locator strategy through configuration. |
| `utils/WaitUtils.java` | Reusable explicit waits (`waitForVisible`, `waitForClickable`, `waitForInvisible`, `waitForPageLoad`) and a `fluentWaitFor`. | |
| `utils/ExtentManager.java` | Creates the Extent report and keeps the current test per thread; `log(message)` adds steps to the report. | |
| `utils/ScreenshotUtils.java` | `asBase64(driver)` for the report and `saveToFile(driver, name)` for PNG files. | |
| `listeners/TestListener.java` | TestNG listener: starts a report entry per test (name + description + parameters), logs pass / fail / skip, attaches a screenshot on failure, flushes the report at the end. | Registered in every suite XML. |
| `listeners/RetryAnalyzer.java` | Re-runs a failed test up to `retry.count` times. | Used on the Amazon data-driven test only. A retried attempt shows as skipped in the report. |

### 4.4 Test classes (`src/test/java/com/ameya/tests`)

| File | Purpose |
|---|---|
| `base/BaseTest.java` | `@BeforeMethod` starts a new browser, `@AfterMethod` quits it (even on failure). Provides `driver()` and `openPractice(path)`. |
| `dataproviders/TestDataProvider.java` | TestNG `@DataProvider`s `amazonSearchData` and `loginData`. One Excel row = one test run, passed to the test as `Map<String,String>`. Rows with `Run = No` are skipped. |
| `e2e/AmazonSearchE2ETest.java` | The Amazon end-to-end tests (see section 6). |
| `learning/*Test.java` | The Selenium concept classes (see section 5). |

### 4.5 Test data (`src/test/resources/testdata/TestData.xlsx`)

**Sheet `SearchData`** (used by the Amazon E2E test)

| Column | Meaning |
|---|---|
| TestCaseID | Label for you (TC01...) |
| SearchKeyword | Text typed in the Amazon search box |
| ExpectedTitleContains | Word that must appear in a result title and in the opened product's title (case-insensitive) |
| MinResults | Minimum number of results expected on the first page |
| Run | `Yes` = execute, `No` = skip this row |
| Description | Free text |

**Sheet `LoginData`** (used by `LocatorsDemoTest.dataDrivenLogin`)

| Column | Meaning |
|---|---|
| Username / Password | Credentials typed in the practice login page (valid: `tomsmith` / `SuperSecretPassword!`) |
| ExpectedMessage | Text that must appear in the flash message |
| Run | `Yes` / `No` |

To add a test case: add a row in Excel and save. No Java change is needed. Keep the header names unchanged,
because the code reads columns by header name.

---

## 5. Selenium learning map

All learning classes live in `src/test/java/com/ameya/tests/learning` and use the practice site
`https://the-internet.herokuapp.com`. Look for the comment tags in the code, for example `// [LOCATOR: By.id]`.

| Class | Concepts shown | Tests | Expected result |
|---|---|---|---|
| `LocatorsDemoTest` | **Locators**: id, name, className, tagName, linkText, partialLinkText, CSS (tag#id, tag.class, `[attr]`, `^=`, `$=`, `*=`, descendant), XPath (attribute, `text()`, `contains()`, `starts-with()`, `and`, `normalize-space()`, index, axes), Selenium 4 relative locators, data-driven login from Excel | `basicLocators`, `linkLocators`, `cssSelectorVariants`, `xpathVariants`, `relativeLocators`, `dataDrivenLogin` (3 Excel rows) | All pass |
| `WebElementInteractionsTest` | click, sendKeys, clear, getText, getAttribute, getCssValue, getTagName, getSize, isDisplayed / isEnabled / isSelected, checkboxes, number input + arrow keys, navigate back / forward / refresh | 5 tests | All pass |
| `DropdownHandlingTest` | `Select` class: by visible text, value, index; `getOptions`, `isMultiple` | 2 tests | All pass |
| `MouseAndKeyboardActionsTest` | `Actions`: mouse hover (`moveToElement`), right-click (`contextClick`), keyboard keys, arrow keys on a slider, `clickAndHold` chain | 4 tests | All pass |
| `IFrameHandlingTest` | `switchTo().frame` by name/id, index and WebElement; nested frames; `parentFrame`; `defaultContent`; `frameToBeAvailableAndSwitchToIt` | 4 tests | All pass |
| `WaitsDemoTest` | **Implicit**, **Explicit** (ExpectedConditions, timeout behaviour) and **Fluent** waits; page-load and script timeouts | 5 tests | All pass |
| `AlertsPopupTest` | JS alert, confirm (accept / dismiss), prompt (sendKeys), browser basic-auth pop-up via URL | 4 tests | All pass |
| `WindowHandlingTest` | Window handles, switch to a new window, close, switch back, Selenium 4 `newWindow(TAB)` | 2 tests | All pass |
| `JavaScriptExecutorTest` | Scroll, scrollIntoView, read values, set value, highlight, JS click | 3 tests | All pass |
| `WebTableHandlingTest` | Rows / columns count, read a cell by another cell's value with dynamic XPath, loop a column and sum | 3 tests | All pass |
| `FileUploadHandlingTest` | Upload with `sendKeys(path)` on `<input type="file">` | 1 test | Passes |

Selenium topics intentionally **not** covered with a dedicated demo (good next steps): drag and drop,
Shadow DOM, Selenium Grid, cookies, BDD / Cucumber, API testing.

---

## 6. Amazon E2E notes

`AmazonSearchE2ETest` has three tests:

| Test | Steps | Expected |
|---|---|---|
| `homePageLoads` | Open the home page. Check the title contains "Amazon". Check the search box is visible. | Pass |
| `hoverOnAccountMenuShowsSignIn` | Hover over "Account & Lists" with `Actions`. Check the sign-in flyout appears. | Pass |
| `searchProductAndValidateDetails` (runs once per Excel row where `Run = Yes`) | 1) Open Amazon. 2) Search the keyword. 3) Assert results count >= `MinResults`. 4) Assert at least one result title contains `ExpectedTitleContains`. 5) Open the first matching result. 6) Assert the product title is not blank and contains the expected text. 7) **Soft-assert** the price contains digits and Add to Cart / Buy Now is displayed. | Pass for TC01 to TC03, TC04 not executed (`Run = No`) |

What a result means:
- **Passed** : everything validated.
- **Failed** : a validation failed or a locator no longer matches. Open the Extent report to see the screenshot.
- **Skipped** : Amazon showed a CAPTCHA, or a retried attempt. Run headed (`headless=false`), solve it once manually, wait, and try again.

Known limitations:
1. **Locators can break at any time.** Fix them in `locators/amazon-locators.properties`.
2. **CAPTCHA / bot protection.** Headless mode and repeated runs trigger it more often.
3. **Region and personalisation.** `amazon.base.url` is `https://www.amazon.in`; change it for another country. Prices and availability depend on region and pincode, so the price and buy-button checks are soft assertions.
4. **Product opens in the same tab** (Amazon's default). If your session opens products in a new tab, add window handling (see `WindowHandlingTest`).
5. The framework was written to compile against the listed library versions, but a live Amazon run depends on your network and Amazon's current page.

---

## 7. How the pieces connect (one E2E run)

1. TestNG reads the suite XML and registers `TestListener`.
2. `TestDataProvider` asks `ExcelUtils` to read the sheet at `testdata.path` (from `ConfigReader`).
3. For each row with `Run = Yes`, `BaseTest.setUp()` calls `DriverFactory.initDriver()`.
4. The test creates `HomePage`; locators come from `LocatorReader`; waits and clicks come from `BasePage`.
5. `HomePage.searchFor()` returns `SearchResultsPage`, which returns `ProductDetailsPage` (POM chaining).
6. The test asserts. `ExtentManager.log()` writes steps into the report.
7. `TestListener` records the result (and a screenshot on failure); `BaseTest.tearDown()` quits the browser.

---

## 8. Troubleshooting

| Problem | Fix |
|---|---|
| `Missing key in config.properties` | Check spelling, or pass the value with `-Dkey=value`. |
| `Sheet 'SearchData' not found` | Keep the sheet names `SearchData` and `LoginData`; run from the project root so `testdata.path` resolves. |
| Browser does not start | Update Chrome. Selenium Manager needs internet access to download the driver. |
| Amazon tests skipped | CAPTCHA shown. See section 6. |
| `NoSuchElementException` on Amazon | Locator changed. Update `amazon-locators.properties`. |
| Practice-site test fails | Check the site is reachable: https://the-internet.herokuapp.com |
| Corporate proxy / firewall | Configure Maven proxy settings and allow Selenium Manager downloads. |

---

## 9. How to extend

- **New Amazon page:** create a class extending `BasePage`, add locators to the properties file, return it from the previous page.
- **New test data column:** add the column in Excel and read it with `data.get("ColumnName")`.
- **New browser setting:** add a key to `config.properties` and read it in `DriverFactory`.
- **Parallel runs:** add `parallel="methods" thread-count="3"` to the suite XML (the driver is already thread-safe).
- **CI/CD:** run `mvn -B clean test -DsuiteXml=testng-learning.xml -Dheadless=true` in Jenkins or GitHub Actions.
