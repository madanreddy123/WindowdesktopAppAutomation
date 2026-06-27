package com.pages;

import io.appium.java_client.windows.WindowsDriver;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.time.Duration;

public class UPVCioWindowsPage {

    private WindowsDriver driver;
    private WebDriverWait wait;

    public UPVCioWindowsPage(WindowsDriver driver) {

        if (driver == null) {
            throw new IllegalArgumentException("WindowsDriver instance is null.");
        }

        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    // ---------------- LOCATORS (UPDATED TO XPATH) ----------------

    private By companyName = By.xpath("//*[contains(@Name,'Enter Company Name')]");
    private By companyPhone = By.xpath("//*[contains(@Name,'Enter Company Phone')]");
    private By companyAddress = By.xpath("//*[contains(@Name,'Enter Company Address')]");

    private By clientsection = By.name("Microsoft.Maui.Controls.Platform.ShellFlyoutItemView");

    private By clientName = By.xpath("//*[contains(@Name,'Enter Client Name')]");
    private By clientPhone = By.xpath("//*[contains(@Name,'Enter Phone')]");
    private By clientAddress = By.xpath("//*[contains(@Name,'Enter Client Address')]");

    private By width = By.xpath("//*[contains(@Name,'Width')]");
    private By height = By.xpath("//*[contains(@Name,'Height')]");
    private By quantity = By.xpath("//*[contains(@Name,'Quantity')]");
    private By rate = By.xpath("//*[contains(@Name,'Unit Price')]");

    private By addItemBtn = By.xpath("//*[contains(@Name,'Add to Quotation')]");

    private By grandTotal = By.xpath("//*[contains(@Name,'Grand Total')]");

    // ---------------- SCROLL + FIND ----------------

    private WebElement findElementWithScroll(By locator) {

        for (int i = 0; i < 12; i++) {

            if (!driver.findElements(locator).isEmpty()) {

                WebElement el = driver.findElement(locator);

                try {
                    if (el.isDisplayed()) {
                        return el;
                    }
                } catch (Exception ignored) {}
            }

            try {
                new Actions(driver)
                        .sendKeys(Keys.PAGE_DOWN)
                        .pause(Duration.ofMillis(200))
                        .perform();
            } catch (Exception ignored) {}
        }

        throw new NoSuchElementException("Element not found: " + locator);
    }

    // ---------------- SAFE CLICK ----------------

    private void safeClick(WebElement el) {

        try {
            el.click();
        } catch (Exception e) {
            try {
                new Actions(driver)
                        .moveToElement(el)
                        .click()
                        .perform();
            } catch (Exception ignored) {}
        }
    }

    // ---------------- SAFE TYPE (MOST IMPORTANT FIX) ----------------

    private void safeType(WebElement el, String value) {

        safeClick(el);

        try {
            Thread.sleep(300);
        } catch (InterruptedException ignored) {}

        try {
            el.sendKeys(Keys.chord(Keys.CONTROL, "a"));
            el.sendKeys(Keys.DELETE);
            el.sendKeys(value);
        } catch (Exception e) {

            // MAUI fallback (very important)
            try {
                new Actions(driver)
                        .moveToElement(el)
                        .click()
                        .sendKeys(Keys.chord(Keys.CONTROL, "a"))
                        .sendKeys(Keys.DELETE)
                        .sendKeys(value)
                        .perform();
            } catch (Exception ignored) {}
        }
    }

    private void enterText(By locator, String value) {

        WebElement el = findElementWithScroll(locator);
        safeType(el, value);
    }

    // ---------------- PAGE METHODS ----------------

    public void enterCompanyInfo(String name, String phone, String address) {

        enterText(companyName, name);
        enterText(companyPhone, phone);
        enterText(companyAddress, address);
    }

    public void enterClientInfo(String name, String phone, String address) {

        wait.until(d -> d.findElements(clientsection).size() > 2);

        driver.findElements(clientsection).get(2).click();

        enterText(clientName, name);
        enterText(clientPhone, phone);
        enterText(clientAddress, address);
    }

}