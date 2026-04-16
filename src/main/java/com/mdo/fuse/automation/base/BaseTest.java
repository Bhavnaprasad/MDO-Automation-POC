package com.mdo.fuse.automation.base;

import com.mdo.fuse.automation.config.ConfigReader;
import com.microsoft.playwright.*;
import org.testng.annotations.*;

import java.io.*;
import java.nio.file.*;

/**
 * Base test class providing Playwright browser setup and teardown.
 * Each test class gets its own browser context (isolated session).
 * Shared automation number is persisted via a temp file for cross-test-class access.
 */
public class BaseTest {

    private static Playwright playwright;
    private static Browser browser;
    protected BrowserContext context;
    protected Page page;

    // Shared automation number for cross-test-class access
    private static final String SHARED_DATA_FILE = "target/shared-test-data.txt";

    @BeforeSuite(alwaysRun = true)
    public void setupSuite() {
        ConfigReader config = ConfigReader.getInstance();

        playwright = Playwright.create();
        browser = playwright.chromium().launch(
            new BrowserType.LaunchOptions()
                .setHeadless(config.isBrowserHeadless())
                .setSlowMo(config.getBrowserSlowMo())
        );

        System.out.println("========================================");
        System.out.println("  MDO Fuse Automation Suite Started");
        System.out.println("  Browser: Chromium (headed=" + !config.isBrowserHeadless() + ")");
        System.out.println("========================================");
    }

    @BeforeClass(alwaysRun = true)
    public void setupClass() {
        ConfigReader config = ConfigReader.getInstance();

        context = browser.newContext(
            new Browser.NewContextOptions()
                .setViewportSize(1920, 1080)
                .setIgnoreHTTPSErrors(true)
        );

        // Set default timeout for all operations in this context
        context.setDefaultTimeout(config.getBrowserTimeout());

        page = context.newPage();
        page.setDefaultTimeout(config.getBrowserTimeout());

        System.out.println("[Setup] New browser context created for: " + this.getClass().getSimpleName());
    }

    @AfterClass(alwaysRun = true)
    public void teardownClass() {
        if (page != null) {
            page.close();
        }
        if (context != null) {
            context.close();
        }
        System.out.println("[Teardown] Browser context closed for: " + this.getClass().getSimpleName());
    }

    @AfterSuite(alwaysRun = true)
    public void teardownSuite() {
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
        System.out.println("========================================");
        System.out.println("  MDO Fuse Automation Suite Completed");
        System.out.println("========================================");
    }

    /**
     * Save the automation number to a shared file so the reviewer test can read it.
     */
    protected void saveSharedData(String key, String value) {
        try {
            Path path = Paths.get(SHARED_DATA_FILE);
            Files.createDirectories(path.getParent());

            // Append key=value to the file
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(path.toFile(), true))) {
                writer.write(key + "=" + value);
                writer.newLine();
            }
            System.out.println("[SharedData] Saved: " + key + " = " + value);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save shared test data", e);
        }
    }

    /**
     * Read a shared data value by key (written by a previous test class).
     */
    protected String readSharedData(String key) {
        try {
            Path path = Paths.get(SHARED_DATA_FILE);
            if (!Files.exists(path)) {
                return null;
            }
            return Files.readAllLines(path).stream()
                .filter(line -> line.startsWith(key + "="))
                .map(line -> line.substring(key.length() + 1))
                .findFirst()
                .orElse(null);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read shared test data", e);
        }
    }
}
