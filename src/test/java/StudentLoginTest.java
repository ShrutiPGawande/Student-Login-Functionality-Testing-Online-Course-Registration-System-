import java.time.Duration;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;


public class StudentLoginTest {

    private WebDriver driver;
    private String baseUrl = "http://localhost/online-course-registration--master/admin/index.php";

    @BeforeEach
    public void setUp() throws InterruptedException {
        System.setProperty("webdriver.chrome.driver", "C:\\wamp64\\www\\Online course registartion Using PHP\\drivers\\chromedriver.exe");

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--no-sandbox");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        Thread.sleep(2000); // Initial setup sleep time
    }

    @Test
    public void testValidLogin() throws InterruptedException {
        driver.get(baseUrl);
        Thread.sleep(2000); // Sleep to visualize page load
        login("admin", "Test@123");
        Thread.sleep(2000); // Sleep to visualize result
        assertTrue(driver.getCurrentUrl().contains("change-password.php"), "Login should redirect to change-password page.");
    }

    @Test
    public void testSqlInjection() throws InterruptedException {
        driver.get(baseUrl);
        Thread.sleep(2000);
        login("admin' OR '1'='1", "Test@123");
        Thread.sleep(2000);
        assertTrue(driver.getCurrentUrl().contains("index.php"), "SQL injection should not allow access.");
    }


    @Test
    public void testInvalidUsername() throws InterruptedException {
        driver.get(baseUrl);
        Thread.sleep(2000);
        login("invalidUser", "Test@123");
        Thread.sleep(2000);
        assertTrue(driver.getCurrentUrl().contains("index.php"), "Invalid username should not allow access.");
    }

    @Test
    public void testInvalidPassword() throws InterruptedException {
        driver.get(baseUrl);
        Thread.sleep(2000);
        login("admin", "wrongPassword");
        Thread.sleep(2000);
        assertTrue(driver.getCurrentUrl().contains("index.php"), "Invalid password should not allow access.");
    }

    @Test
    public void testEmptyUsernamePassword() throws InterruptedException {
        driver.get(baseUrl);
        Thread.sleep(2000);
        login("", "");
        Thread.sleep(2000);
        assertTrue(driver.getCurrentUrl().contains("index.php"), "Empty username and password should not allow access.");
    }

    @Test
    public void testOnlyUsername() throws InterruptedException {
        driver.get(baseUrl);
        Thread.sleep(2000);
        login("admin", "");
        Thread.sleep(2000);
        assertTrue(driver.getCurrentUrl().contains("index.php"), "Only username should not allow access.");
    }

    @Test
    public void testOnlyPassword() throws InterruptedException {
        driver.get(baseUrl);
        Thread.sleep(2000);
        login("", "Test@123");
        Thread.sleep(2000);
        assertTrue(driver.getCurrentUrl().contains("index.php"), "Only password should not allow access.");
    }

    @Test
    public void testXssScript() throws InterruptedException {
        driver.get(baseUrl);
        Thread.sleep(2000);
        login("<script>alert('XSS')</script>", "Test@123");
        Thread.sleep(2000);
        assertTrue(driver.getCurrentUrl().contains("index.php"), "XSS script in username should not allow access.");
    }

    @Test
    public void testLongUsernamePassword() throws InterruptedException {
        driver.get(baseUrl);
        Thread.sleep(2000);
        String longString = "a".repeat(1000);
        login(longString, longString);
        Thread.sleep(2000);
        assertTrue(driver.getCurrentUrl().contains("index.php"), "Long username and password should not allow access.");
    }

    @Test
    public void testCaseSensitivity() throws InterruptedException {
        driver.get(baseUrl);
        Thread.sleep(2000);
        login("Admin", "test@123"); // Assuming 'admin' and 'Test@123' are case-sensitive
        Thread.sleep(2000);
        assertTrue(driver.getCurrentUrl().contains("index.php"), "Login should be case-sensitive.");
    }

    private void login(String username, String password) throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("body")));
        
        WebElement regnoField = driver.findElement(By.name("username"));
        WebElement passwordField = driver.findElement(By.name("password"));
        WebElement loginButton = driver.findElement(By.name("submit"));

        regnoField.sendKeys(username);
        Thread.sleep(1000); // Sleep to visualize input
        passwordField.sendKeys(password);
        Thread.sleep(1000); // Sleep to visualize input
        loginButton.click();
        Thread.sleep(2000); // Sleep to visualize button click
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
