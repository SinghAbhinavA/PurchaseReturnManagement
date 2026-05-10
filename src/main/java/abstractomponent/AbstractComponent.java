package abstractomponent;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.io.File;
import java.time.Duration;
import java.util.List;
import java.util.function.Supplier;

public abstract class AbstractComponent {
    protected WebDriver driver;
    protected WebDriverWait wait;
    protected Actions actions;
    protected static final int MAX_RETRIES = 3;
    protected static final Duration POLLING_INTERVAL = Duration.ofMillis(500);

    protected static final String DB_URL = "jdbc:mysql://192.168.1.128:3306";
    protected static final String DB_USER = "varma";
    protected static final String DB_PASS = "varma321";

    public AbstractComponent(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        this.actions = new Actions(driver);
        PageFactory.initElements(driver, this);
    }
 // 🔥 UPDATED: Added ElementClickInterceptedException to the catch list
    protected <T> T retryOperation(Supplier<T> operation, String errorMessage) {
        int attempts = 0;
        Throwable lastException = null;
        
        while (attempts < MAX_RETRIES) {
            try {
                return operation.get();
            } catch (StaleElementReferenceException | NoSuchElementException | TimeoutException | ElementClickInterceptedException e) {
                lastException = e;
                attempts++;
                logInfo("Attempt " + attempts + " failed due to " + e.getClass().getSimpleName() + ". Retrying...");
                PageFactory.initElements(driver, this);
            }
        }
        throw new RuntimeException(errorMessage, lastException);
    }
    /**
     * 🔥 EXPERT UPDATE: Centralized logging for the entire framework.
     * This ensures every interaction is recorded with a timestamp for easier debugging.
     */
    protected void logInfo(String message) {
        // Standardizing the log format with a timestamp
        System.out.println("INFO [" + java.time.LocalTime.now() + "]: " + message);
    }
    /**
     * 🔥 EXPERT UPDATE: Standardized wait for clickability.
     * Use this before interacting with buttons or links that appear after a transition.
     * * @param element     The WebElement to wait for.
     * @param elementName A descriptive name for logging.
     * @return The WebElement once it is clickable.
     */
    protected WebElement waitForElementToBeClickable(WebElement element, String elementName) {
        return retryOperation(() -> {
            logInfo("Waiting for " + elementName + " to become clickable...");
            return wait.until(ExpectedConditions.elementToBeClickable(element));
        }, "Timed out waiting for " + elementName + " to be clickable.");
    }
    
    
    /**
     * 🔥 EXPERT UPDATE: Standardized Visibility Wait.
     * Ensures the element is not only present in the DOM but also visible to the user.
     * * @param element     The WebElement (usually from @FindBy) to wait for.
     * @param elementName Descriptive name for the logs.
     * @return The WebElement once it is confirmed visible.
     */
    protected WebElement waitForElementToBeVisible(WebElement element, String elementName) {
        return retryOperation(() -> {
            logInfo("Waiting for visibility of: " + elementName);
            return wait.until(ExpectedConditions.visibilityOf(element));
        }, "Timed out waiting for visibility of: " + elementName);
    }

    /**
     * 🔥 Overloaded version for By locators.
     * Useful for dynamic elements not defined by @FindBy.
     */
    protected WebElement waitForElementToBeVisible(By locator, String elementName) {
        return retryOperation(() -> {
            logInfo("Waiting for visibility of locator: " + elementName);
            return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        }, "Timed out waiting for locator visibility: " + elementName);
    }
    /**
     * 🔥 EXPERT UPDATE: Centralized Error Logging.
     * Records the error message and the full stack trace for deep debugging.
     * @param message Custom error context.
     * @param t The caught Throwable/Exception.
     */
    protected void logError(String message, Throwable t) {
        // Standardizing the error format with a timestamp
        System.err.println("ERROR [" + java.time.LocalTime.now() + "]: " + message);
        
        // Print the stack trace to the console/logs
        if (t != null) {
            t.printStackTrace();
        }
    }

    /**
     * Example of how to use logInfo within your interaction methods
     */
    protected String safeGetText(WebElement element, String elementName) {
        return retryOperation(() -> {
            WebElement el = wait.until(ExpectedConditions.visibilityOf(element));
            String text = el.getText().trim();
            
            // 🔥 LOGGING: Recording the retrieved value
            logInfo("Retrieved text from " + elementName + ": " + text);
            
            return text;
        }, "Failed to get text from element: " + elementName);
    }

