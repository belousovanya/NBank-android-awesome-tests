package api.specs;

import api.models.User;
import config.Config;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

public final class RequestSpecs {
    private RequestSpecs() {
    }

    private static RequestSpecification base() {
        return given()
                .baseUri(Config.getProperty("backend.url"))
                .basePath("/api/v1")
                .contentType(ContentType.JSON);
    }

    public static RequestSpecification asAdmin() {
        return base().header("Authorization", "Basic " + Config.getProperty("admin.token"));
    }

    public static RequestSpecification asUser(User user) {
        return base().auth().preemptive().basic(user.username(), user.password());
    }
}
