package ru.skillfactory.qa.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

public final class CatalogPage {
    private static final By HEADING = By.cssSelector(".page-header h1");
    private static final By CATEGORIES = By.cssSelector(".side_categories");
    private static final By BOOKS = By.cssSelector(".product_pod");
    private static final By TITLE = By.cssSelector("h3 a");
    private static final By PRICE = By.cssSelector(".price_color");
    private static final By PAGE = By.cssSelector(".pager .current");
    private static final By NEXT = By.cssSelector(".pager .next a");
    private static final By PREVIOUS = By.cssSelector(".pager .previous a");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public CatalogPage(WebDriver driver, String url) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.get(url);
    }

    public String heading() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(HEADING)).getText();
    }

    public void openCategory(String name) {
        By link = By.linkText(name);
        wait.until(ExpectedConditions.elementToBeClickable(
                driver.findElement(CATEGORIES).findElement(link))).click();
    }

    public List<String> bookTitles() {
        return books().stream().map(book -> book.findElement(TITLE).getDomAttribute("title"))
                .collect(Collectors.toList());
    }

    public String listedPrice(String title) {
        return findBook(title).findElement(PRICE).getText();
    }

    public BookPage openBook(String title) {
        findBook(title).findElement(TITLE).click();
        return new BookPage(driver);
    }

    public void nextPage() {
        wait.until(ExpectedConditions.elementToBeClickable(NEXT)).click();
    }

    public void previousPage() {
        wait.until(ExpectedConditions.elementToBeClickable(PREVIOUS)).click();
    }

    public String pageNumber() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(PAGE)).getText().strip();
    }

    private List<WebElement> books() {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(BOOKS));
    }

    private WebElement findBook(String title) {
        return books().stream()
                .filter(book -> title.equals(book.findElement(TITLE).getDomAttribute("title")))
                .findFirst()
                .orElseThrow(() -> new AssertionError("В каталоге отсутствует книга " + title));
    }
}
