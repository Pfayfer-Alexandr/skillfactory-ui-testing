package ru.skillfactory.qa.pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public final class WikipediaSearch {
    private static final By SEARCH_TAB =
            By.xpath("//*[@text='Search']/ancestor::*[@clickable='true'][1]");
    private static final By SEARCH_CARD = AppiumBy.id("org.wikipedia:id/search_card");
    private static final By SEARCH_INPUT = AppiumBy.id("org.wikipedia:id/search_src_text");
    private final WebDriverWait wait;

    public WikipediaSearch(AndroidDriver driver) {
        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    public void searchFor(String query) {
        wait.until(ExpectedConditions.elementToBeClickable(SEARCH_TAB)).click();
        wait.until(ExpectedConditions.elementToBeClickable(SEARCH_CARD)).click();
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(SEARCH_INPUT));
        input.clear();
        input.sendKeys(query);
    }

    public String resultTitle(String title) {
        return result(title).getText();
    }

    public WikipediaArticle openResult(String title) {
        result(title).click();
        return new WikipediaArticle(wait);
    }

    private WebElement result(String title) {
        By locator = By.xpath("//*[@resource-id='org.wikipedia:id/fragment_search_results']"
                + "//*[@text='" + title + "']");
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }
}
