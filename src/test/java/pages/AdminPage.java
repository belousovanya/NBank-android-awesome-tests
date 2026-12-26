package pages;

import org.openqa.selenium.By;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static io.qameta.allure.Allure.step;

public class AdminPage {
    private static final By ADMIN_PANEL_HEADER = By.xpath("//android.widget.TextView[@text='Admin Panel']");

    public AdminPage checkAdminPanelLoaded() {
        step("Check that Admin Panel is visible", () -> {
            $(ADMIN_PANEL_HEADER).shouldBe(visible);
        });
        return this;
    }
}
