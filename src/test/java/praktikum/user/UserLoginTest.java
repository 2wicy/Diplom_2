package praktikum.user;

import io.qameta.allure.Step;
import org.junit.Test;
import praktikum.BaseTest;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class UserLoginTest extends BaseTest {

    @Step("Логинимся с email={email}")
    public void login(String email, String password, int expectedStatus, String expectedMessage) {
        given()
                .header("Content-type", "application/json")
                .body(String.format("{\"email\":\"%s\",\"password\":\"%s\"}", email, password))
                .when()
                .post("/auth/login")
                .then()
                .statusCode(expectedStatus)
                .body("message", expectedMessage == null ? anything() : equalTo(expectedMessage));
    }

    @Test
    public void loginWithValidUser() {
        String email = "user" + System.currentTimeMillis() + "@yandex.ru";
        given()
                .header("Content-type", "application/json")
                .body(String.format("{\"email\":\"%s\",\"password\":\"%s\",\"name\":\"%s\"}", email, "password123", "UserTest"))
                .post("/auth/register");

        login(email, "password123", 200, null);
    }

    @Test
    public void loginWithInvalidCredentials() {
        login("fakeuser@yandex.ru", "wrongpass", 401, "email or password are incorrect");
    }
}