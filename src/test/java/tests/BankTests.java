package tests;

import org.junit.jupiter.api.Test;
import pages.LoginPage;

public class BankTests extends BaseTest {
    @Test
    public void loginFormIsDisplayedWithMaskedPasswordField() {
        new LoginPage().checkLoginForm();
    }

    @Test
    public void userCanLogin() {
        new LoginPage()
                .enterUsername(ADMIN.username())
                .enterPassword(ADMIN.password())
                .clickLoginButton()
                .checkAdminPanelLoaded();
    }
}
