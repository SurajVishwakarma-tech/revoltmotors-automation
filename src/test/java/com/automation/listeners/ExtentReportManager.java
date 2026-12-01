package com.automation.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

import java.nio.file.Path;
import java.nio.file.Paths;

public final class ExtentReportManager {
    private static ExtentReports extent;

    private ExtentReportManager() {
        // Utility class
    }

    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            Path reportPath = Paths.get(System.getProperty("user.dir"), "reports", "extent-report.html");
            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath.toFile());
            spark.config().setReportName("Revolt Motors Automation Report");
            spark.config().setDocumentTitle("Revolt Motors Test Execution");

            extent = new ExtentReports();
            extent.attachReporter(spark);
        }
        return extent;
    }

    public static synchronized void flush() {
        if (extent != null) {
            extent.flush();
        }
    }
}
