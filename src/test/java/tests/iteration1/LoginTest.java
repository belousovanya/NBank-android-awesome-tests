package tests.iteration1;

import api.models.User;
import config.Config;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pages.LoginPage;
import tests.BaseUiTest;

public class LoginTest extends BaseUiTest {
    @Test
    @DisplayName("На форме входа поле пароля скрывает ввод")
    void loginFormIsDisplayedWithMaskedPasswordField() {
        new LoginPage().checkLoginForm();
    }

    @Test
    @DisplayName("Администратор входит в панель управления")
    void adminCanLogin() {
        User admin = User.fromBasicToken(Config.getProperty("admin.token"));
        new LoginPage()
                .enterUsername(admin.username())
                .enterPassword(admin.password())
                .clickLoginButton()
                .checkAdminPanelLoaded();
    }
}
