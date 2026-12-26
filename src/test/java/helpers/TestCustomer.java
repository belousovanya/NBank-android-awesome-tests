package helpers;

import io.restassured.specification.RequestSpecification;
import models.Account;
import models.User;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

import static io.qameta.allure.Allure.step;
import static org.apache.http.HttpStatus.SC_CREATED;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class TestCustomer implements AutoCloseable {
    private final int id;
    private final User user;

    private TestCustomer(int id, User user) {
        this.id = id;
        this.user = user;
    }

    public static TestCustomer create() {
        return step("Create a test customer", () -> {
            String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
            User user = new User("ui" + suffix, "Test" + suffix + "7$");
            int id = ApiHelper.adminRequest()
                    .body(Map.of("username", user.username(), "password", user.password(), "role", "USER"))
                    .post("/admin/users")
                    .then().statusCode(SC_CREATED)
                    .extract().jsonPath().getInt("id");
            return new TestCustomer(id, user);
        });
    }

    public User user() {
        return user;
    }

    private RequestSpecification request() {
        return ApiHelper.request().auth().preemptive().basic(user.username(), user.password());
    }

    public Account createAccount() {
        return step("Create an account with zero balance", () -> request()
                .post("/accounts")
                .then().statusCode(SC_CREATED)
                .body("balance", equalTo(0.0f))
                .body("accountNumber", notNullValue())
                .extract().as(Account.class));
    }

    public void fundAccount(Account account, BigDecimal amount) {
        step("Fund the sender account via API", () -> {
            request().body(Map.of("id", account.id(), "balance", amount))
                    .post("/accounts/deposit").then().statusCode(SC_OK);
        });
    }

    public BigDecimal balance(Account account) {
        return step("Read balance for " + account.accountNumber(), () -> request()
                .get("/customer/accounts")
                .then().statusCode(SC_OK)
                .extract().jsonPath()
                .getObject("find { it.id == " + account.id() + " }.balance", BigDecimal.class));
    }

    public void changeName(String name) {
        step("Change customer name to " + name, () -> {
            request().body(Map.of("name", name))
                    .put("/customer/profile").then().statusCode(SC_OK);
        });
    }

    public String profileName() {
        return step("Read the saved customer name", () -> request()
                .get("/customer/profile")
                .then().statusCode(SC_OK)
                .body("username", equalTo(user.username()))
                .extract().jsonPath().getString("name"));
    }

    @Override
    public void close() {
        step("Delete the test customer", () -> {
            ApiHelper.adminRequest().delete("/admin/users/{id}", id).then().statusCode(SC_OK);
        });
    }
}
