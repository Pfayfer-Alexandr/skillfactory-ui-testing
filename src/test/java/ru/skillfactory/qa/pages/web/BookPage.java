package ru.skillfactory.qa.pages.web;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public final class BookPage {
    private static final By TITLE = By.cssSelector(".product_main h1");
    private static final By PRICE = By.cssSelector(".product_main .price_color");
    private static final By DETAILS = By.cssSelector(".table.table-striped");
    private final WebDriverWait wait;

    BookPage(WebDriver driver) {
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public String title() {
        return textOf(TITLE);
    }

    public String price() {
        return textOf(PRICE);
    }

    public String details() {
        return textOf(DETAILS);
    }

    private String textOf(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).getText();
    }
}
