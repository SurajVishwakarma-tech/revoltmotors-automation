package com.automation.listeners;

import com.automation.utils.ScreenshotUtils;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.ISuite;
import org.testng.ISuiteListener;

public class TestListener implements ITestListener, ISuiteListener {
    private static final ThreadLocal<ExtentTest> TEST = new ThreadLocal<>();
    private static final ExtentReports REPORTS = ExtentReportManager.getInstance();

    @Override
    public void onStart(ISuite suite) {
        ScreenshotUtils.clearPreviousScreenshots();
    }

    @Override
    public void onTestStart(ITestResult result) {
        ExtentTest test = REPORTS.createTest(
                result.getTestClass().getName() + "." + result.getMethod().getMethodName()
        );
        TEST.set(test);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        if (TEST.get() != null) {
            TEST.get().fail(result.getThrowable());
            attachScreenshot(result);
        }
        TEST.remove();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        if (TEST.get() != null) {
            TEST.get().skip(result.getThrowable());
        }
        TEST.remove();
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        if (TEST.get() != null) {
            TEST.get().pass("Test passed");
            attachScreenshot(result);
        }
        TEST.remove();
    }

    @Override
    public void onFinish(ISuite suite) {
        REPORTS.flush();
    }

    private void attachScreenshot(ITestResult result) {
        Object screenshotPath = result.getAttribute("testScreenshot");
        if (screenshotPath instanceof String path) {
            TEST.get().addScreenCaptureFromPath(path);
        }
    }
}
