package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.List;

public class InventoryPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By inventoryContainer = By.id("inventory_container");
    private final By sortDropdown = By.className("product_sort_container");
    private final By cartBadge = By.cssSelector("[data-test='shopping-cart-badge']");
    private final By backpackAddButton = By.id("add-to-cart-sauce-labs-backpack");
    private final By backpackRemoveButton = By.id("remove-sauce-labs-backpack");
    private final By itemPrices = By.className("inventory_item_price");

    public InventoryPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public boolean isLoaded() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(inventoryContainer)).isDisplayed();
    }

 
    public void addBackpackToCart() {
        wait.until(ExpectedConditions.elementToBeClickable(backpackAddButton)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(backpackRemoveButton));
    }
    
    public String getCartBadgeCount() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(cartBadge))
            .getText()
            .trim();
    }

    public void removeBackpackFromCart() {
        wait.until(ExpectedConditions.elementToBeClickable(backpackRemoveButton)).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(backpackRemoveButton));
    }

    public boolean isCartBadgeAbsent() {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(cartBadge));
    }

    public void sortByVisibleText(String optionText) {
        WebElement dropdown = wait.until(ExpectedConditions.visibilityOfElementLocated(sortDropdown));
        new Select(dropdown).selectByVisibleText(optionText);
    }

    public List<Double> getItemPrices() {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(itemPrices))
            .stream()
            .map(el -> Double.parseDouble(el.getText().replace("$", "")))
            .toList();
    }
}