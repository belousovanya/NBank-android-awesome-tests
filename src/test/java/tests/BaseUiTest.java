package tests;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.logevents.SelenideLogger;
import driver.EmulatorDriver;
import driver.EmulatorExtension;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;

import static io.qameta.allure.Allure.step;

@ExtendWith(EmulatorExtension.class)
public abstract class BaseUiTest extends BaseTest {
    @BeforeAll
    static void configureDriver() {
        Configuration.browser = EmulatorDriver.class.getName();
        Configuration.browserSize = null;
        Configuration.timeout = 10000;
    }

    @BeforeEach
    void startDriver() {
        SelenideLogger.addListener("AllureSelenide", new AllureSelenide());
        step("Open the Android app", () -> Selenide.open());
    }

    @AfterEach
    void stopDriver() {
        try {
            step("Close the Android app", Selenide::closeWebDriver);
        } finally {
            SelenideLogger.removeListener("AllureSelenide");
        }
    }
}
