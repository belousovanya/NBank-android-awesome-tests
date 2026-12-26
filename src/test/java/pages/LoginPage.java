package pages;

import io.appium.java_client.AppiumBy;
import api.models.User;
import org.openqa.selenium.By;

import static com.codeborne.selenide.Condition.attribute;
import static com.codeborne.selenide.Condition.enabled;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static io.qameta.allure.Allure.step;

public class LoginPage extends BasePage {
    private static final By LOGIN_TITLE = By.xpath("//android.widget.TextView[@text='Login' and ../@clickable='false']");
    private static final By USERNAME_INPUT = input("Username");
    private static final By PASSWORD_INPUT = input("Password");
    private static final By LOGIN_BUTTON = AppiumBy.accessibilityId("Login");

    public void checkLoginForm() {
        step("Check the login form and password masking", () -> {
            $(LOGIN_TITLE).shouldBe(visible);
            $(USERNAME_INPUT).shouldBe(visible, enabled);
            $(PASSWORD_INPUT).shouldBe(visible, enabled).shouldHave(attribute("password", "true"));
            $(LOGIN_BUTTON).shouldBe(visible, enabled);
        });
    }

    public LoginPage enterUsername(String username) {
        step("Enter username", () -> enterText(USERNAME_INPUT, username));
        return this;
    }

    public LoginPage enterPassword(String password) {
        step("Enter password", () -> enterText(PASSWORD_INPUT, password));
        return this;
    }

    public DashboardPage loginAsCustomer(User user) {
        enterUsername(user.username());
        enterPassword(user.password());
        tapLogin();
        return new DashboardPage().checkLoaded();
    }

    public AdminPage clickLoginButton() {
        tapLogin();
        return new AdminPage();
    }

    private void tapLogin() {
        step("Tap Login", () -> tap(LOGIN_BUTTON));
    }
}
