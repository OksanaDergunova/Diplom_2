package steps;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;
import static config.Endpoints.*;
import static org.hamcrest.Matchers.*;
import static org.apache.http.HttpStatus.*;

public class OrderSteps {

    @Step("Создание заказа")
    public Response createOrder(Object orderData, String accessToken) {
        if (accessToken != null && !accessToken.isEmpty()) {
            return given()
                    .header("Authorization", accessToken)
                    .contentType("application/json")
                    .body(orderData)
                    .when()
                    .post(ORDERS);
        } else {
            return given()
                    .contentType("application/json")
                    .body(orderData)
                    .when()
                    .post(ORDERS);
        }
    }

    @Step("Получение заказов пользователя")
    public Response getUserOrders(String accessToken) {
        return given()
                .header("Authorization", accessToken)
                .when()
                .get(ORDERS);
    }

    @Step("Получение списка ингредиентов")
    public Response getIngredients() {
        return given()
                .when()
                .get(INGREDIENTS);
    }

    // Проверки для создания заказа
    @Step("Проверка успешного создания заказа")
    public void checkOrderCreationSuccess(Response response) {
        response.then()
                .statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("order.number", notNullValue())
                .body("name", notNullValue());
    }

    @Step("Проверка успешного создания заказа без авторизации")
    public void checkOrderCreationWithoutAuthSuccess(Response response) {
        response.then()
                .statusCode(SC_OK)
                .body("success", equalTo(true));
    }

    @Step("Проверка ошибки при создании заказа без ингредиентов")
    public void checkOrderWithoutIngredientsError(Response response) {
        response.then()
                .statusCode(SC_BAD_REQUEST)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Step("Проверка ошибки при создании заказа с неверным хешем ингредиентов")
    public void checkOrderWithInvalidIngredientsError(Response response) {
        response.then()
                .statusCode(SC_INTERNAL_SERVER_ERROR);
    }

    @Step("Проверка получения списка ингредиентов")
    public void checkIngredientsListSuccess(Response response) {
        response.then()
                .statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("data", notNullValue())
                .body("data.size()", greaterThan(0));
    }

    @Step("Проверка получения списка заказов")
    public void checkOrdersListSuccess(Response response) {
        response.then()
                .statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("orders", notNullValue());
    }

}