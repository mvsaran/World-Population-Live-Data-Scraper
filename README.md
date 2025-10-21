# 🌍 World Population Live Data Scraper

[![Selenium](https://img.shields.io/badge/Selenium-43B02A?style=for-the-badge&logo=selenium&logoColor=white)](https://www.selenium.dev/)
[![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.java.com/)
[![WebDriver](https://img.shields.io/badge/WebDriverManager-00ADD8?style=for-the-badge&logo=googlechrome&logoColor=white)](https://github.com/bonigarcia/webdrivermanager)

A real-time Selenium-based web scraper that monitors **live world population statistics** from [Worldometers](https://www.worldometers.info/world-population/), capturing dynamic data updates every 2 seconds.

---

## ✨ Features

- 🔄 **Real-time Data Capture** - Monitors population counters that update continuously
- ⚡ **Dynamic Element Handling** - Robust error handling for changing DOM elements
- 🛡️ **Stale Element Recovery** - Automatic retry mechanism for DOM mutations
- ⏱️ **Smart Waits** - Explicit waits for delayed-loaded content
- 📊 **Comprehensive Stats** - Tracks births, deaths, and population growth

---

## 📋 Prerequisites

Before running this project, ensure you have:

- **Java 8+** installed
- **Maven** or **Gradle** for dependency management
- **Chrome Browser** (latest version recommended)
- Internet connection for WebDriverManager to download ChromeDriver

---

## 🔧 Dependencies

Add these dependencies to your `pom.xml`:

```xml
<dependencies>
    <!-- Selenium WebDriver -->
    <dependency>
        <groupId>org.seleniumhq.selenium</groupId>
        <artifactId>selenium-java</artifactId>
        <version>4.15.0</version>
    </dependency>
    
    <!-- WebDriver Manager -->
    <dependency>
        <groupId>io.github.bonigarcia</groupId>
        <artifactId>webdrivermanager</artifactId>
        <version>5.6.2</version>
    </dependency>
</dependencies>
```

---

## 🚀 Quick Start

1. **Clone the repository**
   ```bash
   git clone <your-repo-url>
   cd world-population-scraper
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn exec:java -Dexec.mainClass="org.example.WorldPopulationDynamicWait"
   ```

4. **Sit back and watch** the live population data stream in your console! 🎉

---

## 📊 Sample Output

```
==============================
🌍 Current World Population: 8,091,234,567

📅 Today:
   Births: 145,678
   Deaths: 67,234
   Growth: 78,444

📆 This Year:
   Births: 52,345,123
   Deaths: 23,456,789
   Growth: 28,888,334
==============================
```

---

## 🎯 How Dynamic Elements Are Handled

This project employs **advanced Selenium techniques** to handle the constantly changing DOM elements on the Worldometers website:

### 1. **Explicit Waits (WebDriverWait)**
```java
WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
wait.until(ExpectedConditions.presenceOfElementLocated(currentPopulation));
```
- ✅ Waits up to 30 seconds for elements to appear in the DOM
- ✅ Ensures delayed-loaded sections (like "Today" stats) are available before scraping

### 2. **JavaScript Executor for Text Extraction**
```java
JavascriptExecutor js = (JavascriptExecutor) driver;
String text = (String) js.executeScript("return arguments[0].innerText;", el);
```
- ✅ **Why?** Standard `.getText()` can fail when DOM is rapidly updating
- ✅ JavaScript directly accesses the element's text content, bypassing Selenium's state checks
- ✅ More reliable for counters that update every millisecond

### 3. **StaleElementReferenceException Handling**
```java
for (int i = 0; i < 3; i++) {
    try {
        WebElement el = driver.findElement(locator);
        // ... get text
    } catch (StaleElementReferenceException e) {
        System.out.println(" Stale element, retrying...");
    }
}
```
- ✅ **The Problem**: Elements become "stale" when the DOM updates between finding and interacting with them
- ✅ **The Solution**: Retry up to 3 times, re-locating the element each time
- ✅ Handles population counters that refresh multiple times per second

### 4. **NoSuchElementException Recovery**
```java
catch (NoSuchElementException e) {
    try { Thread.sleep(500); } catch (InterruptedException ignored) {}
}
```
- ✅ Waits 500ms if element temporarily disappears during DOM updates
- ✅ Gives the page time to re-render before retrying

### 5. **Graceful Fallback**
```java
if (text != null && !text.trim().isEmpty()) return text.trim();
// ...
return "N/A";
```
- ✅ Returns `"N/A"` instead of crashing if element can't be read after 3 attempts
- ✅ Keeps the scraper running even if individual counters fail

---

## 🔍 Code Architecture

```
WorldPopulationDynamicWait
│
├── main()
│   ├── WebDriver Setup (WebDriverManager)
│   ├── Navigate to Worldometers
│   ├── Define Locators (XPath)
│   ├── Wait for Initial Elements
│   └── 20-Second Polling Loop
│       └── Calls getLiveText() for each stat
│
└── getLiveText()
    ├── Retry Loop (3 attempts)
    ├── JavaScript Executor for Text
    ├── Handle StaleElementReferenceException
    ├── Handle NoSuchElementException
    └── Return Text or "N/A"
```

---

## ⚙️ Configuration

| Parameter | Value | Purpose |
|-----------|-------|---------|
| `runTime` | 20000ms | How long to monitor (20 seconds) |
| `Thread.sleep(2000)` | 2000ms | Delay between data captures |
| `WebDriverWait` | 30s | Maximum wait for elements to load |
| `Retry Attempts` | 3 | Times to retry stale elements |

**💡 Tip**: Modify `runTime` in the code to run longer:
```java
long runTime = 60000; // Run for 1 minute
```

---

## 🐛 Troubleshooting

| Issue | Solution |
|-------|----------|
| `ChromeDriver not found` | WebDriverManager should auto-download. Check internet connection |
| `Timeout waiting for elements` | Increase `Duration.ofSeconds(30)` to `Duration.ofSeconds(60)` |
| `Many "Stale element" messages` | Normal! The site updates rapidly. Increase retry attempts if needed |
| `All values show "N/A"` | Website structure may have changed. Verify XPath locators |

---

## 📝 XPath Locators

The application uses these **relative XPath expressions**:

| Data Point | XPath |
|------------|-------|
| Current Population | `//span[@rel='current_population']` |
| Births Today | `//span[@rel='births_today']` |
| Deaths Today | `//span[@rel='dth1s_today']` |
| Growth Today | `//span[@rel='absolute_growth']` |
| Births This Year | `//span[@rel='births_this_year']` |
| Deaths This Year | `//span[@rel='dth1s_this_year']` |
| Growth This Year | `//span[@rel='absolute_growth_year']` |

---

## 🎓 Learning Outcomes

This project demonstrates:

- ✅ Handling **dynamic web content** that changes without page reloads
- ✅ Implementing **retry mechanisms** for flaky elements
- ✅ Using **JavaScript Executor** as an alternative to standard Selenium methods
- ✅ Applying **Explicit Waits** for modern web applications
- ✅ Building **resilient scrapers** that don't crash on errors

---


## Author

Saran Kumar

---

<div align="center">

**⭐ Star this repo if you found it helpful!**

Made with ❤️ using Selenium & Java

</div>
