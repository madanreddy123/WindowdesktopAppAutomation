package com.base;

import com.base.ConfigReader;
import io.appium.java_client.windows.WindowsDriver;
import io.appium.java_client.windows.options.WindowsOptions;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.testng.Reporter;

import java.net.URL;
import java.time.Duration;
import java.util.Properties;

public class DriverManager {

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


    public WindowsDriver getWinDriver() {
        return winDriver;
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

        if (winDriver != null) {
            winDriver.quit();
        }
    }

}