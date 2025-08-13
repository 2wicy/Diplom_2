package order;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.junit.Test;
import praktikum.BaseTest;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class OrderCreationTest extends BaseTest {

    @Step("Регистрируем пользователя и получаем токен")
    public String registerAndGetToken() {
        String email = "order" + System.currentTimeMillis() + "@yandex.ru";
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
    public void createOrderWithAuth() {
        String token = registerAndGetToken();
        given()
                .header("Authorization", token)
                .header("Content-type", "application/json")
                .body("{\"ingredients\": [\"60d3b41abdacab0026a733c6\"]}")
                .when()
                .post("/orders")
                .then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test
    public void createOrderWithoutAuth() {
        given()
                .header("Content-type", "application/json")
                .body("{\"ingredients\": [\"60d3b41abdacab0026a733c6\"]}")
                .when()
                .post("/orders")
                .then()
                .statusCode(200)
                .body("success", equalTo(true)); // В API это допускается
    }

    @Test
    public void createOrderWithoutIngredients() {
        String token = registerAndGetToken();
        given()
                .header("Authorization", token)
                .header("Content-type", "application/json")
                .body("{\"ingredients\": []}")
                .when()
                .post("/orders")
                .then()
                .statusCode(400)
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    public void createOrderWithInvalidHash() {
        String token = registerAndGetToken();
        given()
                .header("Authorization", token)
                .header("Content-type", "application/json")
                .body("{\"ingredients\": [\"invalidhash\"]}")
                .when()
                .post("/orders")
                .then()
                .statusCode(500);
    }
}