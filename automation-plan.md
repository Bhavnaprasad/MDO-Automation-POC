# MDO Fuse Automation POC — Implementation Plan

## Goal

Build a **Playwright + Java + TestNG** automation POC using the **Page Object Model (POM)** pattern to automate the Material Master record creation and approval workflow in the MDO Fuse application.

---

## Video Walkthrough Analysis (Step-by-Step Flow)

The video demonstrates two main flows across two user roles:

### Flow 1 — Initiator Creates a New Material Master Record

| Step | Action | Details |
|------|--------|---------|
| 1 | Navigate to Login | URL: `https://fuse-int.masterdataonline.com/ngx-auth/en/index.html#/auth/login` |
| 2 | Enter Org ID | `marcusone` |
| 3 | Enter Username | `auto_initiator@yopmail.com` |
| 4 | Click "Use Password" | Button on login form |
| 5 | Enter Password | `Welcome@4321` |
| 6 | Click Sign In | Submit login form |
| 7 | Select Tenant | Click `QAR Tenant` from tenant selection list |
| 8 | Wait for Dashboard | Home page loads with Material Master in sidebar |
| 9 | Click "Data" Tab | Top navigation bar |
| 10 | Click "Material Master" | Left sidebar — under Data section |
| 11 | Wait for Grid | Material Master Default View grid loads with records |
| 12 | Click "New record" dropdown | Top-right button with arrow |
| 13 | Select "#3step process" | From FLOWS dropdown list |
| 14 | Wait for New Record Form | Page title: `Material Master/#3step process/New Record` |
| 15 | Expand "Header Data" | Click tree node in left panel |
| 16 | Expand "plant" node | Under Header Data in tree |
| 17 | Add Plant 0001 | Click Add icon next to "plant", select Plant:0001 from picker |
| 18 | Verify tree structure | Tree shows: `Plant:0001 -- Plant0001` with sub-nodes `Valuation Data`, `Storage Data` |
| 19 | Enter Automation Number | Type a **random number** in the "Automation number" field |
| 20 | Scroll down to Material Type | Scroll the form to reveal Material Type field |
| 21 |Select Material Type | Choose `ERSA -- Spare Part` from Material Type dropdown |
| 22 | Click "Submit" (1st attempt) | Top-right Submit button |
| 23 | Verify Validation Success | Right panel shows: ✅ "All edited fields have been successfully validated." |
| 24 | Verify Validation Error | Panel then shows: ❌ ERRORS — "Field value not present — Plant:0001/Lot Size" |
| 25 | Verify toast message | Bottom toast: "Please fix all validation errors before..." |
| 26 | Click on Plant:0001 node | Tree node highlighted in red, navigate to Plant section |
| 27 | Scroll to Lot Size field | Under PLANT FIELDS section |
| 28 | Select Lot Size | Choose `FX -- Fixed order quantity` from Lot Size dropdown |
| 29 | Click "Submit" (2nd attempt) | Re-submit after fixing validation error |
| 30 | Verify the toast message of success `Record creation request saved successfully`|
| 31 | Verify submission success | Record is submitted/saved; redirects to grid |
| 32 | Check the first record from the Material Master - Default view has status `In Progress`|
| 33 | Open the first record from the Material Master - Default view more option and select the `View process log`|
| 34 | Expand the record in the view process log and verify the step `Reviewer` and `Creator`|
| 35 | Close the view process log|
| 36 | Sign out from the application |

### Flow 2 — Reviewer Approves the Record

| Step | Action | Details |
|------|--------|---------|
| 33 | Navigate to Login | Same URL |
| 34 | Enter Org ID | `marcusone` |
| 35 | Enter Username | `auto_reviewer@yopmail.com` |
| 36 | Click "Use Password" | Button on login form |
| 37 | Enter Password | `Welcome@12345` |
| 38 | Click Sign In | Submit login form |
| 39 | Select Tenant | Click `QAR Tenant` |
| 40 | Navigate to Tasks/Inbox | Find the submitted record in tasks |
| 41 | Open the record | Click on the Material Master record created by the initiator |
| 42 | Review the record | Verify the record details (automation number, material type, plant, lot size) |
| 43 | Approve/Submit | Click approve/review button to advance the workflow |

---

## Project Structure

