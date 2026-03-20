package playwright.llm;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.BrowserType.LaunchOptions;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AI1 {

    private Playwright playwright;
    private Browser browser;
    private Page page;
    private final String outputDir = "test-output/playwright.llm";
    private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    @BeforeClass
    public void setUp() {
        playwright = Playwright.create();
        LaunchOptions options = new LaunchOptions();
        // headless for CI; change to false to see the browser (headed)
        options.setHeadless(true);
        browser = playwright.chromium().launch(options);
        page = browser.newPage();

        // ensure output directory exists
        Path out = Paths.get(outputDir);
        File f = out.toFile();
        if (!f.exists()) {
            boolean created = f.mkdirs();
            System.out.println("Created output dir: " + created + " -> " + out.toAbsolutePath());
        }
    }

    @AfterClass
    public void tearDown() {
        if (page != null) page.close();
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }

    @Test
    public void testOrangeHRMLoginAndDashboardScreenshots() {
        String url = "https://opensource-demo.orangehrmlive.com/web/index.php/auth/login";
        page.navigate(url);

        // wait for the username, password and login button
        page.waitForSelector("input[name='username']", new Page.WaitForSelectorOptions().setTimeout(10000));
        page.waitForSelector("input[name='password']", new Page.WaitForSelectorOptions().setTimeout(10000));
        page.waitForSelector("button[type='submit']", new Page.WaitForSelectorOptions().setTimeout(10000));

        Assert.assertTrue(page.isVisible("input[name='username']"), "Username input should be visible");
        Assert.assertTrue(page.isVisible("input[name='password']"), "Password input should be visible");
        Assert.assertTrue(page.isVisible("button[type='submit']"), "Login button should be visible");

        // Timestamped, full-page screenshot of login page
        String ts = LocalDateTime.now().format(fmt);
        Path loginShot = Paths.get(outputDir, "login-page-" + ts + ".png");
        page.screenshot(new Page.ScreenshotOptions().setPath(loginShot).setFullPage(true));
        System.out.println("Saved login screenshot to: " + loginShot.toAbsolutePath());

        // Fill credentials and submit
        page.fill("input[name='username']", "Admin");
        page.fill("input[name='password']", "admin123");
        page.click("button[type='submit']");

        // wait for dashboard main element - fallback to topbar title if h6 text isn't present
        boolean dashboardVisible = false;
        try {
            page.waitForSelector("h6:has-text('Dashboard')", new Page.WaitForSelectorOptions().setTimeout(10000));
            dashboardVisible = page.isVisible("h6:has-text('Dashboard')");
        } catch (Exception e) {
            // try a different selector commonly present in OrangeHRM demo
            try {
                page.waitForSelector(".oxd-topbar-header-title", new Page.WaitForSelectorOptions().setTimeout(10000));
                dashboardVisible = page.isVisible(".oxd-topbar-header-title");
            } catch (Exception ignored) {
            }
        }

        Assert.assertTrue(dashboardVisible, "Dashboard header should be visible after login");

        // Timestamped, full-page screenshot of dashboard
        Path dashShot = Paths.get(outputDir, "dashboard-page-" + ts + ".png");
        page.screenshot(new Page.ScreenshotOptions().setPath(dashShot).setFullPage(true));
        System.out.println("Saved dashboard screenshot to: " + dashShot.toAbsolutePath());
    }
}