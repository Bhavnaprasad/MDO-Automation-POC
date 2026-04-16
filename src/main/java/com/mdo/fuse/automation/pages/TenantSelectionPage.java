package com.mdo.fuse.automation.pages;

import com.mdo.fuse.automation.utils.WaitHelper;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/**
 * Page Object for the Tenant Selection page.
 * After login, user is presented with a list of tenants to choose from.
 */
public class TenantSelectionPage {

    private final Page page;

    // ---- Locators ----
    private static final String TENANT_LIST_CONTAINER = ".tenant-list, [class*='tenant'], [class*='select-tenant']";
    private static final String SIGN_IN_HEADER = "text=Sign in";

    public TenantSelectionPage(Page page) {
        this.page = page;
    }

    /**
     * Wait for the tenant selection page to load.
     */
    public void waitForTenantList() {
        System.out.println("[TenantSelectionPage] Waiting for tenant selection page...");
        // Wait for the "Sign in" header or tenant list to appear
        try {
            page.waitForSelector(SIGN_IN_HEADER,
                new Page.WaitForSelectorOptions().setTimeout(30000));
        } catch (Exception e) {
            // May already be past this page
        }
        WaitHelper.waitForNetworkIdle(page);
    }

    /**
     * Select a tenant by its display name.
     *
     * @param tenantName the tenant name to select (e.g., "QAR Tenant")
     */
    public void selectTenant(String tenantName) {
        System.out.println("[TenantSelectionPage] Selecting tenant: " + tenantName);

        // Wait for the tenant item to appear and click it
        Locator tenantItem = page.locator("text=" + tenantName).first();
        tenantItem.waitFor(new Locator.WaitForOptions().setTimeout(30000));
        tenantItem.click();

        WaitHelper.waitForNetworkIdle(page);
        System.out.println("[TenantSelectionPage] Tenant selected: " + tenantName);

        // Wait for redirect to dashboard
        page.waitForTimeout(3000);
        WaitHelper.waitForNetworkIdle(page);
    }
}