```
MDO Fuse Automation Demo/
├── pom.xml                          # Maven dependencies
├── testng.xml                       # TestNG suite config
├── src/
│   ├── main/java/com/mdo/fuse/automation/
│   │   ├── config/
│   │   │   └── ConfigReader.java    # Properties loader (Singleton)
│   │   ├── base/
│   │   │   └── BaseTest.java        # Browser setup/teardown
│   │   ├── pages/
│   │   │   ├── LoginPage.java       # Login flow POM
│   │   │   ├── TenantSelectionPage.java  # Tenant picker POM
│   │   │   ├── HomePage.java        # Home/Dashboard POM
│   │   │   ├── DataPage.java        # Data tab + Material Master grid POM
│   │   │   └── NewRecordPage.java   # New record form POM
│   │   └── utils/
│   │       └── WaitHelper.java      # Custom wait utilities
│   ├── test/java/com/mdo/fuse/automation/tests/
│   │   ├── MaterialMasterCreationTest.java   # TC1: Initiator flow
│   │   └── MaterialMasterApprovalTest.java   # TC2: Reviewer flow
│   └── test/resources/
│       └── config.properties        # Centralized credentials & URLs
└── automation-plan.md               # This file
```

---

## File Details

---

### 1. `pom.xml` — Maven Project Configuration

**Dependencies:**
- `com.microsoft.playwright:playwright:1.52.0` — Browser automation
- `org.testng:testng:7.10.2` — Test framework
- `maven-surefire-plugin` — For TestNG suite execution

---

### 2. `src/test/resources/config.properties` — Centralized Credentials

All credentials and test data stored here. **No hardcoded values in test classes.**

```properties
# Application URL
app.url=https://fuse-int.masterdataonline.com/ngx-auth/en/index.html#/auth/login
org.id=marcusone
tenant.name=QAR Tenant

# Initiator Credentials
initiator.username=auto_initiator@yopmail.com
initiator.password=Welcome@4321

# Reviewer Credentials
reviewer.username=auto_reviewer@yopmail.com
reviewer.password=Welcome@12345

# Test Data
flow.name=#3step process
plant.code=0001
plant.label=Plant0001
material.type.search=m
lot.size.value=FX -- Fixed order quantity

# Browser Settings
browser.headless=false
browser.slow.mo=100
```

---

### 3. `ConfigReader.java` — Singleton Config Loader

- Loads `config.properties` from classpath
- Provides `getProperty(key)` method
- Thread-safe singleton pattern
- Used by all Page Objects and Test classes

---

### 4. `BaseTest.java` — Browser Setup/Teardown

- `@BeforeSuite` — Initialize Playwright instance
- `@BeforeClass` — Create new browser context and page (separate session per test class)
- `@AfterClass` — Close browser context
- `@AfterSuite` — Close Playwright
- Provides `getPage()` accessor for test classes
- Configures: viewport size (1920×1080), headed mode, slowMo

---

### 5. `LoginPage.java` — Login Flow POM

**Locators:**

| Element | Locator Strategy |
|---------|-----------------|
| Org ID input | `input[formcontrolname="orgId"]` or `placeholder="Organization ID"` |
| Continue/Next button | Button that submits org ID |
| Username input | `input[formcontrolname="username"]` or by placeholder |
| "Use Password" button | `text=Use Password` |
| Password input | `input[type="password"]` |
| Sign In button | `button:has-text("Sign in")` |

**Methods:**
- `navigateToLogin()` — Navigate to login URL from config
- `enterOrgId(String orgId)` — Type org ID and continue
- `enterUsername(String username)` — Type username
- `clickUsePassword()` — Click "Use Password" button
- `enterPassword(String password)` — Type password
- `clickSignIn()` — Submit login form
- `loginAs(String role)` — Full login helper (reads credentials from config based on role)

---

### 6. `TenantSelectionPage.java` — Tenant Picker POM

**Locators:**

| Element | Locator Strategy |
|---------|-----------------|
| Tenant list item | `text=QAR Tenant` (list items in tenant list) |
| Tenant arrow button | Arrow icon `→` next to tenant name |

**Methods:**
- `selectTenant(String tenantName)` — Click on the matching tenant
- `waitForTenantList()` — Wait for tenant selection page to load

---

### 7. `HomePage.java` — Dashboard POM

**Locators:**

| Element | Locator Strategy |
|---------|-----------------|
| Data tab | `text=Data` in top navigation bar |
| Home link | `text=Home` |
| QAR Tenant label | `text=QAR Tenant` in top-right corner |

**Methods:**
- `waitForDashboard()` — Wait for home page to fully load
- `clickDataTab()` — Click "Data" in top navigation
- `isLoggedIn()` — Verify user is logged in (tenant label visible)

---

### 8. `DataPage.java` — Data Tab & Material Master Grid POM

**Locators:**

| Element | Locator Strategy |
|---------|-----------------|
| Sidebar search | `input[placeholder="Search data"]` |
| Material Master link | `text=Material Master` in sidebar |
| New record button | `button:has-text("New record")` |
| Flow dropdown panel | The overlay panel with FLOWS heading |
| Flow search input | Search input inside the flows panel |
| Flow option | `text=#3step process` in dropdown |
| Global search bar | `input[placeholder="Search"]` (top center) |
| Grid table | The data grid/table element |
| Grid rows | Table rows in the data grid |

