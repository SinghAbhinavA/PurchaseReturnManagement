package testcomponent;

import java.io.IOException;
import java.util.Arrays;

import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;

import resources.ExtentReporterNG;

public class Listeners extends BaseTest implements ITestListener {

    private static ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();
    ExtentReports extent = ExtentReporterNG.getReportObject();

    @Override
    public void onTestStart(ITestResult result) {

        String testName = result.getMethod().getMethodName();

        // 🔥 IMPORTANT: Make each DataProvider iteration unique
        Object[] parameters = result.getParameters();
        if (parameters != null && parameters.length > 0) {
           
        }

        ExtentTest test = extent.createTest(testName);
        extentTest.set(test);

        System.out.println("Test started: " + testName);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        extentTest.get().log(Status.PASS, "Test Passed");
        System.out.println("Test passed: " + result.getName());
    }

    @Override
    public void onTestFailure(ITestResult result) {

        ExtentTest test = extentTest.get();
        test.fail(result.getThrowable());

        // Log dataset clearly
        if (result.getParameters() != null && result.getParameters().length > 0) {
            test.log(
                Status.FAIL,
                "Failed Data Set: " + Arrays.deepToString(result.getParameters())
            );
        }

        try {
            driver = (WebDriver) result.getTestClass()
                    .getRealClass()
                    .getField("driver")
                    .get(result.getInstance());

            // 🔥 UNIQUE screenshot name per failure
            String screenshotName =
                    result.getMethod().getMethodName()
                    + "_" + System.currentTimeMillis();

            String filePath = getScreenShot(screenshotName, driver);

            test.addScreenCaptureFromPath(filePath, "Failure Screenshot");

        } catch (Exception e) {
            test.warning("Failed to capture screenshot: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("Test failed: " + result.getName());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        System.out.println("Test skipped: " + result.getName());
        extentTest.get().skip("Test Skipped");
    }

    @Override
    public void onFinish(ITestContext context) {
        System.out.println("All tests finished.");
        extent.flush();
    }

    // Utility method to log steps from test code
    public static void logToExtent(String message) {
        ExtentTest test = extentTest.get();
        if (test != null) {
            test.info(message);
        }
    }
}
