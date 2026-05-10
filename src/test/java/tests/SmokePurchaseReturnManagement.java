package tests;

import testcomponent.Listeners;
import org.testng.annotations.Test;
import org.testng.annotations.BeforeClass;
import java.io.IOException;
import java.util.*;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import pages.JNLPLauncherPage;
import pages.LoginPage;
import pages.ProformaCreationPage;
import testcomponent.BaseTest;

public class SmokePurchaseReturnManagement extends BaseTest {
    private LoginPage loginPage;
    private JNLPLauncherPage jnlpLauncherPage;
    private ProformaCreationPage proformaCreationPage;
    
    private static List<String> requestIds = new ArrayList<>();

    @BeforeClass
    public void setUp() throws Exception {
         initializeDriver();
         jnlpLauncherPage = new JNLPLauncherPage(driver, screen);
         loginPage = new LoginPage(driver);
         proformaCreationPage = new ProformaCreationPage(driver);
         loginAsChecker(jnlpLauncherPage, loginPage);
    }

    @Test(priority = 1, dataProvider = "returnData")
    public void testProformaCreation(HashMap<String, Object> input) throws Exception {
        
        // 1. Select Location (Top level)
        String location = (String) input.get("location");
        proformaCreationPage.initiateProforma(location);
        
        // 2. Extract the list of products
        List<Map<String, Object>> products = (List<Map<String, Object>>) input.get("products");

        for (Map<String, Object> productObj : products) {
            // UPDATED: Handling both "product" and "productId" keys from your JSON
            String productID = productObj.containsKey("product") ? 
                               (String) productObj.get("product") : 
                               (String) productObj.get("productId");
            
            // 3. Extract the list of batches for this product
            List<Map<String, String>> batches = (List<Map<String, String>>) productObj.get("batches");

            for (Map<String, String> batchObj : batches) {
                // UPDATED: Handling both "batch" and "batchName" keys from your JSON
                String batchName = batchObj.containsKey("batch") ? 
                                   batchObj.get("batch") : 
                                   batchObj.get("batchName");
                
                String quantity = batchObj.get("returnQuantity");

                // Add row to grid
                proformaCreationPage.addProductAndBatch(productID, batchName, quantity);
            }
        }
        proformaCreationPage.processTabsInOrder();
        // 4. Submit the entire batch
        String requestId = proformaCreationPage.submitProforma();
        
        Assert.assertNotNull(requestId, "Proforma Request ID should not be null");
        requestIds.add(requestId);
        Listeners.logToExtent("Proforma created successfully for " + location + " with ID: " + requestId);
    }

 // In your test class
    @DataProvider(name = "returnData")
    public Object[][] assetData() throws IOException {
        // Change the variable type to match the utility method's return type
        List<HashMap<String, String>> data = getJsonDataToHashMap("/home/developer/eclipse-workspace/PurchaseReturnManagement/src/test/java/data/Return.json");
        
        Object[][] arr = new Object[data.size()][1];
        for (int i = 0; i < data.size(); i++) {
            arr[i][0] = data.get(i);
        }
        return arr;
    }

}
