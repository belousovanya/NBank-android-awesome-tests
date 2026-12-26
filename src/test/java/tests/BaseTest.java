package tests;

import api.models.User;
import api.steps.AdminSteps;
import api.steps.UserSteps;
import generators.RandomData;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.function.Executable;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;

public abstract class BaseTest {
    private final List<Executable> cleanup = new ArrayList<>();

    protected UserSteps createCustomer() {
        User user = RandomData.user();
        int id = AdminSteps.createUser(user);
        cleanup.add(() -> AdminSteps.deleteUser(id));
        return new UserSteps(user);
    }

    @AfterEach
    void deleteCustomers() {
        assertAll("Delete test customers", cleanup);
    }
}