**Methods:**
- `clickMaterialMasterInSidebar()` — Click Material Master in left sidebar
- `waitForGrid()` — Wait for the data grid to load (loading skeleton disappears)
- `clickNewRecordDropdown()` — Click the "New record ▾" dropdown button
- `selectFlow(String flowName)` — Select a flow from the dropdown list
- `searchInGlobalSearch(String query)` — Type in the global search bar
- `getSearchResultCount()` — Get the count of search results displayed

---

### 9. `NewRecordPage.java` — New Record Form POM (Most Complex)

**Locators:**

| Element | Locator Strategy |
|---------|-----------------|
| Page title | `text=Material Master/#3step process/New Record` |
| Header Data tree node | `text=Header Data` in left tree panel |
| Plant tree node | `text=plant` in left tree panel |
| Plant Add icon | Add button/icon next to "plant" node |
| Plant picker dialog | Dialog/overlay with plant list |
| Plant row (0001) | Row containing `0001` in picker |
| Plant:0001 tree node | `text=Plant:0001` in tree |
| Automation number input | Input field under "Automation number" label |
| Material Type dropdown | Dropdown/combobox under "Material Type *" label |
| Material Type option | Option from filtered list |
| Submit button | `button:has-text("Submit")` |
| Validation panel header | `text=Validation` heading on right side |
| Validation success msg | `text=All edited fields have been successfully validated` |
| Validation error badge | `text=ERRORS` badge |
| Validation error message | `text=Field value not present` |
| Validation error detail | `text=Plant:0001/Lot Size` |
| Toast/snackbar | `text=Please fix all validation errors before` |
| Lot Size dropdown | Dropdown under "Lot Size *" label |
| Lot Size FX option | `text=FX -- Fixed order quantity` |

**Methods:**
- `waitForNewRecordForm()` — Wait for form to load
- `expandHeaderData()` — Expand "Header Data" in tree
- `expandPlantNode()` — Expand "plant" in tree
- `openPlantPicker()` — Click Add icon next to plant
- `selectPlant(String plantCode)` — Select plant from picker dialog
- `verifyTreeStructure()` — Verify Plant:0001 with Valuation Data, Storage Data sub-nodes
- `enterAutomationNumber(String number)` — Fill the Automation number field
- `selectMaterialType(String searchText)` — Search and select Material Type
- `clickSubmit()` — Click the Submit button
- `isValidationSuccessVisible()` — Assert green success message appears
- `isValidationErrorVisible()` — Assert red ERRORS badge appears
- `getValidationErrorMessage()` — Get error text (e.g., "Field value not present")
- `getValidationErrorDetail()` — Get detail (e.g., "Plant:0001/Lot Size")
- `isToastMessageVisible(String expectedText)` — Assert toast message text
- `clickPlantNodeInTree()` — Navigate to Plant:0001 section
- `selectLotSize(String value)` — Select lot size from dropdown
- `waitForSubmissionComplete()` — Wait for loading/spinner after submit

---

### 10. `WaitHelper.java` — Custom Wait Utilities

**Methods:**
- `waitForAngularReady(Page page)` — Wait for Angular HTTP requests to settle
- `waitForOverlayToDisappear(Page page)` — Wait for CDK overlay backdrops to close
- `waitForSpinnerToDisappear(Page page)` — Wait for loading spinners
- `scrollToElement(Page page, Locator element)` — Scroll element into viewport
- `retryClick(Locator element, int maxRetries)` — Click with retry for animated elements

---

### 11. `MaterialMasterCreationTest.java` — TC1: Initiator Flow

```java
@Test(priority = 1)
testLogin
// → Login as initiator (reads username/password from config), select QAR Tenant

@Test(priority = 2, dependsOnMethods = "testLogin")
testNavigateToDataTab
// → Click "Data" tab, wait for sidebar, click "Material Master"

@Test(priority = 3, dependsOnMethods = "testNavigateToDataTab")
testCreateNewRecord
// → Click "New record" dropdown → Select "#3step process" flow

@Test(priority = 4, dependsOnMethods = "testCreateNewRecord")
testExpandTreeAndAddPlant
// → Expand Header Data → Expand plant → Add Plant 0001
// → Verify tree: Plant:0001 -- Plant0001, Valuation Data, Storage Data

@Test(priority = 5, dependsOnMethods = "testExpandTreeAndAddPlant")
testFillFormData
// → Generate random automation number: "AUTO_" + System.currentTimeMillis()
// → Enter automation number in field
// → Scroll down, select Material Type (search "m", pick option)

@Test(priority = 6, dependsOnMethods = "testFillFormData")
testFirstSubmitAndValidation
// → Click Submit
// → Assert: "All edited fields have been successfully validated." (green ✅)
// → Assert: ERRORS badge appears
// → Assert: "Field value not present" + "Plant:0001/Lot Size"
// → Assert: Toast "Please fix all validation errors before..."

@Test(priority = 7, dependsOnMethods = "testFirstSubmitAndValidation")
testFixLotSizeError
// → Click Plant:0001 node in tree (highlighted red)
// → Scroll to Lot Size field in PLANT FIELDS section
// → Select "FX -- Fixed order quantity"

@Test(priority = 8, dependsOnMethods = "testFixLotSizeError")
testFinalSubmit
// → Click Submit again
// → Wait for submission to complete
// → Verify redirect back to grid

@Test(priority = 9, dependsOnMethods = "testFinalSubmit")
testSearchRecord
// → Type automation number in global Search bar
// → Verify search behavior (results or "0 records found")
```

