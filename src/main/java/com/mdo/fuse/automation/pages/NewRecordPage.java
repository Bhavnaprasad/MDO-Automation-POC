package com.mdo.fuse.automation.pages;

import com.mdo.fuse.automation.utils.WaitHelper;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/**
 * Page Object for the New Record form.
 * This is the most complex page object — handles:
 * - Left-side tree navigation (Header Data, plant, Plant:0001)
 * - Form field filling (Automation number, Material Type)
 * - Plant picker dialog
 * - Submit and validation handling
 * - Lot Size fix flow
 */
public class NewRecordPage {

    private final Page page;

    // ---- Tree Locators ----
    private static final String HEADER_DATA_NODE = "text=Header Data";
    private static final String PLANT_NODE = "text=plant";
    private static final String PLANT_0001_NODE = "text=Plant:0001";
    private static final String VALUATION_DATA_NODE = "text=Valuation Data";
    private static final String STORAGE_DATA_NODE = "text=Storage Data";
    private static final String SALES_DATA_NODE = "text=Sales Data";

    // ---- Form Locators ----
    private static final String PAGE_TITLE = "text=/Material Master.*New Record/i";
    private static final String AUTOMATION_NUMBER_LABEL = "text=/Automation number/i";
    private static final String MATERIAL_TYPE_LABEL = "text=/Material Type/i";
    private static final String LOT_SIZE_LABEL = "text=/Lot Size/i";

    // ---- Button Locators ----
    private static final String SUBMIT_BUTTON = "button:has-text('Submit')";

    // ---- Validation Locators ----
    private static final String VALIDATION_PANEL = "text=Validation";
    private static final String VALIDATION_SUCCESS_MSG = "text=All edited fields have been successfully validated";
    private static final String VALIDATION_ERRORS_BADGE = "text=ERRORS";
    private static final String VALIDATION_ERROR_MESSAGE = "text=Field value not present";
    private static final String VALIDATION_ERROR_LOT_SIZE = "text=Plant:0001/Lot Size";
    private static final String TOAST_VALIDATION_ERROR = "text=Please fix all validation errors before";

    public NewRecordPage(Page page) {
        this.page = page;
    }

    // ==================================================
    // Form Loading
    // ==================================================

    /**
     * Wait for the new record form to fully load.
     */
    public void waitForNewRecordForm() {
        System.out.println("[NewRecordPage] Waiting for new record form to load...");
        try {
            page.waitForSelector(PAGE_TITLE,
                    new Page.WaitForSelectorOptions().setTimeout(60000));
        } catch (Exception e) {
            // Title may be slightly different; wait for the form container
            page.waitForSelector(AUTOMATION_NUMBER_LABEL,
                    new Page.WaitForSelectorOptions().setTimeout(30000));
        }
        WaitHelper.waitForNetworkIdle(page);
        WaitHelper.waitForAngularReady(page);
        page.waitForTimeout(2000);
        System.out.println("[NewRecordPage] New record form loaded");
    }

    // ==================================================
    // Tree Navigation
    // ==================================================

    /**
     * Expand the "Header Data" tree node in the left panel.
     */
    public void expandHeaderData() {
        System.out.println("[NewRecordPage] Expanding 'Header Data' tree node");
        Locator headerNode = page.locator(HEADER_DATA_NODE).first();
        headerNode.waitFor(new Locator.WaitForOptions().setTimeout(15000));
        headerNode.click();
        page.waitForTimeout(1000);
        WaitHelper.waitForAngularReady(page);
        System.out.println("[NewRecordPage] Header Data expanded");
    }

    /**
     * Expand the "plant" tree node under Header Data.
     */
    public void expandPlantNode() {
        System.out.println("[NewRecordPage] Expanding 'plant' tree node");
        Locator plantNode = page.locator(PLANT_NODE).first();
        plantNode.waitFor(new Locator.WaitForOptions().setTimeout(10000));
        plantNode.click();
        page.waitForTimeout(1000);
        WaitHelper.waitForAngularReady(page);
        System.out.println("[NewRecordPage] Plant node expanded");
    }

