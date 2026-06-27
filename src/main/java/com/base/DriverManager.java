package com.base;

import com.base.ConfigReader;
import com.microsoft.playwright.*;
import com.microsoft.playwright.BrowserType.LaunchOptions;
import io.appium.java_client.windows.WindowsDriver;
import io.appium.java_client.windows.options.WindowsOptions;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.testng.Reporter;

import java.net.URL;
import java.time.Duration;
import java.util.Properties;

public class DriverManager {
    private Playwright playwright;
    private Browser browser;
    private BrowserContext context;
    private Page page;
    private WindowsDriver winDriver;
    private Properties prop;
    private ConfigReader configReader;

    public DriverManager() {
        try {
            configReader = new ConfigReader();
            prop = configReader.init_prop();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Page getPage() {
        return page;
    }

    public WindowsDriver getWinDriver() {
        return winDriver;
    }

    public void initializeDriver() {
        playwright = Playwright.create();
        String BrowserName = null;
        if (Reporter.getCurrentTestResult() != null) {
            BrowserName = Reporter.getCurrentTestResult().getTestContext().getCurrentXmlTest().getParameter("browser");
        }
        if (BrowserName == null) {
            BrowserName = "chrome";
        }
        switch (BrowserName.toLowerCase()) {
            case "edge":
              browser= playwright.chromium().launch(new LaunchOptions().setChannel("msedge").setHeadless(false));
                break;
            case "chrome":
                browser= playwright.chromium().launch(new LaunchOptions().setChannel("chrome").setHeadless(false));
                break;
            case "firefox":
                browser= playwright.firefox().launch(new LaunchOptions().setHeadless(false));
                break;
            case "gridchrome":

                String wsendpoint = "ws://localhost:56214/239ac884a1acbce4b0b144e09f7712be";
                browser= playwright.chromium().connect(wsendpoint);
                break;
            default:
                throw new IllegalArgumentException("Unexpected browser: " + BrowserName);
        }
        context = browser.newContext();
        context.setDefaultTimeout(1000*10);
        page = context.newPage();
    }

    public void initializeWindowsDriver() {
        if (winDriver != null) {
            System.out.println("WindowsDriver is already initialized");
            return;
        }

        try {
            WindowsOptions options = new WindowsOptions();

            options.setPlatformName("Windows");
            options.setPlatformName("WindowsPC");
            options.setAutomationName("Windows");

            // IMPORTANT: your app id
            options.setApp("MadanMohanReddy.UPVCio_4g1xxz5b91mp0!App");

            options.setNewCommandTimeout(Duration.ofSeconds(300));
            options.setCapability("ms:waitForAppLaunch", 20);

            // FIXED PORT (your server runs on 4725)
            winDriver = new WindowsDriver(
                    new URL("http://127.0.0.1:4723/"),
                    options
            );

            winDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

            System.out.println("✅ WindowsDriver initialized successfully!");

        } catch (Exception e) {
            System.out.println("❌ Failed to initialize WindowsDriver");
            throw new RuntimeException("WindowsDriver initialization failed", e);
        }
    }

    public void closeBrowser() {
        if (page != null) {
            page.close();
        }
        if (context != null) {
            context.close();
        }
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
        if (winDriver != null) {
            winDriver.quit();
        }
    }

}