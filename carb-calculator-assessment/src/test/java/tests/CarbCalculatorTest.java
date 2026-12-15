package tests;

import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoAlertPresentException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class CarbCalculatorTest {

    private static final String URL = "https://www.calculator.net/carbohydrate-calculator.html";

    // Locators: check these in the browser's developer tools before the first run.
    private final By age = By.name("cage");
    private final By feet = By.name("cheightfeet");
    private final By inches = By.name("cheightinch");
    private final By pounds = By.name("cpound");
    private final By activity = By.name("cactivity");
    private final By calculateButton = By.cssSelector("input[type='submit'][value='Calculate']");
    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeMethod
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
            if (System.getenv("CI") != null) {
    // On a build server there is no screen, so run Chrome without a window
        options.addArguments("--headless=new", "--no-sandbox", "--window-size=1366,900");
}
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get(URL);
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    // ---------- helpers ----------

    private void type(By locator, String value) {
        WebElement field = driver.findElement(locator);
        field.clear();
        field.sendKeys(value);
    }

    private void selectGender(String gender) {
        String value = gender.equalsIgnoreCase("female") ? "f" : "m";
        WebElement radio = driver.findElement(By.cssSelector("input[name='csex'][value='" + value + "']"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", radio);
    }

    private void selectActivity(String levelPrefix) {
        Select dropdown = new Select(driver.findElement(activity));
        for (WebElement option : dropdown.getOptions()) {
            if (option.getText().trim().startsWith(levelPrefix)) {
                dropdown.selectByVisibleText(option.getText());
                return;
            }
        }
        Assert.fail("Activity level not found: " + levelPrefix);
    }

    private void fillProfile(String ageValue, String gender, String ft, String in, String lb, String level) {
        type(age, ageValue);
        selectGender(gender);
        type(feet, ft);
        type(inches, in);
        type(pounds, lb);
        selectActivity(level);
    }

    private void calculate() {
        driver.findElement(calculateButton).click();
        try {
            driver.switchTo().alert().accept(); // the page may show a validation alert
        } catch (NoAlertPresentException ignored) {
            // no alert: continue
        }
    }

    private By goalCell(String goal, int column) {
        return By.xpath("//*[self::td or self::th][normalize-space(translate(., '\u00A0', ' '))='" + goal
        + "']/following-sibling::td[" + column + "]");
    }

    private boolean resultsShown() {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(4))
                    .until(ExpectedConditions.visibilityOfElementLocated(goalCell("Weight Maintenance", 1)));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private int firstNumber(String text) {
        Matcher m = Pattern.compile("[\\d,]+").matcher(text);
        Assert.assertTrue(m.find(), "No number found in: " + text);
        return Integer.parseInt(m.group().replace(",", ""));
    }

    private int goalCalories(String goal) {
        return firstNumber(driver.findElement(goalCell(goal, 1)).getText());
    }

    // ---------- TC-01: standard profile ----------

    @Test
    public void standardProfileMatchesSampleResult() {
        fillProfile("25", "female", "5", "10", "160", "Light");
        calculate();
        Assert.assertTrue(resultsShown(), "Results table was not displayed");
        Assert.assertEquals(goalCalories("Weight Maintenance"), 2133, "Maintenance calories");
        int carbs40 = firstNumber(driver.findElement(goalCell("Weight Maintenance", 2)).getText());
        Assert.assertEquals(carbs40, 227, "Carbs at 40%");
    }

    // ---------- TC-06, TC-07, TC-08: age outside 18-80 ----------

    @DataProvider(name = "invalidAges")
    public Object[][] invalidAges() {
        return new Object[][] { { "17" }, { "81" }, { "" } };
    }

    @Test(dataProvider = "invalidAges")
    public void ageOutsideRangeShowsNoResults(String invalidAge) {
        fillProfile(invalidAge, "female", "5", "10", "160", "Light");
        calculate();
        Assert.assertFalse(resultsShown(), "Results should not be shown for age '" + invalidAge + "'");
    }

    // ---------- TC-22: goal calories offset from maintenance ----------

    @Test
    public void goalCaloriesAreOffsetFromMaintenance() {
        fillProfile("25", "female", "5", "10", "160", "Light");
        calculate();
        Assert.assertTrue(resultsShown(), "Results table was not displayed");
        int maintenance = goalCalories("Weight Maintenance");
        Assert.assertEquals(goalCalories("Lose 1 lb/week"), maintenance - 500, "Lose 1 lb/week");
        Assert.assertEquals(goalCalories("Lose 2 lb/week"), maintenance - 1000, "Lose 2 lb/week");
        Assert.assertEquals(goalCalories("Gain 1 lb/week"), maintenance + 500, "Gain 1 lb/week");
        Assert.assertEquals(goalCalories("Gain 2 lb/week"), maintenance + 1000, "Gain 2 lb/week");
    }
}
