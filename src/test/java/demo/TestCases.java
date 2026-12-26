package demo;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import demo.wrappers.Wrappers;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;

public class TestCases {
    ChromeDriver driver;

    private static final String BASE_URL = "https://www.scrapethissite.com/pages/";

    private void writeJsonFile(String filePath, Object data) throws IOException {
        File file = new File(filePath);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }
        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);
        mapper.writeValue(file, data);
    }

    @Test
    public void testCase01() throws IOException {
        System.out.println("Start Test case: testCase01");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.get(BASE_URL);

        // Click on "Hockey Teams: Forms, Searching and Pagination"
        WebElement hockeyLink = wait.until(ExpectedConditions.elementToBeClickable(
                By.linkText("Hockey Teams: Forms, Searching and Pagination")
        ));
        hockeyLink.click();

        ArrayList<HashMap<String, Object>> hockeyData = new ArrayList<>();

        // Iterate through 4 pages
        for (int page = 1; page <= 4; page++) {
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("table.table tr.team")));

            List<WebElement> rows = driver.findElements(By.cssSelector("table.table tr.team"));
            for (WebElement row : rows) {
                String teamName = row.findElement(By.cssSelector("td.name")).getText().trim();
                String year = row.findElement(By.cssSelector("td.year")).getText().trim();
                String winPctText = row.findElement(By.cssSelector("td.pct")).getText().trim();

                if (winPctText.isEmpty()) {
                    continue;
                }

                double winPct = Double.parseDouble(winPctText);
                if (winPct < 0.40) {
                    HashMap<String, Object> record = new HashMap<>();
                    record.put("Epoch Time of Scrape", Instant.now().getEpochSecond());
                    record.put("Team Name", teamName);
                    record.put("Year", year);
                    record.put("Win %", winPct);
                    hockeyData.add(record);
                }
            }

            // Navigate to the next page (pages 2, 3, 4)
            if (page < 4) {
                int nextPage = page + 1;
                WebElement nextPageLink = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//ul[contains(@class,'pagination')]//a[normalize-space()='" + nextPage + "']")
                ));
                nextPageLink.click();
            }
        }

        String outputPath = "output/hockey-team-data.json";
        writeJsonFile(outputPath, hockeyData);

        File outputFile = new File(outputPath);
        Assert.assertTrue(outputFile.exists(), "hockey-team-data.json was not created.");
        Assert.assertTrue(outputFile.length() > 0, "hockey-team-data.json is empty.");
        System.out.println("Saved " + hockeyData.size() + " hockey records to " + outputPath);
        System.out.println("End Test case: testCase01");
    }

    @Test
    public void testCase02() throws IOException {
        System.out.println("Start Test case: testCase02");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.get(BASE_URL);

        // Click on "Oscar Winning Films"
        WebElement oscarLink = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(text(),'Oscar Winning Films')]")
        ));
        oscarLink.click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("a.year-link")));
        List<WebElement> yearElements = driver.findElements(By.cssSelector("a.year-link"));

        // Collect year strings first to avoid stale element references while looping
        List<String> years = new ArrayList<>();
        for (WebElement el : yearElements) {
            years.add(el.getText().trim());
        }

        ArrayList<HashMap<String, Object>> oscarData = new ArrayList<>();

        for (String year : years) {
            WebElement yearLink = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//a[contains(@class,'year-link') and normalize-space()='" + year + "']")
            ));
            yearLink.click();

            // Wait until the table rows for this year finish loading via AJAX
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("table.table tbody#table-body tr.film")));

            List<WebElement> filmRows = driver.findElements(By.cssSelector("table.table tbody#table-body tr.film"));
            int limit = Math.min(5, filmRows.size());

            for (int i = 0; i < limit; i++) {
                WebElement row = filmRows.get(i);
                String title = row.findElement(By.cssSelector("td.film-title")).getText().trim();
                String nominations = row.findElement(By.cssSelector("td.film-nominations")).getText().trim();
                String awards = row.findElement(By.cssSelector("td.film-awards")).getText().trim();

                // Best Picture winner is marked with a flag icon inside td.film-best-picture
                boolean isWinner = !row.findElements(By.cssSelector("td.film-best-picture i.glyphicon-flag")).isEmpty();

                HashMap<String, Object> record = new HashMap<>();
                record.put("Epoch Time of Scrape", Instant.now().getEpochSecond());
                record.put("Year", year);
                record.put("Title", title);
                record.put("Nomination", nominations);
                record.put("Awards", awards);
                record.put("isWinner", isWinner);
                oscarData.add(record);
            }
        }

        String outputPath = "output/oscar-winner-data.json";
        writeJsonFile(outputPath, oscarData);

        File outputFile = new File(outputPath);
        Assert.assertTrue(outputFile.exists(), "oscar-winner-data.json was not created.");
        Assert.assertTrue(outputFile.length() > 0, "oscar-winner-data.json is empty.");
        System.out.println("Saved " + oscarData.size() + " oscar records to " + outputPath);
        System.out.println("End Test case: testCase02");
    }

    /*
     * Do not change the provided methods unless necessary, they will help in automation and assessment
     */
    @BeforeTest
    public void startBrowser() {
        System.setProperty("java.util.logging.config.file", "logging.properties");

        // NOT NEEDED FOR SELENIUM MANAGER
        // WebDriverManager.chromedriver().timeout(30).setup();

        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();

        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");

        System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log");

        driver = new ChromeDriver(options);

        driver.manage().window().maximize();
    }

    @AfterTest
    public void endTest() {
        driver.close();
        driver.quit();
    }
}