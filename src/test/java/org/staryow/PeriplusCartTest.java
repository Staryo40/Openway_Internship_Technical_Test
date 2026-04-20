package org.staryow;

import io.github.cdimascio.dotenv.Dotenv;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import java.time.Duration;

public class PeriplusCartTest {
    private WebDriver driver;
    private WebDriverWait wait;
    private Dotenv dotenv;

    @BeforeMethod
    public void setup() {
        dotenv = Dotenv.load();

        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @Test
    public void testShoppingChain() {
        // Login
        String email = dotenv.get("PERIPLUS_EMAIL");
        String password = dotenv.get("PERIPLUS_PASSWORD");
        driver.get("https://www.periplus.com/index.php?route=account/login");
        driver.findElement(By.name("email")).sendKeys(email);
        driver.findElement(By.name("password")).sendKeys(password);
        driver.findElement(By.id("button-login")).click();

        // Find product
        WebElement searchBar = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("filter_name")));
        searchBar.sendKeys("A Dictionary of Computer Science");
        searchBar.sendKeys(Keys.ENTER);

        // Go to product detail
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.className("preloader")));
        WebElement firstResultTitle = wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(".product-contents h3 a")));
        firstResultTitle.click();

        // -- Initial Badge Check
        WebElement cartBadge = driver.findElement(By.id("cart_total"));
        String initialCount = cartBadge.getText().trim();
        System.out.println("Log: Initial cart count: " + initialCount);

        // Add to cart
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.invisibilityOfElementLocated(By.className("preloader")));
        } catch (Exception e) {
            System.out.println("Log: Preloader didn't appear or already gone.");
        }
        WebElement addToCartBtn = wait.until(ExpectedConditions.elementToBeClickable(By.className("btn-add-to-cart")));
        addToCartBtn.click();

        // -- After Badge Check
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.id("cart_total"), "1"));
        String updatedCount = driver.findElement(By.id("cart_total")).getText().trim();
        Assert.assertEquals(updatedCount, "1", "Assertion Failed: Cart badge did not update to 1!");
        System.out.println("Verification Successful: Cart badge updated from " + initialCount + " to " + updatedCount);

        // Handle Success Modal
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            WebElement closeModalBtn = shortWait.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector(".btn-modal-close")
            ));
            closeModalBtn.click();
            System.out.println("Log: Success modal closed manually.");
        } catch (TimeoutException | NoSuchElementException | ElementClickInterceptedException e) {
            System.out.println("Log: Success modal not found or already dismissed. Proceeding to Cart.");
        }

        // Navigating to cart
        driver.get("https://www.periplus.com/index.php?route=checkout/cart");

        // Final check
        WebElement productLink = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".product-name a")
        ));
        String actualTitle = productLink.getText();
        String expectedTitle = "Dictionary of Computer Science";

        Assert.assertTrue(actualTitle.toLowerCase().contains(expectedTitle.toLowerCase()),
                "CRITICAL FAILURE: Expected product name '" + expectedTitle + "' but found '" + actualTitle + "'");

        System.out.println("=================================================");
        System.out.println("FINAL VERIFICATION SUCCESSFUL");
        System.out.println("Item in Cart: " + actualTitle);
        System.out.println("=================================================");
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
