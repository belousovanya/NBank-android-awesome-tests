package tests;

import helpers.TestCustomer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ProfileApiTests {
    @Test
    @DisplayName("Новое имя пользователя сохраняется в профиле")
    public void userCanChangeName() {
        try (TestCustomer customer = TestCustomer.create()) {
            customer.changeName("Jane Smith");
            assertEquals("Jane Smith", customer.profileName());

            customer.changeName("Anna Brown");
            assertEquals("Anna Brown", customer.profileName());
        }
    }
}
