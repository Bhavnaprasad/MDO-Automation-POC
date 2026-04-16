package com.mdo.fuse.automation.pages;

import com.mdo.fuse.automation.config.ConfigReader;
import com.mdo.fuse.automation.utils.WaitHelper;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/**
 * Page Object for the MDO Fuse Login page.
 * Handles the multi-step login flow: Org ID → Username → Use Password →
 * Password → Sign In.
 */
public class LoginPage {

    private final Page page;
    private final ConfigReader config;

    // ---- Locators ----
    private static final String ORG_ID_INPUT = "input[formcontrolname='orgId'], input[placeholder*='Organization'], input[name='orgId'], .mat-input-element";
    private static final String CONTINUE_BUTTON = "button:has-text('Continue'), button[type='submit'], .mat-flat-button";
    private static final String USERNAME_INPUT = "input[formcontrolname='username'], input[placeholder*='mail'], input[type='email']";
    private static final String USE_PASSWORD_BUTTON = "button:has-text('Use password'), text=/Use password/i, .mat-button:has-text('Use password')";
    private static final String PASSWORD_INPUT = "input[type='password'], input[formcontrolname='password']";
    private static final String SIGN_IN_BUTTON = "button:has-text('Sign in'), button[type='submit'], text=/Sign in/i";

    public LoginPage(Page page) {
        this.page = page;
        this.config = ConfigReader.getInstance();
    }

    /**
     * Navigate to the login URL.
     */
    public void navigateToLogin() {
        String url = config.getAppUrl();
        System.out.println("[LoginPage] Navigating to: " + url);
        page.navigate(url);
        WaitHelper.waitForNetworkIdle(page);
        System.out.println("[LoginPage] Login page loaded");
    }

    /**
     * Enter the Organization ID and press Enter or click Continue.
     */
    /**
     * Enter the Organization ID and press Enter or click Continue.
     */
    public void enterOrgId(String orgId) {
        System.out.println("[LoginPage] Entering Org ID: " + orgId);
        try {
            Locator orgInput = page.locator(ORG_ID_INPUT).first();
            orgInput.waitFor(new Locator.WaitForOptions().setTimeout(10000));
            orgInput.fill(orgId);
        } catch (Exception e) {
            System.out.println("[LoginPage] Specific Org ID input search failed, trying generic input");
            page.locator("input").first().fill(orgId);
        }

        try {
            Locator continueBtn = page.locator(CONTINUE_BUTTON).first();
            continueBtn.click(new Locator.ClickOptions().setTimeout(5000));
        } catch (Exception e) {
            page.keyboard().press("Enter");
        }
        WaitHelper.waitForNetworkIdle(page);
    }

    /**
     * Enter the username/email.
     */
    public void enterUsername(String username) {
        System.out.println("[LoginPage] Entering Username: " + username);
        try {
            Locator usernameInput = page.locator(USERNAME_INPUT).first();
            usernameInput.waitFor(new Locator.WaitForOptions().setTimeout(20000));
            usernameInput.fill(username);
        } catch (Exception e) {
            System.out.println("[LoginPage] Specific Username input search failed, trying generic input");
            page.locator("input").first().fill(username);
        }

        try {
            Locator continueBtn = page.locator(CONTINUE_BUTTON).first();
            continueBtn.click(new Locator.ClickOptions().setTimeout(5000));
        } catch (Exception e) {
            page.keyboard().press("Enter");
        }
        WaitHelper.waitForNetworkIdle(page);
    }

    /**
     * Click the "Use Password" button if it exists.
     */
    public void clickUsePassword() {
        System.out.println("[LoginPage] Attempting to click 'Use Password'...");
        try {
            // Wait for the button to be stable and visible
            page.waitForTimeout(2000);
            Locator usePasswordBtn = page.locator(USE_PASSWORD_BUTTON).first();
            usePasswordBtn.waitFor(new Locator.WaitForOptions().setTimeout(20000));
            usePasswordBtn.click();
            System.out.println("[LoginPage] 'Use Password' clicked");
        } catch (Exception e) {
            System.out.println("[LoginPage] 'Use Password' button not found with primary locators, trying backup...");
            try {
                page.locator("text=Use password").first().click();
                System.out.println("[LoginPage] 'Use password' clicked (fallback)");
            } catch (Exception e2) {
                System.out.println("[LoginPage] 'Use Password' button not found or already on password screen");
            }
        }
        WaitHelper.waitForNetworkIdle(page);
    }

    /**
     * Enter the password.
     */
    public void enterPassword(String password) {
        System.out.println("[LoginPage] Entering password...");
        try {
            Locator passwordInput = page.locator(PASSWORD_INPUT).first();
            passwordInput.waitFor(new Locator.WaitForOptions().setTimeout(15000));
            passwordInput.fill(password);
        } catch (Exception e) {
            page.screenshot(new Page.ScreenshotOptions().setPath(java.nio.file.Paths.get("target/error_password.png")));
            // Try any password type input
            page.locator("input[type='password']").first().fill(password);
        }
    }

    /**
     * Click the Sign In button.
     */
    public void clickSignIn() {
        System.out.println("[LoginPage] Clicking 'Sign In'...");
        try {
            Locator signInBtn = page.locator(SIGN_IN_BUTTON).first();
            signInBtn.click();
        } catch (Exception e) {
            page.keyboard().press("Enter");
        }
        WaitHelper.waitForNetworkIdle(page);
        System.out.println("[LoginPage] Sign in submitted");
    }

    /**
     * Full login flow as Initiator.
     * Reads credentials from config.properties.
     */
    public void loginAsInitiator() {
        navigateToLogin();
        enterOrgId(config.getOrgId());
        enterUsername(config.getInitiatorUsername());
        clickUsePassword();
        enterPassword(config.getInitiatorPassword());
        clickSignIn();
    }

    /**
     * Full login flow as Reviewer.
     * Reads credentials from config.properties.
     */
    public void loginAsReviewer() {
        navigateToLogin();
        enterOrgId(config.getOrgId());
        enterUsername(config.getReviewerUsername());
        clickUsePassword();
        enterPassword(config.getReviewerPassword());
        clickSignIn();
    }
}
