package resources;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class ExtentReporterNG {
	
	 //Extent Reports
    public static ExtentReports getReportObject() {
    	String path=System.getProperty("user.dir")+"//reports//index.html"; //"user.dir")+"//reports//"+ testCaseName +".png"
    	ExtentSparkReporter reporter =new ExtentSparkReporter(path);
    	reporter.config().setReportName("Asset MAnagement");
    	reporter.config().setDocumentTitle("Test Results");
    	
    	ExtentReports extent=new ExtentReports();
    	extent.attachReporter(reporter);
    	extent.setSystemInfo("Tester", "Abhinav Anand");
    	return extent;
    }

}
