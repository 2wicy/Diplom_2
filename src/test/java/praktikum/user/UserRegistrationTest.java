package praktikum.user;

import io.qameta.allure.Step;
import org.junit.Test;
import praktikum.BaseTest;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class UserRegistrationTest extends BaseTest {

    @Step("Создаём пользователя с email={email}")
    public void createUser(String email, String password, String name, int expectedStatus, String expectedMessage) {
        given()
                .header("Content-type", "application/json")
                .body(String.format("{\"email\":\"%s\",\"password\":\"%s\",\"name\":\"%s\"}", email, password, name))
                .when()
                .post("/auth/register")
                .then()
                .statusCode(expectedStatus)
                .body("message", expectedMessage == null ? anything() : equalTo(expectedMessage));
    }

    @Test
    public void createUniqueUser() {
        createUser("user" + System.currentTimeMillis() + "@yandex.ru", "password123", "UserTest", 200, null);
    }

    @Test
    public void createExistingUser() {
        String email = "exist" + System.currentTimeMillis() + "@yandex.ru";
        createUser(email, "password123", "UserTest", 200, null);
        createUser(email, "password123", "UserTest", 403, "User already exists");
    }

    @Test
    public void createUserWithoutRequiredField() {
        given()
                .header("Content-type", "application/json")
                .body("{\"email\":\"test@yandex.ru\",\"password\":\"password123\"}")
                .when()
                .post("/auth/register")
                .then()
                .statusCode(403)
                .body("message", containsString("required fields"));
    }
}