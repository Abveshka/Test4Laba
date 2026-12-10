import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import org.junit.Rule;
import org.junit.rules.TestWatcher;
import org.junit.runner.Description;


import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Date;

public class SeleniumTest {

    @Rule
    public TestWatcher screenshotWatcher = new TestWatcher() {
        @Override
        protected void succeeded(Description description) {
            takeScreenshot(description.getMethodName() + "_OK");
        }

        @Override
        protected void failed(Throwable e, Description description) {
            takeScreenshot(description.getMethodName() + "_FAILED");
        }

        @Override
        protected void finished(Description description) {
            if (driver != null) {
                driver.quit();
            }
        }
    };

    private void takeScreenshot(String name) {
        if (driver == null) return;
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path dir = Paths.get("screenshots");
            Files.createDirectories(dir);
            String time = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            Path dest = dir.resolve(name + "_" + time + ".png");
            Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Скриншот сохранён: " + dest.toAbsolutePath());
        } catch (Exception ex) {
            System.out.println("Не удалось сделать скриншот: " + ex.getMessage());
        }
    }

    WebDriver driver;
    final String URL = "https://old.vyatsu.ru";

    @Before
    public void setUp() {
        org.openqa.selenium.chrome.ChromeOptions options = new org.openqa.selenium.chrome.ChromeOptions();
        options.addArguments("--disable-blink-features=AutomationControlled");
        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
    }

    @Test
    public void titleTest(){
        driver.get(URL);
        Assert.assertEquals(driver.getTitle(), "Официальный сайт ВятГУ");
    }

    @Test
    public void elemTest() {
        driver.get(URL);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        WebElement firstLi = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[@id=\"jsddm\"]/li[1]"))
        );

        Actions action = new Actions(driver);
        action.moveToElement(firstLi).perform();

        WebElement targetMenuItem = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//*[@id=\"jsddm\"]/li[1]//ul/li//a[contains(text(), \"Образовательные стандарты\")]")
                )
        );
        targetMenuItem.click();

        wait.until(ExpectedConditions.titleContains("Образовательные стандарты"));
    }

    @Test
    public void searchTest() {
        driver.get(URL);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        WebElement searchInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.name("query"))
        );

        searchInput.sendKeys("отпуск");
        searchInput.submit();

        wait.until(ExpectedConditions.urlContains("query="));

        List<WebElement> results = wait.until(
                ExpectedConditions.presenceOfAllElementsLocatedBy(
                        By.cssSelector("div.column-center h4 a")
                )
        );

        Assert.assertFalse("Результаты поиска не должны быть пустыми", results.isEmpty());
    }

    @Test
    public void subscribeTest() {
        driver.get(URL);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        WebElement studentLink = wait.until(
                ExpectedConditions.elementToBeClickable(By.cssSelector("a[href='/studentu-1.html']"))
        );
        studentLink.click();

        WebElement emailInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("email-input"))
        );
        emailInput.click();
        emailInput.clear();
        emailInput.sendKeys("abarkova123@mail.ru");

        WebElement submitBtn = wait.until(
                ExpectedConditions.elementToBeClickable(By.cssSelector("form[action='/subscription/add'] input[type='submit']"))
        );
        submitBtn.click();

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String alertText = alert.getText();
        alert.accept();

        Assert.assertFalse("Текст сообщения не должен быть пустым", alertText.isEmpty());
    }

    @Test
    public void otzovikTest() {
        driver.get("https://otzovik.com");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        WebElement searchInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[name='q'], input.header-search-input"))
        );
        searchInput.sendKeys("яндекс");

        WebElement suggestion = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//*[contains(text(), 'Yandex Metro - программа для Android')]")
                )
        );
        suggestion.click();

        wait.until(ExpectedConditions.titleContains("Yandex Metro"));

        WebElement reviewsCount = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".reviews-counter, .product-reviews-count, a[href*='#reviews'] span, span.reviews-count")
                )
        );
        Assert.assertFalse("Количество отзывов не должно быть пустым", reviewsCount.getText().trim().isEmpty());
    }

    @Test
    public void otzovikReviewValidationTest() {
        driver.get("https://otzovik.com");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        WebElement writeReviewBtn = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//a[contains(text(), 'Написать отзыв')]")));
        writeReviewBtn.click();

        WebElement productNameInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("tproduct")));
        productNameInput.click();
        productNameInput.sendKeys("Ботанический сад Киров");

        By suggestionLocator = By.xpath(
                "//a[contains(@class,'popup-obj') and contains(@href,'pid=2285681')]");

        WebElement kirovGardenItem = wait
                .ignoring(StaleElementReferenceException.class)
                .until(ExpectedConditions.elementToBeClickable(suggestionLocator));

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});", kirovGardenItem);
        try {
            new Actions(driver).moveToElement(kirovGardenItem).pause(Duration.ofMillis(300)).click().perform();
        } catch (WebDriverException e) {
            WebElement fresh = driver.findElement(suggestionLocator);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", fresh);
        }

        if (driver.getWindowHandles().size() > 1) {
            for (String handle : driver.getWindowHandles()) {
                driver.switchTo().window(handle);
            }
        }

        wait.until(ExpectedConditions.urlContains("postreview.php"));

        WebElement ratingStar = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("div[data-name='rating0'] svg[data-value='4']")));
        ratingStar.click();

        WebElement titleInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("content_title")));
        titleInput.sendKeys("Отличное место для прогулок");

        WebElement previewBtn = wait.until(
                ExpectedConditions.elementToBeClickable(By.id("previewbtn")));
        previewBtn.click();

        WebElement errorDialog = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".ui-dialog, .modal-dialog, div[role='dialog'], #e_body_msg")));
        Assert.assertTrue("Диалоговое окно с ошибками должно отображаться", errorDialog.isDisplayed());
    }

    @Test
    public void busInfoTest() {
        driver.get("https://m.cdsvyatka.com/");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        Select city = new Select(wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("id_CitySelect"))));
        city.selectByValue("1");

        wait.until(d -> new Select(d.findElement(By.id("id_MarshSelect"))).getOptions().size() > 1);
        new Select(driver.findElement(By.id("id_MarshSelect"))).selectByValue("1001");

        String oldWindow = driver.getWindowHandle();
        wait.until(ExpectedConditions.elementToBeClickable(By.id("id_buttonMap"))).click();

        if (driver.getWindowHandles().size() > 1) {
            for (String h : driver.getWindowHandles()) {
                if (!h.equals(oldWindow)) driver.switchTo().window(h);
            }
        }

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("map")));

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("map")));

        By markersLocator = By.cssSelector("#map canvas.leaflet-marker-icon");
        By popupLocator = By.cssSelector(".leaflet-popup-content");
        By closeLocator = By.cssSelector(".leaflet-popup-close-button");

        String info = "";
        long deadline = System.currentTimeMillis() + 60_000;
        java.util.Set<String> tried = new java.util.HashSet<>();

        while (info.isEmpty() && System.currentTimeMillis() < deadline) {
            List<WebElement> markers = driver.findElements(markersLocator);
            System.out.println("Маркеров на карте: " + markers.size());

            for (WebElement marker : markers) {
                try {
                    String key = marker.getAttribute("style");
                    if (!tried.add(key)) continue;

                    try {
                        new Actions(driver).moveToElement(marker).click().perform();
                    } catch (WebDriverException e) {
                        ((JavascriptExecutor) driver).executeScript(
                                "var e=arguments[0];['mousedown','mouseup','click'].forEach(function(t){" +
                                        "e.dispatchEvent(new MouseEvent(t,{bubbles:true,cancelable:true,view:window}));});",
                                marker);
                    }

                    List<WebElement> popups = new WebDriverWait(driver, Duration.ofSeconds(1))
                            .ignoring(NoSuchElementException.class)
                            .until(d -> {
                                List<WebElement> p = d.findElements(popupLocator);
                                return p.isEmpty() ? null : p;
                            });
                    String text = popups.get(0).getText().trim();
                    System.out.println("Окно: " + text.replace("\n", " | "));

                    if (text.contains("Автобус по маршруту")) {
                        info = text;
                        break;
                    }
                    List<WebElement> close = driver.findElements(closeLocator);
                    if (!close.isEmpty()) close.get(0).click();
                } catch (StaleElementReferenceException | TimeoutException ignored) {
                }
            }

            if (info.isEmpty()) {
                try { Thread.sleep(3000); } catch (InterruptedException ignored) {}
                tried.clear();
            }
        }

        System.out.println("Характеристики:\n" + info);

        try { Thread.sleep(5000); } catch (InterruptedException ignored) {}

        Assert.assertTrue("Характеристики автобуса не отображаются:\n" + info,
                info.contains("Автобус по маршруту") && info.contains("Модель") && info.contains("Гос. номер"));
    }

    @Test
    public void forecastTest() {
        driver.get("https://m.cdsvyatka.com/");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        Select city = new Select(wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("id_CitySelect"))));
        city.selectByValue("1");

        wait.until(d -> new Select(d.findElement(By.id("id_MarshSelect"))).getOptions().size() > 1);
        new Select(driver.findElement(By.id("id_MarshSelect"))).selectByValue("1001");

        wait.until(d -> new Select(d.findElement(By.id("id_StopSelect"))).getOptions().size() > 1);
        new Select(driver.findElement(By.id("id_StopSelect"))).selectByIndex(1);

        String oldWindow = driver.getWindowHandle();
        wait.until(ExpectedConditions.elementToBeClickable(By.id("id_buttonPrediction"))).click();

        if (driver.getWindowHandles().size() > 1) {
            for (String h : driver.getWindowHandles()) {
                if (!h.equals(oldWindow)) driver.switchTo().window(h);
            }
        }

        String minutes = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("td.minutes"))).getText().trim();
        String busNumber = driver.findElement(By.cssSelector("td.likehref")).getText().trim();

        System.out.println("URL: " + driver.getCurrentUrl());
        System.out.println("Заголовок: " + driver.getTitle());
        System.out.println("Время ожидания: " + minutes);
        System.out.println("Автобус: " + busNumber);

        try { Thread.sleep(5000); } catch (InterruptedException ignored) {}

        Assert.assertTrue("На странице прогноза нет времени ожидания или номера автобуса",
                driver.getTitle().contains("Прогноз")
                        && minutes.contains("мин")
                        && !busNumber.isEmpty());
    }
}
