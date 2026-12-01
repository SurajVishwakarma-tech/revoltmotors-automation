package com.automation.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Stream;

public final class ScreenshotUtils {
    private ScreenshotUtils() {
    }

    public static void clearPreviousScreenshots() {
        Path reportsDir = Paths.get(System.getProperty("user.dir"), "reports");
        deletePngFiles(reportsDir, true);
        deletePngFiles(reportsDir.resolve("screenshots"), false);
    }

    public static String capture(WebDriver driver, String testName) {
        String filePrefix = testName == null || testName.isBlank()
                ? "test"
                : testName.replaceAll("[^a-zA-Z0-9._-]", "_");
        Path screenshotDir = Paths.get(System.getProperty("user.dir"), "reports", "screenshots");
        Path screenshotPath = screenshotDir.resolve(filePrefix + "_" + UUID.randomUUID() + ".png");

        try {
            Files.createDirectories(screenshotDir);
            Files.write(screenshotPath, ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
            return screenshotPath.toString();
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to save screenshot: " + screenshotPath, exception);
        }
    }

    private static void deletePngFiles(Path directory, boolean legacyNamesOnly) {
        if (!Files.isDirectory(directory)) {
            return;
        }

        List<Path> screenshots;
        try (Stream<Path> files = Files.list(directory)) {
            screenshots = files
                    .filter(Files::isRegularFile)
                    .filter(path -> isScreenshot(path, legacyNamesOnly))
                    .toList();
        } catch (IOException exception) {
            throw new UncheckedIOException("Unable to list screenshot directory: " + directory, exception);
        }

        for (Path screenshot : screenshots) {
            try {
                Files.deleteIfExists(screenshot);
            } catch (IOException exception) {
                throw new UncheckedIOException("Unable to delete previous screenshot: " + screenshot, exception);
            }
        }
    }

    private static boolean isScreenshot(Path path, boolean legacyNamesOnly) {
        String fileName = path.getFileName().toString();
        if (!fileName.toLowerCase(Locale.ROOT).endsWith(".png")) {
            return false;
        }
        return !legacyNamesOnly || fileName.matches("[a-zA-Z0-9._-]+_\\d+\\.png");
    }
}
