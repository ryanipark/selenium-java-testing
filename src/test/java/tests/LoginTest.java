package tests;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import pages.LoginPage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginTest extends BaseTest {

    @Test
    void standardUserLogin() {
        LoginPage loginPage = new LoginPage(driver, wait);
        loginPage.open();
        assertEquals("Swag Labs", loginPage.getTitle());

        loginPage.loginAs("standard_user","secret_sauce");

        String heading = wait
            .until(ExpectedConditions.visibilityOfElementLocated(By.className("title")))
            .getText();
        assertEquals("Products", heading);
    }

    @Test
    void wrongPasswordLoginError() {
        LoginPage loginPage = new LoginPage(driver, wait);
        loginPage.open();
        loginPage.loginAs("standard_user", "not_the_pw");

        assertTrue(loginPage.getErrorMessage().contains("Username and password do not match"));
    }

    @Test
    void lockedUserLoginError() {
        LoginPage loginPage = new LoginPage(driver, wait);
        loginPage.open();
        loginPage.loginAs("locked_out_user", "secret_sauce");

        assertTrue(loginPage.getErrorMessage().contains("this user has been locked out"));
    }

}