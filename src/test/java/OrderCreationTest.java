import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;

public class OrderCreationTest extends BaseTest {

    private String testEmail;
    private String testName;
    private String accessToken;

    @Before
    public void setUpUser() {
        // Генерируем уникальные данные и регистрируем пользователя перед каждым тестом
        testEmail = getRandomEmail();
        testName = getRandomName();

        createUser(testEmail, PASSWORD, testName);
        accessToken = getUserAccessToken(testEmail, PASSWORD);
    }

    // Вспомогательный метод для получения списка ингредиентов
    private List<String> getIngredientIds() {
        Response response = given()
                .get("/api/ingredients")
                .then()
                .extract().response();

        // Извлекаем _id первых двух ингредиентов из ответа
        String id1 = response.path("data[0]._id");
        String id2 = response.path("data[1]._id");

        List<String> ids = new ArrayList<>();
        ids.add(id1);
        ids.add(id2);
        return ids;
    }

    // Вспомогательный метод для получения accessToken
    private String getUserAccessToken(String email, String password) {
        String loginRequestBody = String.format(
                "{\"email\": \"%s\", \"password\": \"%s\"}",
                email, password
        );

        Response response = given()
                .header("Content-type", "application/json")
                .body(loginRequestBody)
                .post("/api/auth/login");

        return response.path("accessToken");
    }

    // Вспомогательный метод для создания JSON тела заказа
    private String createOrderRequestBody(List<String> ingredients) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"ingredients\": [");
        for (int i = 0; i < ingredients.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append("\"").append(ingredients.get(i)).append("\"");
        }
        sb.append("]}");
        return sb.toString();
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и с ингредиентами")
    public void createOrderWithAuthAndIngredientsTest() {
        List<String> ingredients = getIngredientIds();
        String orderRequestBody = createOrderRequestBody(ingredients);

        given()
                .header("Content-type", "application/json")
                .header("Authorization", accessToken)
                .body(orderRequestBody)
                .when()
                .post("/api/orders")
                .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("order.number", notNullValue())
                .body("name", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    public void createOrderWithoutAuthTest() {
        List<String> ingredients = getIngredientIds();
        String orderRequestBody = createOrderRequestBody(ingredients);

        given()
                .header("Content-type", "application/json")
                .body(orderRequestBody)
                .when()
                .post("/api/orders")
                .then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    public void createOrderWithoutIngredientsTest() {
        // Тело запроса с пустым массивом ингредиентов
        String orderRequestBody = "{\"ingredients\": []}";

        given()
                .header("Content-type", "application/json")
                .header("Authorization", accessToken)
                .body(orderRequestBody)
                .when()
                .post("/api/orders")
                .then()
                .statusCode(400) // Bad Request
                .body("success", equalTo(false));
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиентов")
    public void createOrderWithInvalidIngredientHashTest() {
        // Используем заведомо неверные хеши
        List<String> invalidIngredients = Arrays.asList("invalid_hash_1", "invalid_hash_2");
        String orderRequestBody = createOrderRequestBody(invalidIngredients);

        given()
                .header("Content-type", "application/json")
                .header("Authorization", accessToken)
                .body(orderRequestBody)
                .when()
                .post("/api/orders")
                .then()
                .statusCode(500);
    }
}