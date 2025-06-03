import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Proxy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

public class Driver {
    public static WebDriver createDriver(boolean headless, Proxy proxy){
        WebDriverManager.firefoxdriver().setup();

        //Un monton de opciones para que twitter no se de cuenta de que es un bot
        FirefoxOptions options = new FirefoxOptions();
        if (headless) options.addArguments("--headless");
        options.setProxy(proxy);
        options.setCapability("moz:webdriverClick", false);
        options.addPreference("dom.webdriver.enabled", false);
        options.addPreference("useAutomationExtension", false);
        options.addPreference("general.useragent.override", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) Firefox/114.0");

        WebDriver driver = new FirefoxDriver(options);

        ((JavascriptExecutor) driver).executeScript(
                "Object.defineProperty(navigator, 'webdriver', {get: () => undefined})"
        );

        return driver;
    }
}
