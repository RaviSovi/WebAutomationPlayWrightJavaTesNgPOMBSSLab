package com.project.base;

import com.project.utilities.PageManager;
import com.project.utilities.Pages;
import org.testng.ITestContext;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Parameters;

import java.lang.reflect.Method;

public class DriverFactory extends PageBase {

    @BeforeMethod(alwaysRun = true)
    @Parameters({"execution", "browser"})
    public void setupDriver(String execution, String browser, Method method, ITestContext context) throws Exception {
        Execution = execution;
        String className = context.getAllTestMethods()[0].getRealClass().getSimpleName();
        System.out.println("Test cases are running on: '" + Execution + "' and '" + browser + "' Browser.");

        getCurrentPlayWrightSession();
        switch (execution.toLowerCase()) {
            case "local" -> {
                getCurrentBrowserSessionLocal(browser);
            }
            case "browserstack" -> {
                getCurrentBrowserSessionBrowserStack(browser, method.getName(), context.getSuite().getName(), className);
            }
            case "saucelabs" -> {
            }
        }
        getCurrentBrowserContextSession();
        getCurrentPageSession();
        getPage().setDefaultTimeout(Long.parseLong(DrivergetProperty("page.load.timeout")));
        getPage().setDefaultNavigationTimeout(Long.parseLong(DrivergetProperty("page.load.timeout")));
        System.out.println("Launching with local Playwright driver");
        startTracing(method.getName());
    }

    @AfterMethod(alwaysRun = true)
    @Parameters({"execution"})
    public void tearDown(String platform, ITestResult result, Method method) {
        try {
            updateCloudExecutionStatus(getPage(), result, platform);
        } catch (Exception e) {
            System.out.println("Failed to update cloud execution status: " + e.getMessage());
        }
        closeCurrentPageSession();
        stopTracing(method.getName());
        closeCurrentBrowserContextSession();
        closeCurrentBrowserSession();
        closeCurrentPlayWrightSession();

        PageManager.unload();
        Pages.unloadPages();
    }

    @BeforeSuite(alwaysRun = true)
    @Parameters({"execution"})
    public void initExtentReportName(String execution, ITestContext context) {
        reportFileName = context.getSuite().getName() + " " + execution + ".html";
    }
}