package praktikum.user;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.junit.Test;
import praktikum.BaseTest;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class UserUpdateTest extends BaseTest {

    @Step("Регистрируем пользователя и получаем accessToken")
    public String registerAndGetToken() {
        String email = "upd" + System.currentTimeMillis() + "@yandex.ru";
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
    public void updateUserWithAuth() {
        String token = registerAndGetToken();
        given()
                .header("Authorization", token)
                .header("Content-type", "application/json")
                .body("{\"name\":\"NewName\"}")
                .when()
                .patch("/auth/user")
                .then()
                .statusCode(200)
                .body("user.name", equalTo("NewName"));
    }

    @Test
    public void updateUserWithoutAuth() {
        given()
                .header("Content-type", "application/json")
                .body("{\"name\":\"NewName\"}")
                .when()
                .patch("/auth/user")
                .then()
                .statusCode(401)
                .body("message", equalTo("You should be authorised"));
    }
}