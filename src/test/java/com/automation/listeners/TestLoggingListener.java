package com.automation.listeners;

import com.automation.utils.ApiLoggingFilter;
import java.util.Arrays;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * Logs test progress, and the full request and response when a test fails.
 *
 * <p>Registered in {@code META-INF/services} so that it is active for suite, single-class and IDE runs.
 */
public class TestLoggingListener implements ITestListener {

    private static final Logger LOG = LoggerFactory.getLogger(TestLoggingListener.class);

    @Override
    public void onTestStart(ITestResult result) {
        ApiLoggingFilter.clearRecordedDetails();
        LOG.info("START {}", describe(result));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        LOG.info("PASS  {}", describe(result));
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        LOG.warn("SKIP  {}", describe(result), result.getThrowable());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        LOG.error("FAIL  {}{}{}", describe(result), System.lineSeparator(),
                ApiLoggingFilter.recordedDetails(), result.getThrowable());
    }

    private static String describe(ITestResult result) {
        String name = result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName();
        Object[] parameters = result.getParameters();
        return parameters.length == 0 ? name : name + Arrays.toString(parameters);
    }
}
