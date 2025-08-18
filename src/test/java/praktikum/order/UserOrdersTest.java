package praktikum.order;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.junit.Test;
import praktikum.BaseTest;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class UserOrdersTest extends BaseTest {

    @Step("Регистрируем пользователя и получаем токен")
    public String registerAndGetToken() {
        String email = "getord" + System.currentTimeMillis() + "@yandex.ru";
        ValidatableResponse response = given()
                .header("Content-type", "application/json")
                .body(String.format("{\"email\":\"%s\",\"password\":\"%s\",\"name\":\"%s\"}", email, "password123", "UserTest"))
                .when()
                .post("/auth/register")
                .then()
                .statusCode(200);
        return response.extract().path("accessToken");
    }

    @Test
    public void getOrdersWithAuth() {
        String token = registerAndGetToken();
        given()
                .header("Authorization", token)
                .when()
                .get("/orders")
                .then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test
    public void getOrdersWithoutAuth() {
        given()
                .when()
                .get("/orders")
                .then()
                .statusCode(401)
                .body("message", equalTo("You should be authorised"));
    }
}