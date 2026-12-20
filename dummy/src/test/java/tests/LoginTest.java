
package tests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.lang.reflect.Method;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.*;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.MediaEntityBuilder;

public class LoginTest {

    WebDriver driver;

    static ExtentReports extent;
    ExtentTest test;

    // Create HTML Report
    @BeforeSuite
    public void startReport() throws Exception {

        Files.createDirectories(Path.of("test-output"));

        ExtentSparkReporter spark =
            new ExtentSparkReporter(
                "test-output/ExtentReport.html"
            );

        extent = new ExtentReports();
        extent.attachReporter(spark);

        extent.setSystemInfo(
            "Project", "Website Automation Testing"
        );

        extent.setSystemInfo(
            "Browser", "Google Chrome"
        );
    }

    // Launch browser before every test
    @BeforeMethod
    public void setup(Method method) {

        test = extent.createTest(method.getName());

        driver = new ChromeDriver();

        driver.manage().window().maximize();

        String websitePath = Path.of(
            "src/main/resources/site/index.html"
        ).toAbsolutePath().toUri().toString();

        driver.get(websitePath);
    }

    // TEST CASE 1: Valid Login
    @Test(priority = 1)
    public void validLoginTest() {

        driver.findElement(By.id("username"))
              .sendKeys("testuser");

        driver.findElement(By.id("password"))
              .sendKeys("Pass123");

        driver.findElement(By.id("loginBtn")).click();

        boolean dashboardVisible =
            driver.findElement(By.id("dashboard"))
                  .isDisplayed();

        Assert.assertTrue(
            dashboardVisible,
            "Dashboard should be visible"
        );

    }

    // TEST CASE 2: Invalid Login
    @Test(priority = 2)
    public void invalidLoginTest() {

        driver.findElement(By.id("username"))
              .sendKeys("wronguser");

        driver.findElement(By.id("password"))
              .sendKeys("wrong123");

        driver.findElement(By.id("loginBtn")).click();

        String errorMessage =
            driver.findElement(By.id("errorMsg"))
                  .getText();

        Assert.assertEquals(
            errorMessage,
            "Invalid username or password"
        );

    }

    // TEST CASE 3: Find Dashboard Bug
    @Test(priority = 3)
    public void dashboardSalesBugTest() {

        driver.findElement(By.id("username"))
              .sendKeys("testuser");

        driver.findElement(By.id("password"))
              .sendKeys("Pass123");

        driver.findElement(By.id("loginBtn")).click();

        String actualSales =
            driver.findElement(By.id("sales"))
                  .getText();

        String expectedSales = "₹12,500";

        Assert.assertEquals(
            actualSales,
            expectedSales,
            "BUG FOUND: Incorrect Total Sales amount"
        );

    }

    // TEST CASE 4: Logout
    @Test(priority = 4)
    public void logoutTest() {

        driver.findElement(By.id("username"))
              .sendKeys("testuser");

        driver.findElement(By.id("password"))
              .sendKeys("Pass123");

        driver.findElement(By.id("loginBtn")).click();

        driver.findElement(By.id("logoutBtn")).click();

        boolean loginVisible =
            driver.findElement(By.id("loginPage"))
                  .isDisplayed();

        Assert.assertTrue(
            loginVisible,
            "Login page should appear after logout"
        );

    }

    // Capture results and screenshots
    @AfterMethod
    public void closeBrowser(ITestResult result) {

        if (result.getStatus() == ITestResult.SUCCESS) {

            test.pass("Test Passed");

        } else if (result.getStatus() == ITestResult.FAILURE) {

            test.fail(
                "Test Failed: " + result.getThrowable()
            );

            if (driver != null) {
                try {

                    String screenshot =
                        ((TakesScreenshot) driver)
                        .getScreenshotAs(OutputType.BASE64);

                    test.fail(
                        "Failure Screenshot",
                        MediaEntityBuilder
                        .createScreenCaptureFromBase64String(
                            screenshot
                        ).build()
                    );

                } catch (Exception e) {

                    test.warning(
                        "Screenshot could not be captured"
                    );

                }
            }

        } else {

            test.skip("Test Skipped");

        }

        if (driver != null) {
            driver.quit();
        }
    }

    // Save HTML Report
    @AfterSuite
    public void finishReport() {

        extent.flush();

    }

}
