package com.mdo.fuse.automation.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.LoadState;
import com.mdo.fuse.automation.utils.WaitHelper;

/**
 * Page Object for the Data/Inventory Management page.
 */
public class DataPage {
    private final Page page;

    // Locators
    private static final String SIDEBAR_MATERIAL_MASTER = "text=Material Master";
    private static final String NEW_RECORD_BTN = "button:has(mat-icon:text('add')), .mat-mdc-menu-trigger:has-text('New record')";
    private static final String SEARCH_INPUT = "input[placeholder*='Search'], input[aria-label*='Search'], .global-search-input";
    private static final String NO_DATA_MESSAGE = "text=No data found";
    private static final String GRID_ROWS = "mat-row, tr.mat-mdc-row";

    public DataPage(Page page) {
        this.page = page;
    }

    /**
     * Click Material Master in the left sidebar.
     */
    public void clickMaterialMaster() {
        System.out.println("[DataPage] Clicking 'Material Master' in sidebar");
        WaitHelper.clickResiliently(page, page.locator(SIDEBAR_MATERIAL_MASTER).first());
        page.waitForLoadState(LoadState.NETWORKIDLE);
        System.out.println("[DataPage] Material Master clicked");
    }

    /**
     * Wait for the records grid to load.
     */
    public void waitForGridToLoad() {
        System.out.println("[DataPage] Waiting for Material Master grid to load...");
        page.waitForSelector("mat-table, .mat-mdc-table", new Page.WaitForSelectorOptions().setTimeout(30000));
        System.out.println("[DataPage] Grid loaded");
    }

    /**
     * Click the 'New record' dropdown button.
     */
    public void clickNewRecordDropdown() {
        System.out.println("[DataPage] Clicking 'New record' dropdown button");
        WaitHelper.waitForAngularReady(page);
        WaitHelper.clickResiliently(page, page.locator(NEW_RECORD_BTN).first());
        System.out.println("[DataPage] New record dropdown opened");
    }

    /**
     * Select a specific flow from the 'New record' dropdown.
     */
    public void selectFlow(String flowName) {
        System.out.println("[DataPage] Selecting flow: " + flowName);
        WaitHelper.waitForOverlayToDisappear(page);

        // Click on the flow option
        Locator flowOption = page.locator("mat-option, [role='option'], .mat-mdc-menu-item")
                .filter(new Locator.FilterOptions().setHasText(flowName)).first();
        flowOption.waitFor(new Locator.WaitForOptions().setTimeout(10000));
        flowOption.click();

        WaitHelper.waitForNetworkIdle(page);
        WaitHelper.waitForAngularReady(page);
        page.waitForTimeout(3000);
        System.out.println("[DataPage] Flow selected: " + flowName);
    }

    /**
     * Search in the global search bar with polling and retries.
     */
    // public boolean searchInGlobalSearch(String query) {
    // System.out.println("[DataPage] Searching in global search: " + query);

    // for (int i = 0; i < 1; i++) { // 24 attempts * 5 seconds = 120 seconds max
    // try {
    // WaitHelper.waitForOverlayToDisappear(page);
    // Locator searchInput = page.locator("input[placeholder*='Search'],
    // input[aria-label*='Search']").first();
    // if (!searchInput.isVisible()) {
    // searchInput = page.locator("input").first(); // fallback
    // }
    // searchInput.waitFor(new Locator.WaitForOptions().setTimeout(10000));

    // searchInput.clear();
    // searchInput.fill(query);
    // page.waitForTimeout(500);
    // page.keyboard().press("Enter");

    // WaitHelper.waitForOverlayToDisappear(page);
    // page.waitForTimeout(3000); // UI render time

    // if (isRecordVisibleInGrid(query)) {
    // System.out.println("[DataPage] Record found in grid on attempt " + (i + 1));
    // return true;
    // }

    // System.out.println(
    // "[DataPage] Attempt " + (i + 1) + ": Record " + query + " not found yet.
    // Retrying in 5s...");
    // page.screenshot(new Page.ScreenshotOptions()
    // .setPath(java.nio.file.Paths.get("target/search_attempt_" + i + ".png")));
    // page.waitForTimeout(5000);
    // } catch (Exception e) {
    // System.err.println("[DataPage] Search attempt error: " + e.getMessage());
    // page.screenshot(new Page.ScreenshotOptions()
    // .setPath(java.nio.file.Paths.get("target/search_error_" + i + ".png")));
    // }
    // }

