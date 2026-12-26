package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import static com.codeborne.selenide.Condition.enabled;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;

abstract class BasePage {
    protected static By input(String placeholder) {
        return By.xpath("//android.widget.EditText[@text='" + placeholder + "']");
    }

    protected void enterText(By locator, String text) {
        WebElement field = $(locator).shouldBe(visible, enabled).toWebElement();
        field.clear();
        field.sendKeys(text);
    }

    protected void tap(By locator) {
        $(locator).shouldBe(visible, enabled).click();
    }
}
