package tests;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.logevents.SelenideLogger;
import config.Config;
import driver.EmulatorDriver;
import helpers.ApiHelper;
import helpers.BankApiProxy;
import helpers.ScriptHelper;
import io.qameta.allure.selenide.AllureSelenide;
import models.User;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import java.io.IOException;

import static io.qameta.allure.Allure.step;

public class BaseTest {
    private static final String START_EMULATOR_SCRIPT_NAME = "start-emulator.sh";
    private static final String STOP_EMULATOR_SCRIPT_NAME = "stop-emulator.sh";
    protected static final User ADMIN = User.fromBasicToken(Config.getProperty("admin.token"));
    private static boolean emulatorStarted;
    private static BankApiProxy proxy;

    @BeforeAll
    public static void setup() throws IOException {
        ApiHelper.healthCheck();

        if (Boolean.parseBoolean(Config.getProperty("app.proxy.enabled"))) {
            proxy = new BankApiProxy(Config.getProperty("backend.url"));
        }
        emulatorStarted = ScriptHelper.execute(START_EMULATOR_SCRIPT_NAME,
                Config.getProperty("device.name"), proxy == null ? "" : proxy.emulatorAddress());

        Configuration.browser = EmulatorDriver.class.getName();
        Configuration.browserSize = null;
        Configuration.timeout = 10000;
        SelenideLogger.addListener("AllureSelenide", new AllureSelenide());
    }

    @BeforeEach
    public void startDriver() {
        step("Open the Android app", () -> Selenide.open());
    }

    @AfterEach
    public void stopDriver() {
        step("Close the Android app", Selenide::closeWebDriver);
    }

    @AfterAll
    public static void clean() {
        SelenideLogger.removeListener("AllureSelenide");
        try {
            if (emulatorStarted) {
                ScriptHelper.execute(STOP_EMULATOR_SCRIPT_NAME);
            }
        } finally {
            if (proxy != null) {
                proxy.close();
            }
        }
    }
}