> **Random Automation Number**: Generated as `"AUTO_" + System.currentTimeMillis()` (e.g., `AUTO_1713198532456`). Stored in a static field shared across test methods and written to a temp file for the reviewer test to read.

---

### 12. `MaterialMasterApprovalTest.java` — TC2: Reviewer Flow

```java
@Test(priority = 1)
testReviewerLogin
// → Login as reviewer (reads credentials from config), select QAR Tenant

@Test(priority = 2, dependsOnMethods = "testReviewerLogin")
testNavigateToTasks
// → Click Home → Tasks or navigate to inbox to find submitted records

@Test(priority = 3, dependsOnMethods = "testNavigateToTasks")
testFindAndOpenRecord
// → Search for the record created by the initiator
// → Open the record to view details

@Test(priority = 4, dependsOnMethods = "testFindAndOpenRecord")
testReviewAndApprove
// → Verify record details match initiator's data
// → Click Approve/Review button to advance the workflow
```

---

### 13. `testng.xml` — TestNG Suite Configuration

```xml
<!DOCTYPE suite SYSTEM "https://testng.org/testng-1.0.dtd">
<suite name="MDO Fuse Material Master Suite" verbose="1">
    <test name="Material Master Creation - Initiator">
        <classes>
            <class name="com.mdo.fuse.automation.tests.MaterialMasterCreationTest"/>
        </classes>
    </test>
    <test name="Material Master Approval - Reviewer">
        <classes>
            <class name="com.mdo.fuse.automation.tests.MaterialMasterApprovalTest"/>
        </classes>
    </test>
</suite>
```

Tests are ordered in the XML suite — **Initiator runs first**, **Reviewer runs second**. Each test class gets its own browser context.

---

## Key Design Decisions

### 1. Random Automation Number
- Generated as `"AUTO_" + System.currentTimeMillis()` (e.g., `AUTO_1713198532456`)
- Stored in a shared static field AND written to a temp file for cross-test-class access
- The reviewer test reads this value to locate the correct record

### 2. Validation Message Assertions
- After **first Submit**: Assert ✅ "All edited fields have been successfully validated." appears
- Then assert: ❌ "Field value not present" + "Plant:0001/Lot Size" error appears
- Assert toast: "Please fix all validation errors before..."
- After fixing Lot Size and **re-submitting**: Assert successful submission (no errors)

### 3. Angular Material UI Handling
- Uses `WaitHelper` for dynamic waits (no hardcoded `Thread.sleep`)
- Handles CDK overlay backdrop for Material dropdowns and dialogs
- Waits for Angular HTTP requests to complete before interacting
- Retry logic for click operations on animated/transitioning elements

### 4. Credentials Management
- All credentials stored in `config.properties`
- `ConfigReader` singleton provides access to all properties
- Test classes reference config values — never hardcode URLs or passwords

---

## Verification Plan

### Automated Tests
1. Run `mvn clean test` in headed mode
2. Verify all 9 test methods in `MaterialMasterCreationTest` pass
3. Verify all 4 test methods in `MaterialMasterApprovalTest` pass
4. Check validation message assertions pass correctly

### Manual Verification
- Watch the headed browser execution to confirm UI interactions match the video
- Verify the random automation number is unique each run
- Confirm credentials are read from `config.properties` (no hardcoding)

---

## Open Questions

1. **Reviewer Approval Flow**: The video primarily shows the initiator flow. The reviewer approval steps need confirmation:
   - Does the reviewer go to "Home" → "Tasks" to find the record?
   - Or go to "Data" → "Material Master" and filter by status?
   - Is there a specific "Approve" button or a "Submit" action for the reviewer?

2. **Search Result Timing**: After submission, searching for the automation number shows "0 records found" in the video. This may be due to indexing delay. Should the test:
   - Wait and retry the search?
   - Skip the search verification?
   - Assert "0 records found" as expected behavior right after submit?
