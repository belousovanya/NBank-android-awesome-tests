package driver;

import com.codeborne.selenide.WebDriverProvider;
import config.Config;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.openqa.selenium.Capabilities;

import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;

public class EmulatorDriver implements WebDriverProvider {
    @Override
    public AndroidDriver createDriver(Capabilities capabilities) {
        Path apk = Path.of(Config.getProperty("app")).toAbsolutePath();
        if (!Files.isRegularFile(apk)) {
            throw new IllegalStateException("APK not found: " + apk);
        }

        UiAutomator2Options options = new UiAutomator2Options()
                .setPlatformName(Config.getProperty("platform.name"))
                .setDeviceName(Config.getProperty("device.name"))
                .setAppPackage(Config.getProperty("app.package"))
                .setAppActivity(Config.getProperty("app.activity"))
                .setApp(apk.toString())
                .setAutoGrantPermissions(true)
                .setNoReset(false)
                .setFullReset(false);
        // Look for short-lived notifications while the dashboard is still animating.
        options.setCapability("appium:settings[waitForIdleTimeout]", 500);

        String appiumUrl = Config.getProperty("appium.url");
        try {
            return new AndroidDriver(URI.create(appiumUrl).toURL(), options);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Invalid Appium URL: " + appiumUrl, e);
        }
    }
}
