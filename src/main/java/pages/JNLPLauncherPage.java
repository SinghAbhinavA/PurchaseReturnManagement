package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.sikuli.script.*;

import abstractomponent.AbstractComponent;

import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.io.File;

public class JNLPLauncherPage extends AbstractComponent {
    private Screen screen;
    WebDriver driver;
    WebDriverWait wait;
    Actions actions;


    public JNLPLauncherPage(WebDriver driver, Screen screen) {
    	super(driver);
        this.screen = screen;
    }

    public void launchJNLPApp(String jnlpPath) throws Exception {
        File file = new File(jnlpPath);
        if (!file.exists()) throw new RuntimeException("File not found: " + jnlpPath);
        new ProcessBuilder("javaws", jnlpPath).start();
        Thread.sleep(3000);
        screen.wait(new Pattern("/home/developer/JNLP.sikuli/Later.png"), 20).click();
        screen.wait(new Pattern("/home/developer/JNLP.sikuli/Checkbox.png"), 20).click();
        screen.wait(new Pattern("/home/developer/JNLP.sikuli/Run.png"), 20).click();
    }

    public String fetchURLFromBrowser() throws Exception {
    	  try {
              Pattern browserTop = new Pattern("/home/developer/JNLP.sikuli/BrowserTop.png").similar(0.8);
              screen.wait(browserTop, 10);
              screen.click(browserTop);
              System.out.println("Web Browser Opened in New Tab");
          } catch (FindFailed e) {
              System.out.println(" BrowserTop.png not found");
          }
        

          // STEP 6: Use keyboard to copy the browser URL
          System.out.println("Wail Copying URL from address bar");
          screen.keyDown(Key.CTRL);
          screen.type("l");
          screen.keyUp(Key.CTRL);
          Thread.sleep(500);

          screen.keyDown(Key.CTRL);
          screen.type("c");
          screen.keyUp(Key.CTRL);
          Thread.sleep(1000);
        return Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor).toString();
    }
}
