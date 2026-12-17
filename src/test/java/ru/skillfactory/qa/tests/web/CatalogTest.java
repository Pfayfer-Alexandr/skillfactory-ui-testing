package ru.skillfactory.qa.tests.web;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import ru.skillfactory.qa.pages.web.BookPage;
import ru.skillfactory.qa.pages.web.CatalogPage;

import java.time.Duration;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotEquals;
import static org.testng.Assert.assertTrue;

@Test(groups = "web")
public class CatalogTest {
    private WebDriver driver;
    private CatalogPage catalog;

    @BeforeMethod
    public void openCatalog() {
        EdgeOptions options = new EdgeOptions();
        options.addArguments("--window-size=1440,1000");
        if (Boolean.parseBoolean(System.getProperty("web.headless", "true"))) {
            options.addArguments("--headless=new");
        }
        driver = new EdgeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(45));
        catalog = new CatalogPage(driver, System.getProperty("web.url", "https://books.toscrape.com/"));
    }

    @AfterMethod(alwaysRun = true)
    public void quitBrowser() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    @Test
    public void listsBooksAndPricesOnHomePage() {
        assertEquals(catalog.heading(), "All products");
        List<String> titles = catalog.bookTitles();
        assertFalse(titles.isEmpty(), "Каталог должен показать хотя бы одну книгу");
        assertTrue(catalog.listedPrice(titles.get(0)).matches("£\\d+\\.\\d{2}"), "Цена должна быть в GBP");
    }

    @DataProvider
    public Object[][] categories() {
        return new Object[][] {
                {"Mystery", "Sharp Objects"},
                {"Travel", "It's Only the Himalayas"}
        };
    }

    @Test(dataProvider = "categories")
    public void opensCategoryAndShowsExpectedBook(String category, String expectedBook) {
        catalog.openCategory(category);
        assertEquals(catalog.heading(), category);
        assertTrue(catalog.bookTitles().contains(expectedBook), "В разделе должна быть книга " + expectedBook);
    }

    @Test
    public void goesToNextPageAndReturns() {
        List<String> firstPage = catalog.bookTitles();
        catalog.nextPage();
        assertTrue(catalog.pageNumber().startsWith("Page 2 of "), "Должна открыться вторая страница");
        assertNotEquals(catalog.bookTitles(), firstPage, "На второй странице должен быть другой список книг");
        catalog.previousPage();
        assertEquals(catalog.bookTitles(), firstPage, "Должен восстановиться список первой страницы");
    }

    @Test
    public void showsBookDetailsConsistentWithCatalog() {
        String title = "Sharp Objects";
        String listedPrice = catalog.listedPrice(title);
        BookPage book = catalog.openBook(title);
        assertEquals(book.title(), title);
        assertEquals(book.price(), listedPrice);
        assertTrue(book.details().contains("UPC"), "В карточке должна быть таблица с идентификатором книги");
    }
}
