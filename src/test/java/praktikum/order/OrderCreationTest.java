package praktikum.order;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Test;
import praktikum.BaseTest;

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class OrderCreationTest extends BaseTest {

    private String token; // хранит accessToken для последующего удаления пользователя

    @After
    public void tearDown() {
        if (token != null && !token.isEmpty()) {
            given()
                    .header("Authorization", token)
                    .when()
                    .delete("/auth/user")
                    .then()
                    .statusCode(anyOf(is(202), is(200), is(204))); // бек может вернуть разные 2xx
        }
    }

    @Step("Регистрируем пользователя и получаем accessToken")
    private String registerAndGetToken() {
        String email = "order" + System.currentTimeMillis() + "@yandex.ru";
        ValidatableResponse response = given()
                .header("Content-type", "application/json")
                .body(String.format("{\"email\":\"%s\",\"password\":\"%s\",\"name\":\"%s\"}",
                        email, "password123", "UserTest"))
                .when()
                .post("/auth/register")
                .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue());

        token = response.extract().path("accessToken");
        return token;
    }

    @Step("Получаем {count} валидных id ингредиентов через /ingredients")
    private List<String> getIngredientIds(int count) {
        List<String> all = given()
                .when()
                .get("/ingredients")
                .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .extract()
                .jsonPath()
                .getList("data._id", String.class);

        List<String> result = new ArrayList<>();
        for (int i = 0; i < Math.min(count, all.size()); i++) {
            result.add(all.get(i));
        }
        return result;
    }

    @Step("Создаём тело заказа из списка id")
    private String buildOrderBody(List<String> ids) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"ingredients\":[");
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(ids.get(i)).append("\"");
        }
        sb.append("]}");
        return sb.toString();
    }

    @Test
    public void createOrderWithAuth() {
        String token = registerAndGetToken();
        List<String> ids = getIngredientIds(2); // берём реальные id
        String body = buildOrderBody(ids);

        given()
                .header("Authorization", token)
                .header("Content-type", "application/json")
                .body(body)
                .when()
                .post("/orders")
                .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("name", not(isEmptyOrNullString()))
                .body("order.number", notNullValue());
    }

    @Test
    public void createOrderWithoutAuth() {
        List<String> ids = getIngredientIds(2);
        String body = buildOrderBody(ids);

        given()
                .header("Content-type", "application/json")
                .body(body)
                .when()
                .post("/orders")
                .then()
                .statusCode(200) // сервер реально создаёт заказ без авторизации
                .body("success", equalTo(true))
                .body("name", not(isEmptyOrNullString()))
                .body("order.number", notNullValue());
    }

    @Test
    public void createOrderWithoutIngredients() {
        String token = registerAndGetToken();

        given()
                .header("Authorization", token)
                .header("Content-type", "application/json")
                .body("{\"ingredients\":[]}")
                .when()
                .post("/orders")
                .then()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    public void createOrderWithInvalidHash() {
        String token = registerAndGetToken();

        given()
                .header("Authorization", token)
                .header("Content-type", "application/json")
                .body("{\"ingredients\":[\"invalidhash123\"]}")
                .when()
                .post("/orders")
                .then()
                .statusCode(500); // по документации сервер отвечает 500 на невалидный хеш
    }
}