package ru.skillfactory.qa.tests.mobile;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import ru.skillfactory.qa.pages.mobile.WikipediaArticle;
import ru.skillfactory.qa.pages.mobile.WikipediaSearch;

import java.net.URI;

import static org.testng.Assert.assertEquals;

@Test(groups = "mobile")
public class WikipediaTest {
    private AndroidDriver driver;
    private WikipediaSearch search;

    @BeforeMethod
    public void launchWikipedia() throws Exception {
        UiAutomator2Options options = new UiAutomator2Options()
                .setDeviceName("Android")
                .setAppPackage("org.wikipedia")
                .setAppActivity("org.wikipedia.main.MainActivity")
                .setNoReset(true);
        options.setCapability("appium:forceAppLaunch", true);
        options.setCapability("appium:shouldTerminateApp", true);
        String udid = System.getProperty("android.udid", "").strip();
        if (!udid.isEmpty()) {
            options.setUdid(udid);
        }
        URI server = URI.create(System.getProperty("appium.url", "http://127.0.0.1:4723/"));
        driver = new AndroidDriver(server.toURL(), options);
        search = new WikipediaSearch(driver);
    }

    @AfterMethod(alwaysRun = true)
    public void quitWikipedia() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    @Test
    public void findsArticleByPrefix() {
        search.searchFor("Albert Eins");
        assertEquals(search.resultTitle("Albert Einstein"), "Albert Einstein");
    }

    @Test
    public void opensCorrectArticleFromResults() {
        search.searchFor("Moon");
        WikipediaArticle article = search.openResult("Moon");
        assertEquals(article.visibleTitle("Moon"), "Moon");
    }

    @Test
    public void scrollsToSectionUsingContents() {
        search.searchFor("Mars");
        WikipediaArticle article = search.openResult("Mars");
        assertEquals(article.visibleTitle("Mars"), "Mars");
        String section = "Physical characteristics";
        article.jumpToSection(section);
        assertEquals(article.visibleSection(section), section);
    }
}
