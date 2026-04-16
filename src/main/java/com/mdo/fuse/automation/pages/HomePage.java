package com.mdo.fuse.automation.pages;

import com.mdo.fuse.automation.utils.WaitHelper;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/**
 * Page Object for the MDO Home/Dashboard page.
 * Provides navigation to the Data tab and verifies successful login.
 */
public class HomePage {

    private final Page page;

    // ---- Locators ----
    private static final String DATA_TAB = "text=Data";
    private static final String HOME_TAB = "text=Home";
    private static final String QAR_TENANT_LABEL = "text=QAR Tenant";
    private static final String MDO_LOGO = "img[src*='mdo'], .mdo-logo, [class*='logo']";
    private static final String TOP_NAV = "nav, [class*='navbar'], [class*='header']";

    public HomePage(Page page) {
        this.page = page;
    }

    /**
     * Wait for the dashboard/home page to fully load after login.
     */
    public void waitForDashboard() {
        System.out.println("[HomePage] Waiting for dashboard to load...");
        // Wait for the QAR Tenant label or Home tab to appear in the header
        try {
            page.waitForSelector(QAR_TENANT_LABEL,
                new Page.WaitForSelectorOptions().setTimeout(60000));
        } catch (Exception e) {
            // Try waiting for the Data tab instead
            page.waitForSelector(DATA_TAB,
                new Page.WaitForSelectorOptions().setTimeout(30000));
        }
        WaitHelper.waitForNetworkIdle(page);
        WaitHelper.waitForAngularReady(page);
        System.out.println("[HomePage] Dashboard loaded successfully");
    }

    /**
     * Navigate to the Home (Dashboard) page.
     */
    public void navigateToHome() {
        System.out.println("[HomePage] Navigating to Home...");
        Locator homeLink = page.locator(HOME_TAB).first();
        WaitHelper.clickResiliently(page, homeLink);
        WaitHelper.waitForNetworkIdle(page);
    }

    /**
     * Navigate to the Data page.
     */
    public void navigateToData() {
        System.out.println("[HomePage] Clicking 'Data' tab");
        Locator dataLink = page.locator(DATA_TAB).first();
        WaitHelper.clickResiliently(page, dataLink);
        WaitHelper.waitForNetworkIdle(page);
        System.out.println("[HomePage] Data tab clicked");
    }

    /**
     * Verify the user is logged in by checking for the tenant label.
     */
    public boolean isLoggedIn() {
        try {
            return page.locator(QAR_TENANT_LABEL).isVisible();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Click the "Data" tab in the top navigation bar.
     */
    public void clickDataTab() {
        System.out.println("[HomePage] Clicking 'Data' tab");
        Locator dataTab = page.locator(DATA_TAB).first();
        WaitHelper.clickResiliently(page, dataTab);
        WaitHelper.waitForNetworkIdle(page);
        WaitHelper.waitForAngularReady(page);
        System.out.println("[HomePage] Data tab clicked");
    }

    /**
     * Click the "Home" tab in the top navigation bar.
     */
    public void clickHomeTab() {
        System.out.println("[HomePage] Clicking 'Home' tab");
        Locator homeTab = page.locator(HOME_TAB).first();
        WaitHelper.clickResiliently(page, homeTab);
        WaitHelper.waitForNetworkIdle(page);
    }

    /**
     * Get the current page title/URL to verify navigation.
     */
    public String getCurrentUrl() {
        return page.url();
    }

    /**
     * Sign out from the application.
     */
    public void signOut() {
        System.out.println("[HomePage] Signing out...");
        try {
            // Click user profile/avatar
            Locator avatar = page.locator("mat-icon:text('person'), .user-profile, [class*='avatar']").first();
            WaitHelper.clickResiliently(page, avatar);
            page.waitForTimeout(1000);
            
            // Click Logout/Sign out
            Locator logoutBtn = page.locator("text=/Sign out|Logout|Log out/i").first();
            WaitHelper.clickResiliently(page, logoutBtn);
            
            WaitHelper.waitForNetworkIdle(page);
            System.out.println("[HomePage] Signed out successfully");
        } catch (Exception e) {
            System.err.println("[HomePage] Sign out failed: " + e.getMessage());
        }
    }
}