    // return false;
    // }

    /**
     * Check if a specific value is visible in any grid cell.
     */
    public boolean isRecordVisibleInGrid(String value) {
        try {
            Locator cell = page.locator("mat-cell, td, .mat-mdc-cell")
                    .filter(new Locator.FilterOptions().setHasText(value)).first();
            return cell.isVisible();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Check if "No data found" is visible.
     */
    public boolean isNoDataFound() {
        try {
            return page.locator(NO_DATA_MESSAGE).isVisible();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Verify the status of the first/matched record in the grid.
     */
    public boolean verifyFirstRecordStatus(String expectedStatus) {
        System.out.println("[DataPage] Verifying status is: " + expectedStatus);
        try {
            // Find the status cell - usually in a column or containing the text
            Locator rows = page.locator(GRID_ROWS);
            Locator firstRow = rows.first();

            Locator statusCell = firstRow.locator(".mat-column-status, mat-cell, td")
                    .filter(new Locator.FilterOptions().setHasText(java.util.regex.Pattern
                            .compile("In Progress|Approved|Rejected|Draft", java.util.regex.Pattern.CASE_INSENSITIVE)))
                    .first();

            String actualStatus = statusCell.innerText().trim();
            System.out.println("[DataPage] Actual status: " + actualStatus);
            return actualStatus.equalsIgnoreCase(expectedStatus);
        } catch (Exception e) {
            System.err.println("[DataPage] Error verifying status: " + e.getMessage());
            return false;
        }
    }

    /**
     * Open the 'View process log' for the first/matched record.
     */
    public void viewProcessLog() {
        System.out.println("[DataPage] Opening 'View process log'...");
        try {
            // Click the more options (vertical ellipsis)
            Locator moreOptions = page.locator(GRID_ROWS).first()
                    .locator("button:has(mat-icon:text('more_vert')), .mat-mdc-menu-trigger").first();
            WaitHelper.clickResiliently(page, moreOptions);
            page.waitForTimeout(1000);

            // Click "View process log"
            Locator logOption = page.locator("text=/View process log/i").first();
            WaitHelper.clickResiliently(page, logOption);

            WaitHelper.waitForOverlayToDisappear(page);
            System.out.println("[DataPage] View process log dialog opened");
        } catch (Exception e) {
            System.err.println("[DataPage] Failed to open process log: " + e.getMessage());
        }
    }

    /**
     * Verify steps in the process log.
     */
    public boolean verifyProcessLogSteps(String creator, String reviewer) {
        System.out.println(
                "[DataPage] Verifying process log steps for Creator: " + creator + " and Reviewer: " + reviewer);
        try {
            // Wait for log content
            page.waitForSelector(".process-log-dialog, mat-dialog-container",
                    new Page.WaitForSelectorOptions().setTimeout(10000));

            // Expand all steps if needed (usually they are expanded)
            Locator expandButtons = page.locator(".mat-expansion-panel-header");
            for (int i = 0; i < expandButtons.count(); i++) {
                try {
                    expandButtons.nth(i).click();
                } catch (Exception e) {
                }
            }

            boolean creatorFound = page.locator("text=" + creator).first().isVisible();
            boolean reviewerFound = page.locator("text=" + reviewer).first().isVisible();

            System.out.println("[DataPage] Creator step found: " + creatorFound);
            System.out.println("[DataPage] Reviewer step found: " + reviewerFound);

            return creatorFound && reviewerFound;
        } catch (Exception e) {
            System.err.println("[DataPage] Error verifying process log: " + e.getMessage());
            return false;
        }
    }

    /**
     * Close the process log dialog.
     */
    public void closeProcessLog() {
        System.out.println("[DataPage] Closing process log...");
        try {
            Locator closeBtn = page.locator("button:has(mat-icon:text('close')), .mat-dialog-close, text=Close")
                    .first();
            WaitHelper.clickResiliently(page, closeBtn);
            WaitHelper.waitForOverlayToDisappear(page);
        } catch (Exception e) {
            // try press escape
            page.keyboard().press("Escape");
        }
    }
}
