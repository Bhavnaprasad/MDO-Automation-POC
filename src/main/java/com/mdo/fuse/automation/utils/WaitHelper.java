package com.mdo.fuse.automation.utils;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;

/**
 * Custom wait utilities for handling Angular Material UI components,
 * CDK overlays, spinners, and dynamic content loading.
 */
public class WaitHelper {

    private static final int DEFAULT_TIMEOUT = 30000;

    /**
     * Wait for Angular application to be stable (no pending HTTP requests or animations).
     * Executes a script in the browser to check Angular's zone stability.
     */
    public static void waitForAngularReady(Page page) {
        try {
            page.waitForFunction(
                "() => { " +
                "  try { " +
                "    const testabilities = window.getAllAngularTestabilities && window.getAllAngularTestabilities(); " +
                "    if (testabilities) { " +
                "      return testabilities.every(t => t.isStable()); " +
                "    } " +
                "    return true; " +
                "  } catch(e) { return true; } " +
                "}",
                new Page.WaitForFunctionOptions().setTimeout(DEFAULT_TIMEOUT)
            );
        } catch (Exception e) {
            // Angular testability may not be available; continue with a short wait
            page.waitForTimeout(1000);
        }
    }

    /**
     * Wait for all CDK overlay backdrops to disappear.
     * Angular Material uses CDK overlays for dropdowns, dialogs, and tooltips.
     */

    /**
     * Wait for loading spinners to disappear.
     */
    public static void waitForSpinnerToDisappear(Page page) {
        try {
            // Common spinner selectors in Angular Material apps
            page.waitForSelector(
                ".mat-progress-spinner, .mat-spinner, .loading-spinner, .cdk-overlay-container .mat-progress-spinner",
                new Page.WaitForSelectorOptions()
                    .setState(WaitForSelectorState.HIDDEN)
                    .setTimeout(30000)
            );
        } catch (Exception e) {
            // No spinner present; continue
        }
    }

    /**
     * Wait for the page to finish all network requests (idle state).
     */
    public static void waitForNetworkIdle(Page page) {
        try {
            page.waitForLoadState(com.microsoft.playwright.options.LoadState.NETWORKIDLE,
                new Page.WaitForLoadStateOptions().setTimeout(30000));
        } catch (Exception e) {
            // Timeout waiting for network idle; continue
        }
    }

    /**
     * Scroll a locator element into the visible viewport.
     */
    public static void scrollToElement(Locator element) {
        element.scrollIntoViewIfNeeded(
            new Locator.ScrollIntoViewIfNeededOptions().setTimeout(10000)
        );
    }

    /**
     * Click an element with retry logic for handling animations and overlays.
     *
     * @param element    the Playwright Locator to click
     * @param maxRetries maximum number of retry attempts
     */
    public static void retryClick(Locator element, int maxRetries) {
        for (int i = 0; i < maxRetries; i++) {
            try {
                element.click(new Locator.ClickOptions().setTimeout(5000));
                return;
            } catch (Exception e) {
                if (i == maxRetries - 1) {
                    throw new RuntimeException("Failed to click element after " + maxRetries + " retries", e);
                }
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    /**
     * Wait for an element to be visible on the page.
     */
    public static void waitForElementVisible(Page page, String selector, int timeoutMs) {
        page.waitForSelector(selector,
            new Page.WaitForSelectorOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(timeoutMs)
        );
    }

    /**
     * Wait for an element to be hidden or removed from the page.
     */
    public static void waitForElementHidden(Page page, String selector, int timeoutMs) {
        try {
            page.waitForSelector(selector,
                new Page.WaitForSelectorOptions()
                    .setState(WaitForSelectorState.HIDDEN)
                    .setTimeout(timeoutMs)
            );
        } catch (Exception e) {
            // Element may never have appeared; ignore
        }
    }

    /**
     * Wait for all CDK overlay backdrops or spinners to disappear.
     * This version is more aggressive in finding and waiting for all potential blockers.
     */
    public static void waitForOverlayToDisappear(Page page) {
        System.out.println("[WaitHelper] Waiting for overlays to disappear...");
        String overlaySelector = ".cdk-overlay-backdrop, .cdk-overlay-container:not(:empty), mat-progress-bar, mat-spinner";
        try {
            // Short initial wait to let overlays appear
            page.waitForTimeout(1000);
            
            Locator overlays = page.locator(overlaySelector);
            if (overlays.count() > 0) {
                System.out.println("[WaitHelper] Found active overlays, waiting for them to hide...");
                // Standard wait for the combined selector to be hidden
                try {
                    page.waitForSelector(overlaySelector, 
                        new Page.WaitForSelectorOptions().setState(WaitForSelectorState.HIDDEN).setTimeout(20000));
                } catch (Exception e) {
                    // Force a bit more wait if it didn't hide
                    page.waitForTimeout(2000);
                }
            }
        } catch (Exception e) {
            // Ignore
        }
        page.waitForTimeout(500);
    }

    /**
     * Click an element resiliently, waiting for overlays to disappear if blocked.
     */
    public static void clickResiliently(Page page, Locator locator) {
        try {
            locator.waitFor(new Locator.WaitForOptions().setTimeout(15000));
            locator.click();
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("intercepts pointer events")) {
                System.out.println("[WaitHelper] Click intercepted by overlay, waiting and retrying...");
                waitForOverlayToDisappear(page);
                locator.click(new Locator.ClickOptions().setForce(true));
                System.out.println("[WaitHelper] Clicked successfully after overlay handling (forced).");
            } else {
                // Try one more time with force if it's just a regular failure
                try {
                    locator.click(new Locator.ClickOptions().setForce(true));
                } catch (Exception e2) {
                    throw e; // Original exception
                }
            }
        }
    }
}