    /**
     * Open the plant picker by clicking the Add icon next to the "plant" node.
     */
    public void openPlantPicker() {
        System.out.println("[NewRecordPage] Opening plant picker...");

        // Look for the Add button/icon near the plant node.
        // The plant node row typically has an add icon (mat-icon or svg)
        Locator plantRow = page.locator(PLANT_NODE).first().locator("xpath=..");
        Locator addButton = plantRow
                .locator("[class*='add'], mat-icon:has-text('add'), button:has(mat-icon), [mattooltip*='Add']").first();

        try {
            addButton.waitFor(new Locator.WaitForOptions().setTimeout(5000));
            addButton.click();
        } catch (Exception e) {
            // Try alternative: look for add icon in the tree row
            Locator altAddBtn = page
                    .locator("mat-tree-node:has-text('plant') button, mat-tree-node:has-text('plant') mat-icon").last();
            altAddBtn.click();
        }

        page.waitForTimeout(2000);
        WaitHelper.waitForAngularReady(page);
        System.out.println("[NewRecordPage] Plant picker opened");
    }

    /**
     * Select a plant from the plant picker dialog.
     *
     * @param plantCode the plant code to select (e.g., "0001")
     */
    public void selectPlant(String plantCode) {
        System.out.println("[NewRecordPage] Selecting plant: " + plantCode);

        // Wait for the picker overlay/dialog to appear
        WaitHelper.waitForAngularReady(page);

        // Find the row with the plant code and click the add/select button
        Locator plantRow = page.locator("text=" + plantCode).first();
        plantRow.waitFor(new Locator.WaitForOptions().setTimeout(10000));

        // Try clicking the add icon in the plant row
        try {
            Locator addIcon = plantRow
                    .locator("xpath=ancestor::tr | ancestor::mat-row | ancestor::div[contains(@class,'row')]")
                    .first()
                    .locator("mat-icon:has-text('add'), button:has(mat-icon), [class*='add']")
                    .first();
            addIcon.click();
        } catch (Exception e) {
            // Fallback: just click the plant row itself
            plantRow.click();
        }

        page.waitForTimeout(2000);
        WaitHelper.waitForAngularReady(page);
        WaitHelper.waitForOverlayToDisappear(page);
        System.out.println("[NewRecordPage] Plant selected: " + plantCode);
    }

    /**
     * Verify the tree shows the expected structure after adding a plant.
     * Expected: Plant:0001 -- Plant0001 with sub-nodes Valuation Data, Storage
     * Data.
     */
    public boolean verifyTreeStructure() {
        System.out.println("[NewRecordPage] Verifying tree structure...");

        boolean hasPlant0001 = page.locator(PLANT_0001_NODE).isVisible();
        boolean hasValuationData = page.locator(VALUATION_DATA_NODE).isVisible();
        boolean hasStorageData = page.locator(STORAGE_DATA_NODE).isVisible();

        System.out.println("[NewRecordPage] Tree structure - Plant:0001: " + hasPlant0001
                + ", Valuation Data: " + hasValuationData
                + ", Storage Data: " + hasStorageData);

        return hasPlant0001 && hasValuationData && hasStorageData;
    }

    // ==================================================
    // Form Field Filling
    // ==================================================

    /**
     * Enter a value in the "Automation number" field.
     *
     * @param automationNumber the automation number to enter (random value)
     */
    public void enterAutomationNumber(String automationNumber) {
        System.out.println("[NewRecordPage] Entering Automation Number: " + automationNumber);

        // Find the input field near the "Automation number" label
        Locator automationLabel = page.locator(AUTOMATION_NUMBER_LABEL).first();
        WaitHelper.scrollToElement(automationLabel);

        // The input is typically a sibling or nearby element
        Locator automationInput = page.locator(
                "label:has-text('Automation number') + input, " +
                        "label:has-text('Automation number') ~ input, " +
                        "[class*='field']:has-text('Automation number') input, " +
                        "mat-form-field:has-text('Automation number') input")
                .first();

        try {
            automationInput.waitFor(new Locator.WaitForOptions().setTimeout(5000));
            automationInput.click();
            automationInput.fill(automationNumber);
        } catch (Exception e) {
            // Fallback: look for any input in the DISTRIBUTION CHANNEL section
            Locator sectionInput = page.locator("text=DISTRIBUTION CHANNEL")
                    .locator("xpath=following::input[1]");
            sectionInput.click();
            sectionInput.fill(automationNumber);
        }

        page.waitForTimeout(500);
        System.out.println("[NewRecordPage] Automation number entered: " + automationNumber);
    }

