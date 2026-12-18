package tests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pages.InventoryPage;
import pages.LoginPage;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class InventoryTest extends BaseTest {
    private InventoryPage inventoryPage;

    @BeforeEach
    void loginToInventory() {
        LoginPage loginPage = new LoginPage(driver, wait);
        loginPage.open();
        loginPage.loginAs("standard_user","secret_sauce");

        inventoryPage = new InventoryPage(driver,wait);
        assertTrue(inventoryPage.isLoaded() , "After valid login, inventory page should load");
    }

   
    @Test
    void addItemUpdatesCartBadge() {
        inventoryPage.addBackpackToCart();
        assertEquals("1", inventoryPage.getCartBadgeCount());
    } 

    @Test
    void removeItemRevertsCartBadge() {
        inventoryPage.addBackpackToCart();
        assertEquals("1", inventoryPage.getCartBadgeCount());

        inventoryPage.removeBackpackFromCart();
        assertEquals("", inventoryPage.getCartBadgeCount());   
    }

    @Test
    void sortItemPrices() {
        inventoryPage.sortByVisibleText("Price (low to high)");
        List<Double> prices = inventoryPage.getItemPrices();

        for(int i = 0; i < prices.size() - 1; i++) {
            assertTrue(
                prices.get(i) <= prices.get(i + 1),
                "Display of prices in ascending order incorrect: " + prices.get(i) + " was posted before " + prices.get(i + 1)
            );
        }

    }
}