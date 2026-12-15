package com.demoqa.listeners;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IConfigurationListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class TestExecutionListener implements ITestListener, IConfigurationListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(TestExecutionListener.class);

    @Override
    public void onTestStart(ITestResult result) {
        LOGGER.info("TEST STARTED: {}", getTestName(result));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        LOGGER.info("TEST PASSED: {} | Duration: {} ms",
                getTestName(result),
                getDuration(result));
    }

    @Override
    public void onTestFailure(ITestResult result) {
        LOGGER.error("TEST FAILED: {} | Duration: {} ms",
                getTestName(result),
                getDuration(result));

        logFailureType(result);
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        LOGGER.warn("TEST SKIPPED: {}", getTestName(result));
    }

    @Override
    public void onConfigurationFailure(ITestResult result) {
        LOGGER.error("CONFIGURATION FAILED: {}",
                getTestName(result));

        logFailureType(result);
    }

    private String getTestName(ITestResult result) {
        return result.getMethod().getQualifiedName();
    }

    private long getDuration(ITestResult result) {
        return result.getEndMillis() - result.getStartMillis();
    }

    private void logFailureType(ITestResult result) {
        Throwable failure = result.getThrowable();

        if (failure != null) {
            LOGGER.error("Failure type: {}",
                    failure.getClass().getSimpleName());
        }
    }
}