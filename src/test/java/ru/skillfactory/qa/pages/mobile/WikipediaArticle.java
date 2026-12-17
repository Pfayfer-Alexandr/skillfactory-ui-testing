package ru.skillfactory.qa.pages.mobile;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public final class WikipediaArticle {
    private static final String WEB_VIEW = "//*[@class='android.webkit.WebView']";
    private static final By CONTENTS = AppiumBy.id("org.wikipedia:id/page_contents");
    private final WebDriverWait wait;

    WikipediaArticle(WebDriverWait wait) {
        this.wait = wait;
    }

    public String visibleTitle(String title) {
        By heading = By.xpath("(" + WEB_VIEW + "[@text='" + title + "']//*[@text='" + title + "'])[1]");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(heading)).getText();
    }

    public void jumpToSection(String section) {
        wait.until(ExpectedConditions.elementToBeClickable(CONTENTS)).click();
        By entry = By.xpath("//*[@text='" + section + "' and not(ancestor::*[@class='android.webkit.WebView'])]");
        wait.until(ExpectedConditions.elementToBeClickable(entry)).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(entry));
    }

    public String visibleSection(String section) {
        By heading = By.xpath(WEB_VIEW + "//*[@text='" + section + "']");
        WebElement visibleHeading = wait.until(ExpectedConditions.visibilityOfElementLocated(heading));
        return visibleHeading.getText();
    }
}
