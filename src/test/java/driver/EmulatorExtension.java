package driver;

import api.steps.AdminSteps;
import config.Config;
import helpers.BankApiProxy;
import helpers.ScriptHelper;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.io.IOException;

public class EmulatorExtension implements BeforeAllCallback {
    @Override
    public void beforeAll(ExtensionContext context) {
        // The root store is shared by all Android test classes in this JUnit run.
        context.getRoot().getStore(ExtensionContext.Namespace.create(EmulatorExtension.class))
                .getOrComputeIfAbsent(Emulator.class, key -> new Emulator(), Emulator.class);
    }

    private static class Emulator implements ExtensionContext.Store.CloseableResource {
        private final BankApiProxy proxy;
        private final boolean started;

        Emulator() {
            AdminSteps.healthCheck();
            proxy = startProxy();
            try {
                started = ScriptHelper.execute("start-emulator.sh", Config.getProperty("device.name"),
                        proxy == null ? "" : proxy.emulatorAddress());
            } catch (RuntimeException | Error failure) {
                if (proxy != null) {
                    proxy.close();
                }
                throw failure;
            }
        }

        private BankApiProxy startProxy() {
            if (!Boolean.parseBoolean(Config.getProperty("app.proxy.enabled"))) {
                return null;
            }
            try {
                return new BankApiProxy(Config.getProperty("backend.url"));
            } catch (IOException e) {
                throw new IllegalStateException("Cannot start the bank API proxy", e);
            }
        }

        @Override
        public void close() {
            try {
                if (started) {
                    ScriptHelper.execute("stop-emulator.sh");
                }
            } finally {
                if (proxy != null) {
                    proxy.close();
                }
            }
        }
    }
}