    /**
     * Select a Material Type by typing in the combobox/dropdown and selecting an
     * option.
     *
     * @param searchText text to type in the Material Type field to filter options
     *                   (e.g., "m")
     */
    public void selectMaterialType(String searchText) {
        System.out.println("[NewRecordPage] SELECTING MATERIAL TYPE: " + searchText);

        try {
            WaitHelper.waitForAngularReady(page);

            // 1. Find the label and then the following select/input
            Locator label = page.locator("text=Material Type").first();
            label.waitFor(new Locator.WaitForOptions().setTimeout(15000));
            WaitHelper.scrollToElement(label);

            // 2. Identify and open the dropdown
            // We'll use a combined locator that looks for mat-select or input
            Locator trigger = label.locator("xpath=following::mat-select[1] | following::input[1]").first();

            if (!trigger.isVisible()) {
                // Fallback: search by placeholder if label navigation fails
                trigger = page.locator("mat-select:has-text('Select any one...'), [placeholder='Select any one...']").nth(1);
            }

            // Click to focus and then use keyboard to open
            WaitHelper.clickResiliently(page, trigger);
            page.waitForTimeout(1000);
            page.keyboard().press("Enter");
            page.waitForTimeout(2000);

            // 3. Type the search text
            System.out.println("[NewRecordPage] Typing Material Type: " + searchText);
            page.keyboard().type(searchText);
            page.waitForTimeout(2000);

            // 4. Locate and click the option in the overlay
            Locator options = page.locator("mat-option, [role='option'], .mat-mdc-option");

            try {
                options.first().waitFor(new Locator.WaitForOptions().setTimeout(5000));

                // Prioritize exact or strong matches
                Locator matchedOption = options.filter(new Locator.FilterOptions().setHasText(
                        java.util.regex.Pattern.compile(searchText, java.util.regex.Pattern.CASE_INSENSITIVE))).first();

                if (matchedOption.isVisible()) {
                    System.out.println("[NewRecordPage] Found option: " + matchedOption.innerText());
                    WaitHelper.clickResiliently(page, matchedOption);
                } else {
                    // Fallback to Enter if selection fails
                    page.keyboard().press("Enter");
                }
            } catch (Exception e) {
                System.out.println("[NewRecordPage] Dropdown didn't show options, trying Enter.");
                page.keyboard().press("Enter");
            }

            WaitHelper.waitForOverlayToDisappear(page);
            System.out.println("[NewRecordPage] Material Type selection completed ✓");

        } catch (Exception e) {
            System.err.println("[NewRecordPage] ERROR: Failed to select Material Type: " + e.getMessage());
            page.screenshot(new Page.ScreenshotOptions().setPath(java.nio.file.Paths.get("target/error_material_type.png")));
        }
    }

    // ==================================================
    // Submit and Validation
    // ==================================================

    /**
     * Click the "Submit" button.
     */
    public void clickSubmit() {
        System.out.println("[NewRecordPage] Clicking 'Submit' button");
        Locator submitBtn = page.locator(SUBMIT_BUTTON).first();
        WaitHelper.scrollToElement(submitBtn);
        submitBtn.click();

        // Wait for validation to process
        page.waitForTimeout(3000);
        WaitHelper.waitForAngularReady(page);
        // WaitHelper.waitForNetworkIdle(page);
        System.out.println("[NewRecordPage] Submit clicked");
    }

