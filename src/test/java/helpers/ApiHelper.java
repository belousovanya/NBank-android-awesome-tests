package helpers;

import config.Config;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.apache.http.HttpStatus;

import static io.qameta.allure.Allure.step;
import static io.restassured.RestAssured.given;

public class ApiHelper {
    static RequestSpecification request() {
        return given()
                .baseUri(Config.getProperty("backend.url"))
                .basePath("/api/v1")
                .contentType(ContentType.JSON);
    }

    static RequestSpecification adminRequest() {
        return request().header("Authorization", "Basic " + Config.getProperty("admin.token"));
    }

    public static void healthCheck() {
        step("Check API health before start testing", () -> {
            adminRequest().get("/admin/users").then().statusCode(HttpStatus.SC_OK);
        });
    }
}
