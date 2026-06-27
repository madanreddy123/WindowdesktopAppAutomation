package com.stepdefination;

import com.base.ConfigReader;
import com.base.DriverManager;
import com.microsoft.playwright.Page;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import io.qameta.allure.Allure;
import io.restassured.RestAssured;
import org.json.JSONArray;
import org.json.JSONObject;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.ByteArrayInputStream;
import java.util.Collection;
import java.util.Properties;

import static io.restassured.RestAssured.given;

public class ApplicationHooks {

    WebDriver driver;

    DriverManager driverManager;
    private Properties prop;
    private ConfigReader configReader;

    public ApplicationHooks(DriverManager driverManager){
        try {
            this.driverManager=driverManager;
            this.driver = driverManager.getWinDriver();
            configReader = new ConfigReader();
            prop = configReader.init_prop();
        }
        catch (Exception e){
            throw e;
        }
    }

    @After()
    public void tearDown(Scenario scenario) {

        try {
            reportToXray("@test", scenario, "", "");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        if (scenario.isFailed()) {
            byte[] screenshot = takeScreenshot();
            scenario.attach(screenshot, "image/png", "Failure Screenshot");
        }

        else
        {
            byte[] screenshot = takeScreenshot();
            scenario.attach(screenshot, "image/png", "Success Screenshot");
        }

        driverManager.closeBrowser();
    }

    private byte[] takeScreenshot() {
        return ((TakesScreenshot) driverManager.getWinDriver())
                .getScreenshotAs(OutputType.BYTES);
    }

    private static final String BASE_URI = "https://xray.cloud.getxray.app/api/v2";
    private static final String CLIENT_ID = "";     // ← Fill with your Xray Cloud client_id from Settings > API access
    private static final String CLIENT_SECRET = ""; // ← Fill with your Xray Cloud client_secret

    /**
     * Reports Cucumber scenario result to Xray Cloud if a matching tag prefix is found.
     */

    private void reportToXray(String arg0, Scenario scenario, String executionComment, String cyclename) throws Exception {

        String tagPrefix = arg0;

        if (!tagPrefix.isEmpty()) {

            String testId = extractTestIdFromTags(scenario, tagPrefix);   // assuming this method exists
            System.out.println(testId);

            String baseURL = "https://xray.cloud.getxray.app";

            // Step 1: Set Base URI
            RestAssured.baseURI = baseURL;

            String clientId = "";     // ← fill in your actual client_id
            String clientSecret = ""; // ← fill in your actual client_secret

            // Prepare authentication payload
            String authPayload = String.format(
                    "{\"client_id\": \"%s\", \"client_secret\": \"%s\"}",
                    clientId, clientSecret
            );

            // Step 2: Get Bearer Token
            String token = given()
                    .header("Content-Type", "application/json")
                    .body(authPayload)
                    .when()
                    .post("/api/v2/authenticate")
                    .then()
                    .extract()
                    .asString()
                    .replace("\"", "")
                    .replace("\\", "");

            System.out.println("Bearer Token: " + token);

            // Step 3: Prepare test execution data
            String testKey = testId;           // usually starts with something like "XRAY-123"
            String executionKey = cyclename;   // usually starts with something like "XRAY-456"

            String statusToXray = convertScenarioStatusToXrayStatus(scenario); // assuming this method exists
            System.out.println("Xray status: " + statusToXray);

            // Build the JSON payload
            JSONObject testCase = new JSONObject();
            testCase.put("testKey", testKey);
            testCase.put("status", statusToXray);

            JSONArray testsArray = new JSONArray();
            testsArray.put(testCase);

            JSONObject body = new JSONObject();
            body.put("testExecutionKey", executionKey);
            body.put("tests", testsArray);

            System.out.println(body);

            // Step 4: Send the import request
            RestAssured.baseURI = baseURL;

            String responseBody = given()
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + token)
                    .body(body.toString())
                    .when()
                    .post("/api/v2/import/execution")
                    .then()
                    .extract()
                    .asString()
                    .replace("\"", "")
                    .replace("\\", "")
                    .trim();

            //Print the response body of x ray
//            System.out.println(responseBody);

        } else {
            System.out.println("the tag prefix is missing");
        }

        RestAssured.reset();
    }
    private String convertScenarioStatusToXrayStatus(Scenario scenario) {
        String scenarioStatus = scenario.getStatus().toString().toLowerCase();
        System.out.println("Scenario Status: " + scenarioStatus);

        return switch (scenarioStatus) {
            case "passed"   -> "EXECUTION_STATUS_PASS";   // Your original; consider "PASSED"
            case "failed"   -> "EXECUTION_STATUS_FAIL";
            case "pending"  -> "PENDING";
            case "skipped"  -> "EXECUTION_STATUS_BLOCKED"; // or "SKIPPED"
            default         -> "EXECUTION_STATUS_UNEXECUTED";
        };
    }

    private String extractTestIdFromTags(Scenario scenario, String tagPrefix) {
        Collection<String> sourceTagNames = scenario.getSourceTagNames();

        sourceTagNames.forEach(tag ->
                System.out.println("scenario has tag: " + tag)
        );

        String tagContainingPrefix = sourceTagNames.stream()
                .filter(tag -> tag.contains(tagPrefix))
                .findFirst()
                .orElse("");

        if (tagContainingPrefix.isEmpty()) {
            return "";
        }
        // Extract part after "=" (e.g. "@testId=PROJ-123" → "PROJ-123")
        String testId = tagContainingPrefix.substring(tagContainingPrefix.indexOf("=") + 1);

        System.out.println("Test ID: " + testId);

        return testId;
    }

}
