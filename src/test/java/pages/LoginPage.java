package pages;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import static com.codeborne.selenide.Condition.attribute;
import static com.codeborne.selenide.Condition.enabled;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static io.qameta.allure.Allure.step;

public class LoginPage {
    private static final By LOGIN_TITLE = By.xpath("//android.widget.TextView[@text='Login' and ../@clickable='false']");
    private static final By USERNAME_INPUT = By.xpath("//android.widget.EditText[@text='Username']");
    private static final By PASSWORD_INPUT = By.xpath("//android.widget.EditText[@text='Password']");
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

    private void enterText(By locator, String text) {
        WebElement input = $(locator).shouldBe(visible, enabled).toWebElement();
        input.clear();
        input.sendKeys(text);
    }

    public AdminPage clickLoginButton() {
        step("Tap Login", () -> $(LOGIN_BUTTON).shouldBe(visible, enabled).click());
        return new AdminPage();
    }
}
