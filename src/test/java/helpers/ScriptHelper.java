package helpers;

import config.Config;

import java.util.ArrayList;
import java.util.List;

import static io.qameta.allure.Allure.step;

public class ScriptHelper {
    public static boolean execute(String scriptName, String... args) {
        return step("Run " + scriptName, () -> {
            List<String> command = new ArrayList<>();
            command.add("./" + scriptName);
            command.addAll(List.of(args));
            ProcessBuilder process = new ProcessBuilder(command).inheritIO();
            process.environment().put("ANDROID_HOME", Config.getProperty("android.home"));

            int exitCode = process.start().waitFor();
            if (exitCode == 10) {
                return false;
            }
            if (exitCode != 0) {
                throw new IllegalStateException(scriptName + " failed with exit code " + exitCode);
            }
            return true;
        });
    }
}
