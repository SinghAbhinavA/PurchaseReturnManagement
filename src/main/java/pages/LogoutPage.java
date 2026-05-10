package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.testng.Assert;
import abstractomponent.AbstractComponent;

public class LogoutPage extends AbstractComponent {
    @FindBy(xpath = "//p[@class='mb-0 font-weight-bold font-12 text-ellipse-name']")
    private WebElement profileMenu;

    @FindBy(linkText = "Logout")
    private WebElement logoutLink;

    public LogoutPage(WebDriver driver) {
        super(driver);
    }

    public void logout() {
        try {
            // Click on profile menu
            safeClick(profileMenu, "Profile Menu");
            waitForElementToBeVisible(profileMenu, "Profile Menu");
            
            // Click on logout link
            safeClick(logoutLink, "Logout Link");
            
           
            
        } catch (Exception e) {
            Assert.fail("Logout failed: " + e.getMessage());
        }
    }

  
}