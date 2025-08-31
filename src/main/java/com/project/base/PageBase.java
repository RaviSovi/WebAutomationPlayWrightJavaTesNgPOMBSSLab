package com.project.base;

import com.google.gson.JsonObject;
import com.microsoft.playwright.*;
import com.project.config.ReadProperties;
import com.project.utilities.TestDataLoader;
import org.json.JSONObject;
import org.testng.ITestResult;
import org.testng.annotations.BeforeSuite;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;

public class PageBase extends ReadProperties {
    public static String reportFileName;
    public static String Execution = "";

    private static final ThreadLocal<Playwright> playwright = new ThreadLocal<>();
    private static final ThreadLocal<Browser> browser = new ThreadLocal<>();
    private static final ThreadLocal<BrowserContext> browsercontext = new ThreadLocal<>();
    private static final ThreadLocal<Page> page = new ThreadLocal<>();

    private static final String SAUCELABS_USERNAME = getProperty("slabs.username");
    private static final String SAUCELABS_ACCESS_KEY = getProperty("slabs.accesskey");
    public static final String SAUCELABS_URL = getProperty("slabs.eu-cental.url");

    private static final String BROWSERSTACK_USERNAME = getProperty("bs.username");
    private static final String BROWSERSTACK_ACCESS_KEY = getProperty("bs.accesskey");
    public static final String BROWSERSTACK_URL = getProperty("bs.url");

    private static String getProperty(String key) {
        try {
            return DrivergetProperty(key);
        } catch (Exception e) {
            System.err.println("Failed to load property: " + key);
            return "";
        }
    }

    /*** ========== ThreadLocal setters/getters started ========== ***/
    public static void setPlaywright(Playwright pw) {
        playwright.set(pw);
    }

    public static void setBrowser(Browser br) {
        browser.set(br);
    }

    public static void setBrowserContext(BrowserContext bc) {
        browsercontext.set(bc);
    }

    public static void setPage(Page p) {
        page.set(p);
    }

    public static Playwright getPlaywright() {
        return playwright.get();
    }

    public static Browser getBrowser() {
        return browser.get();
    }

    public static BrowserContext getBrowserContext() {
        return browsercontext.get();
    }

    public static Page getPage() {
        return page.get();
    }

    /*** ========== Browser Options started ========== ***/
    public static BrowserType.LaunchOptions getBrowserTypeLaunchOptions(String browser) {
        String[] args = new String[]{"--disable-gpu", "--no-sandbox", "--start-maximized"};
        BrowserType.LaunchOptions launchOptions = new BrowserType.LaunchOptions();
        if (browser.equalsIgnoreCase("chrome")) {
            launchOptions.setHeadless(false).setArgs(Arrays.asList(args)).setChannel(getProperty("channel.chrome"));
        } else if (browser.equalsIgnoreCase("edge")) {
            launchOptions.setHeadless(false).setArgs(Arrays.asList(args));
        } else if (browser.equalsIgnoreCase("firefox") || browser.equalsIgnoreCase("webkit")) {
            launchOptions.setHeadless(false);
        }
        return launchOptions;
    }

    public static BrowserType.ConnectOptions getBrowserTypeConnectOptions() {
        //String[] args = new String[]{"--disable-gpu","--no-sandbox","--start-maximized"};
        return new BrowserType.ConnectOptions();
    }

    /*** ========== Session creation started ========== ***/
    public static void getCurrentPlayWrightSession() {
        setPlaywright(Playwright.create());
    }

    public static void getCurrentBrowserSessionLocal(String browser) {
        Browser b = null;
        switch (browser.toLowerCase()) {
            case "chrome", "edge" -> {
                b = getPlaywright().chromium().launch(getBrowserTypeLaunchOptions(browser));
            }
            case "firefox" -> {
                b = getPlaywright().firefox().launch(getBrowserTypeLaunchOptions(browser));
            }
            case "webkit" -> {
                b = getPlaywright().webkit().launch(getBrowserTypeLaunchOptions(browser));
            }
        }
        setBrowser(b);
    }

    public static void getCurrentBrowserSessionBrowserStack(String browser, String testName, String buildName, String className) throws UnsupportedEncodingException {
        Browser b = null;
        switch (browser.toLowerCase()) {
            case "chrome", "edge" -> {
                b = getPlaywright().chromium().connect(getBrowserStackOptions(testName, buildName, className));
            }
            case "firefox" -> {
                b = getPlaywright().firefox().connect(getBrowserStackOptions(testName, buildName, className));
            }
            case "webkit" -> {
                b = getPlaywright().webkit().connect(getBrowserStackOptions(testName, buildName, className));
            }
        }
        setBrowser(b);
    }

    public static void getCurrentBrowserContextSession() {
        Browser.NewContextOptions contextOptions = new Browser.NewContextOptions();
        BrowserContext bc = null;
        if (Execution.equalsIgnoreCase("local")) {
            contextOptions.setViewportSize(null);
            if (Boolean.parseBoolean(getProperty("video.enabled"))) {
                contextOptions.setRecordVideoDir(Paths.get("Videos/"));
            }
        } else if (Execution.equalsIgnoreCase("browserstack")) {
            contextOptions.setViewportSize(1920, 1080);
            if (Boolean.parseBoolean(getProperty("video.enabled"))) {
                contextOptions.setRecordVideoDir(Paths.get("Videos/"));
            }
        } else if (Execution.equalsIgnoreCase("saucelabs")) {
            contextOptions.setViewportSize(1920, 1080);
            if (Boolean.parseBoolean(getProperty("video.enabled"))) {
                contextOptions.setRecordVideoDir(Paths.get("Videos/"));
            }
        }
        bc = getBrowser().newContext(contextOptions);
        setBrowserContext(bc);
    }

