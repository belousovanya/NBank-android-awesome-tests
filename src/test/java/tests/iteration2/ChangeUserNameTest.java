package tests.iteration2;

import api.steps.UserSteps;
import generators.RandomData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tests.BaseTest;

public class ChangeUserNameTest extends BaseTest {
    private UserSteps customer;
    private String initialName;

    @BeforeEach
    void prepareCustomer() {
        customer = createCustomer();
        initialName = RandomData.name();
        customer.changeName(initialName);
        customer.checkProfileName(initialName);
    }

    @Test
    @DisplayName("Новое имя пользователя сохраняется в профиле через API")
    void userCanChangeName() {
        String newName = RandomData.nameDifferentFrom(initialName);
        customer.changeName(newName);
        customer.checkProfileName(newName);
    }
}
