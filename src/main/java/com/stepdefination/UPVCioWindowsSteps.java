package com.stepdefination;

import com.base.DriverManager;
import com.pages.UPVCioWindowsPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;

public class UPVCioWindowsSteps {
    private DriverManager driverManager;
    private UPVCioWindowsPage windowsPage;

    public UPVCioWindowsSteps(DriverManager driverManager) {
        this.driverManager = driverManager;
    }

    @Given("user opens the UPVCio Windows application")
    public void userOpensWindowsApp() {
        driverManager.initializeWindowsDriver();
        windowsPage = new UPVCioWindowsPage(driverManager.getWinDriver());
    }

    @When("user enters company details in Windows app: {string}, {string}, {string}")
    public void userEntersCompanyDetails(String name, String phone, String address) {
        windowsPage.enterCompanyInfo(name, phone, address);
    }

    @When("user enters client details in Windows app: {string}, {string}, {string}")
    public void userEntersClientDetails(String name, String phone, String address) {
        windowsPage.enterClientInfo(name, phone, address);
    }

}
