package api.steps;

import api.models.Account;
import api.models.User;
import api.specs.RequestSpecs;

import java.math.BigDecimal;
import java.util.Map;

import static io.qameta.allure.Allure.step;
import static org.apache.http.HttpStatus.SC_CREATED;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class UserSteps {
    private final User user;

    public UserSteps(User user) {
        this.user = user;
    }

    public User user() {
        return user;
    }

    public Account createAccount() {
        return step("Create an account with zero balance", () -> RequestSpecs.asUser(user)
                .post("/accounts")
                .then().statusCode(SC_CREATED)
                .body("balance", equalTo(0.0f))
                .body("accountNumber", notNullValue())
                .extract().as(Account.class));
    }

    public void deposit(Account account, BigDecimal amount) {
        step("Deposit " + amount + " via API into " + account.accountNumber(), () -> {
            RequestSpecs.asUser(user).body(Map.of("id", account.id(), "balance", amount))
                    .post("/accounts/deposit").then().statusCode(SC_OK);
        });
    }

    public void checkBalance(Account account, BigDecimal expected) {
        step("Check balance of " + account.accountNumber() + " is " + expected, () -> {
            BigDecimal actual = RequestSpecs.asUser(user)
                    .get("/customer/accounts")
                    .then().statusCode(SC_OK)
                    .extract().jsonPath()
                    .getObject("find { it.id == " + account.id() + " }.balance", BigDecimal.class);
            assertEquals(expected.setScale(2), actual.setScale(2), "Balance of " + account.accountNumber());
        });
    }

    public void changeName(String name) {
        step("Change customer name to " + name, () -> {
            RequestSpecs.asUser(user).body(Map.of("name", name))
                    .put("/customer/profile").then().statusCode(SC_OK);
        });
    }

    public void checkProfileName(String expected) {
        step("Check saved name is " + expected, () -> {
            RequestSpecs.asUser(user).get("/customer/profile")
                    .then().statusCode(SC_OK)
                    .body("username", equalTo(user.username()))
                    .body("name", equalTo(expected));
        });
    }
}
