package testcomponent;

import com.fasterxml.jackson.databind.ObjectMapper;
import pages.JNLPLauncherPage;
import pages.LoginPage;
import pages.LogoutPage;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.sikuli.script.Screen;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Properties;

public class BaseTest {
    public WebDriver driver;
    public Screen screen = new Screen();
    protected Properties props;

    public void initializeDriver() throws IOException {
        props = new Properties();
        // 🔥 DYNAMIC PATH: Loading GlobalData.properties relative to project root
        String propPath = System.getProperty("user.dir") + "/src/main/java/resources/GlobalData.properties";
        FileInputStream fis = new FileInputStream(propPath);
        props.load(fis);

        String browserName = props.getProperty("browser");
        if (browserName.equalsIgnoreCase("chrome")) {
            // 🔥 NOTE: In a true CI/CD setup, use WebDriverManager or ensure the driver is in the project path
            // Example: System.getProperty("user.dir") + "/drivers/chromedriver"
            System.setProperty("webdriver.chrome.driver", "/home/developer/Documents/chromedriver"); 
            
            ChromeOptions options = new ChromeOptions();
            driver = new ChromeDriver(options);
        } else if (browserName.equalsIgnoreCase("firefox")) {
            // Firefox implementation
        } else {
            throw new RuntimeException("Browser not supported: " + browserName);
        }
    }

    public List<HashMap<String, String>> getJsonDataToHashMap(String filePath) throws IOException {
        // Read JSON content to string
        String jsonContent = FileUtils.readFileToString(new File(filePath), "UTF-8");

        // Convert String to HashMap using Jackson Databind
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readValue(jsonContent, 
            mapper.getTypeFactory().constructCollectionType(List.class, HashMap.class));
    }

    public String getScreenShot(String testCaseName, WebDriver driver) throws IOException {
        TakesScreenshot ts = (TakesScreenshot) driver;
        File source = ts.getScreenshotAs(OutputType.FILE);
        // 🔥 DYNAMIC PATH: Saving screenshots in project-level reports folder
        String destinationFile = System.getProperty("user.dir") + "/reports/" + testCaseName + ".png";
        FileUtils.copyFile(source, new File(destinationFile));
        return destinationFile;
    }

    // Utility method to login as Maker with dynamic JNLP path
    protected void loginAsMaker(JNLPLauncherPage jnlpLauncherPage, LoginPage loginPage) throws Exception {
        // 🔥 OPTIMIZATION: Pull path from properties or use a relative project resource
        String jnlpPath = System.getProperty("user.home") + "/Downloads/medplusLoginJnlp(766).jnlp";
        
        jnlpLauncherPage.launchJNLPApp(jnlpPath);
        String url = jnlpLauncherPage.fetchURLFromBrowser();
        
        if (url == null || !url.startsWith("http")) {
            throw new AssertionError("Failed to fetch a valid URL from browser: " + url);
        }

        driver.get(url);
        driver.manage().window().maximize();
        
        Listeners.logToExtent("Logging in as Maker");
        loginPage.login("Abhimaker", "Abhi@123");
    }

    // Utility method to login as Checker with dynamic JNLP path
    protected void loginAsChecker(JNLPLauncherPage jnlpLauncherPage, LoginPage loginPage) throws Exception {
        String jnlpPath = System.getProperty("user.home") + "/Downloads/medplusLoginJnlp(1192).jnlp";
        
        jnlpLauncherPage.launchJNLPApp(jnlpPath);
        String url = jnlpLauncherPage.fetchURLFromBrowser();
        
        if (url == null || !url.startsWith("http")) {
            throw new AssertionError("Failed to fetch a valid URL from browser: " + url);
        }

        driver.get(url);
        driver.manage().window().maximize();
        
        Listeners.logToExtent("Logging in as Checker");
        loginPage.login("O27634", "Abhi@123");
    }

    protected void safeLogout(LogoutPage logoutPage) {
        try {
            logoutPage.logout();
            Listeners.logToExtent("Logout successful");
        } catch (Exception e) {
            Listeners.logToExtent("Logout skipped: " + e.getMessage());
        }
    }
}