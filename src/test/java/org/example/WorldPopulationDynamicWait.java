
package org.example;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import io.github.bonigarcia.wdm.WebDriverManager;

public class WorldPopulationDynamicWait {

    public static void main(String[] args) throws InterruptedException {

        WebDriverManager.chromedriver().setup();
        WebDriver driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.get("https://www.worldometers.info/world-population/");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        // --- Main population (always loaded) ---
        By currentPopulation = By.xpath("//span[@rel='current_population']");

        // --- Delayed sections ---
        By birthsToday = By.xpath("//span[@rel='births_today']");
        By deathsToday = By.xpath("//span[@rel='dth1s_today']");
        By growthToday = By.xpath("//span[@rel='absolute_growth']");
        By birthsThisYear = By.xpath("//span[@rel='births_this_year']");
        By deathsThisYear = By.xpath("//span[@rel='dth1s_this_year']");
        By growthThisYear = By.xpath("//span[@rel='absolute_growth_year']");

        // Wait until at least the main population counter is visible
        wait.until(ExpectedConditions.presenceOfElementLocated(currentPopulation));

        // Wait also for one of the “Today” counters to appear
        wait.until(ExpectedConditions.presenceOfElementLocated(birthsToday));

        long start = System.currentTimeMillis();
        long runTime = 20000; // 20 seconds

        while (System.currentTimeMillis() - start < runTime) {
            System.out.println("\n==============================");
            System.out.println("🌍 Current World Population: " + getLiveText(driver, currentPopulation));
            System.out.println("\n📅 Today:");
            System.out.println("   Births: " + getLiveText(driver, birthsToday));
            System.out.println("   Deaths: " + getLiveText(driver, deathsToday));
            System.out.println("   Growth: " + getLiveText(driver, growthToday));
            System.out.println("\n📆 This Year:");
            System.out.println("   Births: " + getLiveText(driver, birthsThisYear));
            System.out.println("   Deaths: " + getLiveText(driver, deathsThisYear));
            System.out.println("   Growth: " + getLiveText(driver, growthThisYear));
            System.out.println("==============================");

            Thread.sleep(2000);
        }

        driver.quit();
    }

    // Helper: JSExecutor gets the visible live text even when DOM is updating
    private static String getLiveText(WebDriver driver, By locator) {
        for (int i = 0; i < 3; i++) {
            try {
                WebElement el = driver.findElement(locator);
                JavascriptExecutor js = (JavascriptExecutor) driver;
                String text = (String) js.executeScript("return arguments[0].innerText;", el);
                if (text != null && !text.trim().isEmpty()) return text.trim();
            } catch (StaleElementReferenceException e) {
                System.out.println(" Stale element, retrying...");
            } catch (NoSuchElementException e) {
                try { Thread.sleep(500); } catch (InterruptedException ignored) {}
            }
        }
        return "N/A";
    }
}