    public static void getCurrentPageSession() {
        Page pg = getBrowserContext().newPage();
        setPage(pg);
    }

    /*** ========== Session closer started ========== ***/
    public static void closeCurrentPageSession() {
        if (getPage() != null) {
            getPage().close();
            page.remove();
        }
    }

    public static void closeCurrentBrowserContextSession() {
        if (getBrowserContext() != null) {
            getBrowserContext().close();
            browsercontext.remove();
        }
    }

    public static void closeCurrentBrowserSession() {
        if (getBrowser() != null) {
            getBrowser().close();
            browser.remove();
        }
    }

    public static void closeCurrentPlayWrightSession() {
        if (getPlaywright() != null) {
            getPlaywright().close();
            playwright.remove();
        }
    }

    /*** ========== Test Cases Execution Tracing Methods ========== ***/
    public static void startTracing(String testName) {
        try {
            if (Boolean.parseBoolean(getProperty("trace.enabled"))) {
                getBrowserContext().tracing().start(new Tracing.StartOptions()
                        .setName(testName)
                        .setScreenshots(true)
                        .setSnapshots(true)
                        .setSources(true));
                System.out.println("Tracing started for test: " + testName);
            }
        } catch (Exception e) {
            System.out.println("Failed to start tracing: " + e.getMessage());
        }
    }

    public static void stopTracing(String testName) {
        try {
            if (Boolean.parseBoolean(getProperty("trace.enabled"))) {
                // Create Traces folder if not exists
                File traceDir = new File("Traces");
                if (!traceDir.exists()) {
                    traceDir.mkdirs();
                }
                String fileName = "Trace_" + testName + "_" + new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".zip";

                getBrowserContext().tracing().stop(new Tracing.StopOptions().setPath(Paths.get("Traces", fileName)));

                System.out.println("Tracing stopped. Trace saved at: Traces/" + fileName);
            }
        } catch (Exception e) {
            System.out.println("Failed to stop tracing: " + e.getMessage());
        }
    }

    /*** ========== CloudOptions - BrowserStack / Sauce Labs started ========== ***/
    public static String getBrowserStackOptions(String testName, String buildName, String className) throws UnsupportedEncodingException {
        JsonObject options = new JsonObject();
        options.addProperty("os", "windows");
        options.addProperty("os_version", "10");
        options.addProperty("browser", "chrome");
        options.addProperty("browser_version", "latest");
        options.addProperty("project", "Company Web Automation");
        options.addProperty("build", buildName);
        options.addProperty("name", className + "." + testName);
        options.addProperty("browserstack.username", BROWSERSTACK_USERNAME);
        options.addProperty("browserstack.accessKey", BROWSERSTACK_ACCESS_KEY);
        options.addProperty("browserstack.console", "info");
        options.addProperty("viewport", "1920x1080");
        options.addProperty("resolution", "1920x1080");
        //options.addProperty("browserstack.playwrightVersion", "1.latest");
        //options.addProperty("client.playwrightVersion", "1.latest");
        //options.addProperty("selfHeal", "true");
        String caps = URLEncoder.encode(options.toString(), "utf-8");
        return "wss://cdp.browserstack.com/playwright?caps=" + caps;
    }

//    public static HashMap<String, Object> getSauceLabsOptions(String testName, String buildName, String className) {
//        HashMap<String, Object> options = new HashMap<>();
//        options.put("username", SAUCELABS_USERNAME);
//        options.put("accessKey", SAUCELABS_ACCESS_KEY);
//        options.put("platformName", "Windows 11");
//        options.put("browserVersion", "latest");
//        options.put("build", buildName);
//        options.put("name", className + "." + testName);
//        return options;
//    }

    /*** ========== Update Execution status - BrowserStack / Sauce Labs started ========== ***/
    public static void updateCloudExecutionStatus(Page p, ITestResult result, String platform) {
        String status;
        String reason = "";

        switch (result.getStatus()) {
            case ITestResult.SUCCESS -> {
                status = "passed";
                reason = "Passed";
            }
            case ITestResult.FAILURE -> {
                status = "failed";
                reason = result.getThrowable() != null ? result.getThrowable().toString() : "Failed";
            }
            default -> {
                status = "skipped";
                reason = result.getThrowable() != null ? result.getThrowable().toString() : "Skipped";
            }
        }

        try {
            if (platform.equalsIgnoreCase("browserstack")) {
                JSONObject executorObject = new JSONObject();
                JSONObject argumentsObject = new JSONObject();
                argumentsObject.put("status", status);
                argumentsObject.put("reason", reason);
                executorObject.put("action", "setSessionStatus");
                executorObject.put("arguments", argumentsObject);
                String command = "browserstack_executor: " + executorObject.toString();
                p.evaluate("arg => {}", command);
            } else if (platform.equalsIgnoreCase("saucelabs")) {
                p.evaluate("sauce:job-result=" + status);
            }
        } catch (Exception e) {
            System.out.println("Unable to update execution status: " + e.getMessage());
        }
    }

    /*** ========== Load test data from Excel method started ========== ***/
    @BeforeSuite(alwaysRun = true)
    public void loadTestData() {
        TestDataLoader.loadAllExcelData("src\\test\\resources\\WebAutomation\\TestData\\");
    }
}