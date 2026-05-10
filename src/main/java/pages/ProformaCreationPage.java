package pages;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NoSuchElementException;

import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.testng.Assert;
import abstractomponent.AbstractComponent;

public class ProformaCreationPage extends AbstractComponent {

    // Encapsulated WebElements (Private)
    @FindBy(xpath = "//span[normalize-space()='Purchase Return']")
    private WebElement purchaseReturnTab;
    
    @FindBy(xpath = "//span[normalize-space()='Trade']")
    private WebElement tradeTab;
    
    @FindBy(xpath = "//span[normalize-space()='Proforma']")
    private WebElement proformaTab;
    
    @FindBy(xpath = "//span[normalize-space()='Create']")
    private WebElement createProformaTab;
    
    @FindBy(id = "location")
    private WebElement locationInput;
    
    @FindBy(id = "product")
    private WebElement productInput;
    
    @FindBy(id = "batch")
    private WebElement batchInput;
    
    @FindBy(id = "returnQuantity")
    private WebElement returnQuantityInput;
    
    @FindBy(id = "add")
    private WebElement addButton;
    
    @FindBy(id = "proceed")
    private WebElement proceedButton;
    
    @FindBy(xpath = "//input[@type='checkbox']")
    private WebElement checkbox;
    
    @FindBy(xpath = "//button[normalize-space()='Verify']")
    private WebElement verifyButton;
    
    @FindBy(id = "preview")
    private WebElement previewButton;
    
    @FindBy(id = "submit")
    private WebElement submitButton;
    
    @FindBy(xpath = "//div[text()='Invoice']")
    private WebElement invoiceTab;
    
    @FindBy(xpath = "//div[text()='Return']")
    private WebElement returnTab;
    
    @FindBy(xpath = "//div[text()='Expiry Invoice']")
    private WebElement expiryInvoiceTab;

    // Public Constructor
    public ProformaCreationPage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    /**
     * Public Method: Initiates the process. 
     * Exposed to Test Classes.
     */
    
    {
    	
    }
    public void initiateProforma(String location) {
    	
        refreshPage();
        waitForElementToBeVisible(purchaseReturnTab, "Purchase Return Tab");
        navigateToProformaCreation();
        
        waitForElementToBeVisible(locationInput, "Location Input");
        selectFromAutocomplete(locationInput, location);
        
    }

  
	/**
     * Public Method: Adds a product/batch row.
     * Exposed to Test Classes.
     */
    public void addProductAndBatch(String product, String batch, String returnQuantity) {
        try {
            waitForElementToBeVisible(productInput, "Product Input");
            selectFromAutocomplete(productInput, product);
            
            waitForElementToBeVisible(batchInput, "Batch Input");
            selectFromAutocomplete(batchInput, batch);
            
            safeSendKeys(returnQuantityInput, returnQuantity, "Return Quantity Input");
            safeClick(addButton, "Add Button");
            logInfo("Successfully added Product: " + product + " | Batch: " + batch);
        } catch (Exception e) {
            String errorMsg = String.format("Failed to add row for Product: %s, Batch: %s", product, batch);
            logError(errorMsg, e);
           
            
        }
    }

    /**
     * Public Method: Finalizes the transaction.
     * Exposed to Test Classes.
     */
    public void processTabsInOrder() {
        safeClick(proceedButton, "Proceed Button");

        // Define all possible tabs
        Map<String, WebElement> tabs = new LinkedHashMap<>();
        tabs.put("Return", returnTab);
        tabs.put("Invoice", invoiceTab);
        tabs.put("Expiry Invoice", expiryInvoiceTab);

        boolean atLeastOneProcessed = false;

        for (Map.Entry<String, WebElement> entry : tabs.entrySet()) {
            String tabName = entry.getKey();
            WebElement currentTab = entry.getValue();

            try {
                // Check if tab is visible and enabled
                if (isElementDisplayed(currentTab, 3)) { 
                    logInfo("Processing Tab: " + tabName);
                    safeClick(currentTab, tabName + " Tab");
                    
                    // Perform actions inside the tab
                    completeVerificationProcess();
                    
                    atLeastOneProcessed = true;
                    logInfo("Successfully finished actions for: " + tabName);
                }
            } catch (Exception e) {
                logInfo(tabName + " tab not found or not required for this transaction. Moving on...");
            }
        }
        
        if (!atLeastOneProcessed) {
            Assert.fail("Test failed: None of the expected tabs (Return, Invoice, Expiry) were available.");
        }
    }
    public String submitProforma() {
    	 safeClick(submitButton, "Submit Button");

         waitForToast("Proforma generated successfully");
         return extractProformaId(getToastMessage("Proforma generated successfully"));
	}

  
    private void navigateToProformaCreation() {
        // 1. Wait for any overlays (like the success toast) to vanish
       

        // 2. Handle the "Purchase Return" menu
        // If clicking it collapses it, we need to ensure it's expanded.
        waitForElementToBeVisible(purchaseReturnTab, "Purchase Return Tab");
        safeClick(purchaseReturnTab, "Purchase Return Tab");

        // 3. Wait specifically for the Sub-menus to appear
        waitForElementToBeVisible(tradeTab, "Trade Tab");
        safeClick(tradeTab, "Trade Tab");

        waitForElementToBeVisible(proformaTab, "Proforma Tab");
        safeClick(proformaTab, "Proforma Tab");

        // 4. The failing element: Adding a scroll-to-view often helps with 'clickable' errors
        waitForElementToBeVisible(createProformaTab, "Create Proforma Tab");
        
        // Optional: If safeClick still fails, try a Javascript click here as a fallback
        try {
            safeClick(createProformaTab, "Create Proforma Tab");
        } catch (Exception e) {
            logInfo("Normal click failed on Create Tab, attempting JS Click");
            executeJavaScript("arguments[0].click();", createProformaTab);
        }
    }
    private void completeVerificationProcess() {
        // Wait for checkbox to be clickable for the CURRENT active tab
        waitForElementToBeVisible(checkbox, "Verification Checkbox");
        safeClick(checkbox, "Checkbox");
        
        waitForElementToBeVisible(verifyButton, "Verify Button");
        safeClick(verifyButton, "Verify Button");
        
        waitForElementToBeVisible(previewButton, "Preview Button");
        safeClick(previewButton, "Preview Button");
        
        // Optional: Add a small wait here if the UI needs time to refresh 
        // before the next tab becomes clickable.
    }
    private String extractProformaId(String toastText) {
        String[] parts = toastText.split("Proforma ids :");
        return (parts.length > 1) ? parts[1].trim() : "NOT_FOUND";
    }
}