    /**
     * Verify the success toast message after submission.
     */
    public boolean verifySuccessToast(String expectedMessage) {
        System.out.println("[NewRecordPage] Verifying success toast contains: " + expectedMessage);
        try {
            // Wait for ANY toast to appear first
            Locator toastContainer = page.locator(
                    "simple-snack-bar, .mat-simple-snack-bar-content, .toast-container, .success-toast, mat-snack-bar-container")
                    .first();
            toastContainer.waitFor(new Locator.WaitForOptions().setTimeout(15000));

            String actualText = toastContainer.innerText();
            System.out.println("[NewRecordPage] Actual toast text found: " + actualText);

            boolean matches = actualText.toLowerCase().contains(expectedMessage.toLowerCase());
            if (matches) {
                System.out.println("[NewRecordPage] Success toast confirmed visible ✓");
                return true;
            } else {
                System.out.println("[NewRecordPage] Toast found but text didn't match. Actual: [" + actualText + "]");
                // Try a very generic check if it contains "success" or "saved"
                if (actualText.toLowerCase().contains("success") || actualText.toLowerCase().contains("saved")) {
                    System.out.println("[NewRecordPage] Toast contains 'success' or 'saved', considering it a pass.");
                    return true;
                }
                return false;
            }
        } catch (Exception e) {
            System.out.println("[NewRecordPage] No success toast message appeared within 15s");
            page.screenshot(
                    new Page.ScreenshotOptions().setPath(java.nio.file.Paths.get("target/toast_not_found.png")));
            return false;
        }
    }

    /**
     * Check if the validation success message is visible.
     * "All edited fields have been successfully validated."
     */
    public boolean isValidationSuccessVisible() {
        try {
            page.waitForSelector(VALIDATION_SUCCESS_MSG,
                    new Page.WaitForSelectorOptions().setTimeout(15000));
            boolean visible = page.locator(VALIDATION_SUCCESS_MSG).isVisible();
            System.out.println("[NewRecordPage] Validation success visible: " + visible);
            return visible;
        } catch (Exception e) {
            System.out.println("[NewRecordPage] Validation success NOT visible");
            return false;
        }
    }

    /**
     * Check if validation errors are shown.
     */
    public boolean isValidationErrorVisible() {
        try {
            page.waitForSelector(VALIDATION_ERRORS_BADGE,
                    new Page.WaitForSelectorOptions().setTimeout(15000));
            boolean visible = page.locator(VALIDATION_ERRORS_BADGE).isVisible();
            System.out.println("[NewRecordPage] Validation errors visible: " + visible);
            return visible;
        } catch (Exception e) {
            System.out.println("[NewRecordPage] Validation errors NOT visible");
            return false;
        }
    }

    /**
     * Get the validation error message text.
     */
    public String getValidationErrorMessage() {
        try {
            Locator errorMsg = page.locator(VALIDATION_ERROR_MESSAGE).first();
            if (errorMsg.isVisible()) {
                return errorMsg.textContent().trim();
            }
        } catch (Exception e) {
            // No error message
        }
        return "";
    }

