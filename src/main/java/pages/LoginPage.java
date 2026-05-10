package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import abstractomponent.AbstractComponent;

public class LoginPage extends AbstractComponent {

    @FindBy(id = "name")
    private WebElement usernameField;
    
    @FindBy(id = "password-input")
    private WebElement passwordField;
    
    @FindBy(id = "company")
    private WebElement companyDropdown;
    
    @FindBy(id = "loginSubmit")
    private WebElement loginButton;
    
    @FindBy(xpath = "//span[@id='credential.errors']")
    private WebElement errorMessage;
    
    @FindBy (id = "purchaseReturn")
	private WebElement purchaseReturnMenu;
    
    
	
	@FindBy (xpath = "//span[normalize-space()='Purchase Return']")
	private WebElement purchaseReturnTab;

    public LoginPage(WebDriver driver) {
        super(driver);  // This initializes the parent AbstractComponent
    }

    public void login(String username, String password) throws InterruptedException {
        // Using safeSendKeys from AbstractComponent
        safeSendKeys(usernameField, username, "Username Field");
        safeSendKeys(passwordField, password, "Password Field");
        
        // Using safeClick from AbstractComponent
        safeClick(companyDropdown, "Company Dropdown");
        new Select(companyDropdown).selectByIndex(1);

        // Capture current window handle before login
        String originalHandle = driver.getWindowHandle();

        safeClick(loginButton, "Login Button");

        // If your flow requires clicking a module/menu in the landing page of original window, keep it,
        // but typically the dashboard opens in a new window. We'll switch context accordingly.
         safeClick(purchaseReturnMenu, "Purchase Return");

        // Wait for a new window and switch to it
        try {
            wait.until(driver -> driver.getWindowHandles().size() > 1);
            for (String handle : driver.getWindowHandles()) {
                if (!handle.equals(originalHandle)) {
                    driver.switchTo().window(handle);
                }
            }
        } catch (Exception e) {
            // If no new window opened, remain on current window
        }

        // If the app uses iframes after login, switch to the appropriate frame here.
        // Example:
        // By frameLocator = By.id("appFrame");
        // try { WebElement frame = wait.until(ExpectedConditions.presenceOfElementLocated(frameLocator));
        //       driver.switchTo().frame(frame); } catch (Exception ignored) {}

        // Define a robust locator for the dashboard menu label
        By purchaseReturnLabel = By.xpath("//span[contains(concat(' ', normalize-space(@class), ' '), ' ps-menu-label ') and normalize-space(.)='Purchase Return']");

        // Wait for either dashboard or error message
        try {
            wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(purchaseReturnLabel),
                ExpectedConditions.visibilityOf(errorMessage)
            ));
        } catch (Exception e) {
            Assert.fail("Neither dashboard nor error message appeared after login attempt: " + e.getMessage());
        }

        if (isElementDisplayed(waitForElementToBeVisible(purchaseReturnLabel, "Purchase Return Label"))) {
            System.out.println("Login successful!");
        } else if (isElementDisplayed(errorMessage)) {
            String error = getErrorMessage();
            Assert.fail("Login failed: " + error);
        } else {
            Assert.fail("No feedback received after login attempt.");
        }
    }

    public String getErrorMessage() {
        waitForElementToBeVisible(errorMessage, "Error Message");
        return safeGetText(errorMessage, "Error Message");
    }

    private boolean isElementDisplayed(WebElement element) {
        try {
            waitForElementToBeVisible(element, "Element");
            return element.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}