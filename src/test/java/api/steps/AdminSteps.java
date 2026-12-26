package api.steps;

import api.models.User;
import api.specs.RequestSpecs;

import java.util.Map;

import static io.qameta.allure.Allure.step;
import static org.apache.http.HttpStatus.SC_CREATED;
import static org.apache.http.HttpStatus.SC_OK;

public final class AdminSteps {
    private AdminSteps() {
    }

    public static void healthCheck() {
        step("Check API health", () -> {
            RequestSpecs.asAdmin().get("/admin/users").then().statusCode(SC_OK);
        });
    }

    public static int createUser(User user) {
        return step("Create customer " + user.username(), () -> RequestSpecs.asAdmin()
                .body(Map.of("username", user.username(), "password", user.password(), "role", "USER"))
                .post("/admin/users")
                .then().statusCode(SC_CREATED)
                .extract().jsonPath().getInt("id"));
    }

    public static void deleteUser(int id) {
        step("Delete customer " + id, () -> {
            RequestSpecs.asAdmin().delete("/admin/users/{id}", id).then().statusCode(SC_OK);
        });
    }
}