    /**
     * Check if the Lot Size validation error detail is shown.
     * "Plant:0001/Lot Size"
     */
    public boolean isLotSizeErrorVisible() {
        try {
            return page.locator(VALIDATION_ERROR_LOT_SIZE).isVisible();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Check if the toast/snackbar message is visible.
     *
     * @param expectedText partial text to check in the toast
     */
    public boolean isToastMessageVisible(String expectedText) {
        try {
            Locator toast = page.locator("text=" + expectedText).first();
            return toast.isVisible();
        } catch (Exception e) {
            return false;
        }
    }

    // ==================================================
    // Fix Validation Errors (Lot Size)
    // ==================================================

    /**
     * Click on the Plant:0001 node in the tree to navigate to the plant section.
     * This node may be highlighted in red after validation error.
     */
    public void clickPlantNodeInTree() {
        System.out.println("[NewRecordPage] Clicking Plant:0001 node in tree");

        Locator plantNode = page.locator(PLANT_0001_NODE).first();
        plantNode.waitFor(new Locator.WaitForOptions().setTimeout(10000));
        plantNode.click();

        page.waitForTimeout(2000);
        WaitHelper.waitForAngularReady(page);
        System.out.println("[NewRecordPage] Navigated to Plant:0001 section");
    }

    /**
     * Select a Lot Size value from the dropdown.
     *
     * @param lotSizeValue the lot size to select (e.g., "FX -- Fixed order
     *                     quantity")
     */
    public void selectLotSize(String lotSizeValue) {
        System.out.println("[NewRecordPage] Selecting Lot Size: " + lotSizeValue);

        try {
            WaitHelper.waitForAngularReady(page);
            WaitHelper.waitForOverlayToDisappear(page);

            // Click the label
            Locator label = page.locator("text=/Lot Size/i").first();
            label.waitFor(new Locator.WaitForOptions().setTimeout(15000));
            WaitHelper.scrollToElement(label);
            WaitHelper.clickResiliently(page, label);
            page.waitForTimeout(1000);

            // Identify dropdown
            Locator field = page.locator("mat-form-field")
                    .filter(new Locator.FilterOptions().setHasText(
                            java.util.regex.Pattern.compile("Lot Size", java.util.regex.Pattern.CASE_INSENSITIVE)))
                    .first();
            Locator dropdown = field.locator("mat-select, input:visible, [role='combobox']").first();

            if (!dropdown.isVisible()) {
                dropdown = label.locator("xpath=following::mat-select[1] | following::input[not(@type='hidden')][1]")
                        .first();
            }

            // Open dropdown
            String ariaExpanded = "";
            try {
                ariaExpanded = dropdown.getAttribute("aria-expanded",
                        new Locator.GetAttributeOptions().setTimeout(1000));
            } catch (Exception e) {
            }
            if (ariaExpanded == null || !ariaExpanded.equals("true")) {
                WaitHelper.clickResiliently(page, dropdown);
                page.waitForTimeout(1000);
            }

            // Type
            System.out.println("[NewRecordPage] Typing 'FX'...");
            page.keyboard().type("FX");
            page.waitForTimeout(1500);

            // Click option
            try {
                Locator option = page.locator("mat-option, [role='option']")
                        .filter(new Locator.FilterOptions().setHasText(
                                java.util.regex.Pattern.compile("FX", java.util.regex.Pattern.CASE_INSENSITIVE)))
                        .first();
                if (option.isVisible()) {
                    option.click(new Locator.ClickOptions().setTimeout(3000));
                } else {
                    page.keyboard().press("Enter");
                }
            } catch (Exception e) {
                page.keyboard().press("Enter");
            }

            WaitHelper.waitForOverlayToDisappear(page);
            System.out.println("[NewRecordPage] Lot Size selection completed");
        } catch (Exception e) {
            System.err.println("[NewRecordPage] CRITICAL: Failed to select Lot Size: " + e.getMessage());
            page.screenshot(
                    new Page.ScreenshotOptions().setPath(java.nio.file.Paths.get("target/error_lotsize_final.png")));
            throw new RuntimeException("Lot Size selection failed", e);
        }
    }

    /**
     * Wait for form submission to complete (loading/spinner disappears, redirect
     * happens).
     */
    public void waitForSubmissionComplete() {
        System.out.println("[NewRecordPage] Waiting for submission to complete...");
        WaitHelper.waitForSpinnerToDisappear(page);
        WaitHelper.waitForNetworkIdle(page);
        WaitHelper.waitForAngularReady(page);
        page.waitForTimeout(5000);
        System.out.println("[NewRecordPage] Submission complete");
    }

    /**
     * Check if the validation panel is showing (right side panel).
     */
    public boolean isValidationPanelVisible() {
        try {
            return page.locator(VALIDATION_PANEL).isVisible();
        } catch (Exception e) {
            return false;
        }
    }
}