    protected void safeClick(WebElement element, String elementName) {
        retryOperation(() -> {
            wait.until(ExpectedConditions.elementToBeClickable(element)).click();
            
            // 🔥 LOGGING: Confirming the action
            logInfo("Successfully clicked on: " + elementName);
            
            return null;
        }, "Failed to click element: " + elementName);
    }
 // 🔥 UPDATED: Added logging to track data entry
    protected void safeSendKeys(WebElement element, String text, String elementName) {
        retryOperation(() -> {
            WebElement el = wait.until(ExpectedConditions.visibilityOf(element));
            el.clear();
            el.sendKeys(text);
            el.sendKeys(Keys.TAB); // Trigger any validation
            logInfo("Entered text [" + text + "] into field: " + elementName);
            return null;
        }, "Failed to send keys to: " + elementName);
    }
    protected void selectFromAutocomplete(WebElement input, String value) {
        retryOperation(() -> {
            // Step 1: Click and Clear
            WebElement el = wait.until(ExpectedConditions.elementToBeClickable(input));
            el.click();
            el.clear();
            
            // Step 2: Type slowly or use a small delay for the search to trigger
            el.sendKeys(value);
            
            
            // Step 3: Wait for the dynamic listbox to appear
            // We use a general locator that looks for the text in the newly appeared list items
            String optionXpath = String.format("//*[contains(@role, 'option') or contains(@class, 'dropdown')]//*[normalize-space(text())='%s']", value);
            
            try {
                WebElement option = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath(optionXpath)));
                option.click();
                logInfo("Selected '" + value + "' from autocomplete dropdown.");
            } catch (TimeoutException e) {
                // Fallback: If no role='option' is found, try clicking by text directly
                logInfo("Standard option role not found, attempting direct text match for: " + value);
                driver.findElement(By.xpath("//*[normalize-space(text())='" + value + "']")).click();
            }
            
            return null;
        }, "Failed to select from autocomplete: " + value);
    }
    
    /**
     * 🔥 EXPERT UPDATE: Strict Autocomplete Selection.
     * Selects an option and verifies that the input field holds the correct value
     * before proceeding. This prevents "empty field" errors on form submission.
     */
    protected void selectAndVerifyAutocomplete(WebElement input, String value) {
        retryOperation(() -> {
            // Step 1: Standard Selection logic
            selectFromAutocomplete(input, value);
            
            // Step 2: Verification Wait
            logInfo("Verifying selection for '" + value + "'...");
            wait.until(d -> {
                String actualValue = input.getAttribute("value");
                return actualValue != null && actualValue.equalsIgnoreCase(value);
            });
            
            logInfo("Selection confirmed: " + value);
            return null;
        }, "Failed to confirm selection of '" + value + "' in autocomplete field.");
    }
    /**
     * 🔥 EXPERT UPDATE: Standardized wait for Toast messages.
     * Uses dynamic XPath to find the toast containing the partial text.
     */
    protected void waitForToast(String partialMessage) {
        retryOperation(() -> {
            logInfo("Waiting for Toast message: [" + partialMessage + "]");
            // Dynamic locator to find the toast container containing your text
            By toastLocator = By.xpath("//div[contains(@class,'toast')]//*[contains(text(),'" + partialMessage + "')]");
            wait.until(ExpectedConditions.visibilityOfElementLocated(toastLocator));
            return null;
        }, "Timed out waiting for toast: " + partialMessage);
    }

    /**
     * 🔥 EXPERT UPDATE: Captures the full text of the toast message.
     * Useful for extracting Request IDs or Success codes.
     */
    protected String getToastMessage(String partialMessage) {
        return retryOperation(() -> {
            By toastLocator = By.xpath("//*[contains(text(),'" + partialMessage + "')]");
            WebElement toast = wait.until(ExpectedConditions.visibilityOfElementLocated(toastLocator));
            String fullText = toast.getText().trim();
            logInfo("Captured Toast Text: " + fullText);
            return fullText;
        }, "Failed to capture text from toast: " + partialMessage);
    }

    // 🔥 MODIFIED: Added visibility wait before JS execution
    protected void setJSDate(WebElement element, String date) {
        wait.until(ExpectedConditions.visibilityOf(element));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript(
            "const input = arguments[0];" +
            "const value = arguments[1];" +
            "const nativeSetter = Object.getOwnPropertyDescriptor(" +
            "window.HTMLInputElement.prototype, 'value').set;" +
            "nativeSetter.call(input, value);" +
            "input.dispatchEvent(new Event('input', { bubbles: true }));" +
            "input.dispatchEvent(new Event('change', { bubbles: true }));",
            element, date
        );
    }
    /**
     * 🔥 EXPERT UPDATE: Standardized Page Refresh.
     * Navigates the browser to the current URL again and waits for the DOM to be ready.
     * Useful between DataProvider iterations to clear form state.
     */
    public void refreshPage() {
        retryOperation(() -> {
            logInfo("Refreshing the page to clear state...");
            driver.navigate().refresh();
            
            // Optional: Wait for a standard body element to ensure the page loaded
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("body")));
            return null;
        }, "Failed to refresh the page.");
    }
    /**
     * 🔥 EXPERT UPDATE: makeElementVisible
     * Uses JavaScript to force hidden elements (like file inputs) to appear in the DOM.
     * This is essential for Selenium's sendKeys() to work on styled upload buttons.
     * * @param element     The hidden WebElement.
     * @param elementName Descriptive name for logging.
     */
    protected void makeElementVisible(WebElement element, String elementName) {
        retryOperation(() -> {
            logInfo("Making element visible via JS: " + elementName);
            ((JavascriptExecutor) driver).executeScript(
                "arguments[0].style.display = 'block';" +
                "arguments[0].style.visibility = 'visible';" +
                "arguments[0].style.opacity = '1';", 
                element
            );
            return null;
        }, "Failed to make element visible: " + elementName);
    }
    /**
     * 🔥 EXPERT UPDATE: Standardized Pause (Wait)
     * Use this for short delays required for UI animations or async search results.
     * @param duration The time to wait (e.g., Duration.ofMillis(500)).
     */
    protected void waitFor(Duration duration) {
        try {
            logInfo("Pausing execution for " + duration.toMillis() + "ms to allow UI sync.");
            Thread.sleep(duration.toMillis());
        } catch (InterruptedException e) {
            logError("Wait interrupted", e);
            Thread.currentThread().interrupt();
        }
    }
    /**
     * 🔥 EXPERT UPDATE: Synchronization for Autoloaded Fields.
     * Waits until a specific input field's 'value' attribute is no longer empty.
     * Use this when selecting one item triggers an auto-fill in another field.
     * * @param element     The field being auto-populated (e.g., Barcode).
     * @param elementName Descriptive name for logging.
     */
    protected void waitForElementToPopulate(WebElement element, String elementName) {
        retryOperation(() -> {
            logInfo("Waiting for " + elementName + " to be auto-populated...");
            // This waits specifically for the 'value' attribute to contain text
            return wait.until(d -> {
                String val = element.getAttribute("value");
                return val != null && !val.trim().isEmpty();
            });
        }, "Timed out waiting for " + elementName + " to auto-populate.");
    }
    protected String extractRequestId(String toastText) {
        String[] parts = toastText.split("RequestId:");
        return (parts.length > 1) ? parts[1].trim() : "NOT_FOUND";
    }
    /**
     * Checks if an element is visible within a specific timeout.
     * Returns false if the element is not found or not visible.
     */
    protected boolean isElementDisplayed(WebElement element, int timeoutInSeconds) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutInSeconds));
            wait.until(ExpectedConditions.visibilityOf(element));
            return element.isDisplayed();
        } catch (Exception e) {
            // Log that the element wasn't found (optional)
            return false;
        }
    }
    /**
     * Executes custom JavaScript on the current page.
     * @param script The JS code to execute (e.g., "arguments[0].scrollIntoView();")
     * @param elements Optional WebElements to pass into the script as arguments
     * @return The result of the execution (can be Null, Long, String, etc.)
     */
    protected Object executeJavaScript(String script, Object... elements) {
        try {
            org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) driver;
            return js.executeScript(script, elements);
        } catch (Exception e) {
            logError("Failed to execute JavaScript: " + script, e);
            return null;
        }
    }
    
    // Common data classes
    public static class AssetDBData {
        public final double grossBlock;
        public final double depreciation;
        public AssetDBData(double grossBlock, double depreciation) {
            this.grossBlock = grossBlock;
            this.depreciation = depreciation;
        }
    }

    public static class ApprovalResult {
        public final String assetCode;
        public final double uiGrossBlock;
        public ApprovalResult(String assetCode, double uiGrossBlock) {
            this.assetCode = assetCode;
            this.uiGrossBlock = uiGrossBlock;
        }
    }

    // ... (rest of your existing data classes)
}