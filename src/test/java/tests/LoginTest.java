package tests;

import com.applitools.eyes.BatchInfo;
import com.applitools.eyes.RectangleSize;
import com.applitools.eyes.selenium.Configuration;
import com.applitools.eyes.selenium.Eyes;
import com.applitools.eyes.selenium.fluent.Target;

// UFG imports
import com.applitools.eyes.visualgrid.BrowserType;
import com.applitools.eyes.visualgrid.services.VisualGridRunner;
import com.applitools.eyes.visualgrid.model.*;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import org.testng.annotations.*;

public class LoginTest {

    WebDriver driver;
    Eyes eyes;
    VisualGridRunner runner;

    @BeforeMethod
    public void setup() {

        boolean isHeadless = Boolean.parseBoolean(
                System.getProperty("headless", "false")
        );

        ChromeOptions options = new ChromeOptions();

        if (isHeadless) {
            options.addArguments("--headless=new");
        }

        driver = new ChromeDriver(options);

        // UFG runner
        runner = new VisualGridRunner(5); // concurrency
        eyes = new Eyes(runner);

        BatchInfo batch = new BatchInfo("Java Selenium TestNG"); //If batch name not defined then test name defined under eyes.open  becomes batch id
       // batch.setId(System.getenv("APPLITOOLS_BATCH_ID"));

        Configuration config = new Configuration();
        config.setApiKey(System.getenv("APPLITOOLS_API_KEY"));
        config.setBatch(batch);

        // Desktop browsers
        config.addBrowser(1200, 800, BrowserType.CHROME);
        config.addBrowser(1200, 800, BrowserType.FIREFOX);

        // IOS
        config.addDeviceEmulation(DeviceName.iPhone_14_Plus, ScreenOrientation.PORTRAIT);


        //Android
        config.addDeviceEmulation(DeviceName.Pixel_5, ScreenOrientation.PORTRAIT);

        eyes.setConfiguration(config);
    }

    @Test
    public void loginTest() {

        eyes.open(
                driver,
                "Applitools Demo App",
                "Login Test",
                new RectangleSize(1200, 800)
        );

        driver.get("https://demo.applitools.com/");

        // Login page check
        eyes.check("Login Page", Target.window().fully());

        // Perform login
        driver.findElement(By.id("username")).sendKeys("demo");
        driver.findElement(By.id("password")).sendKeys("demo123");
        driver.findElement(By.id("log-in")).click();

        // Dashboard check
        eyes.check("Dashboard Page", Target.window().fully());

        eyes.close();
    }

    @AfterMethod
    public void tearDown() {

        if (eyes != null) {
            eyes.abortIfNotClosed();
        }

        if (runner != null) {
            runner.getAllTestResults(false);
        }

        if (driver != null) {
            driver.quit();
        }
    }
}