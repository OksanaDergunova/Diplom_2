package steps;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.LoginModel;
import models.UserModel;

import static io.restassured.RestAssured.given;
import static config.Endpoints.*;
import static org.hamcrest.Matchers.*;
import static org.apache.http.HttpStatus.*;

public class UserSteps {

    @Step("Регистрация пользователя")
    public Response registerUser(UserModel user) {
        return given()
                .contentType("application/json")
                .body(user)
                .when()
                .post(REGISTER);
    }

    @Step("Логин пользователя")
    public Response loginUser(LoginModel loginData) {
        return given()
                .contentType("application/json")
                .body(loginData)
                .when()
                .post(LOGIN);
    }

    @Step("Удаление пользователя")
    public void deleteUser(String accessToken) {
            given()
                .header("Authorization", accessToken)
                .when()
                .delete(USER);
    }

    // Проверки для регистрации
    @Step("Проверка успешной регистрации")
    public void checkRegistrationSuccess(Response response) {
        response.then()
                .statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("user.email", notNullValue())
                .body("user.name", notNullValue())
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue());
    }

    @Step("Проверка ошибки при создании дубликата пользователя")
    public void checkDuplicateUserError(Response response) {
        response.then()
                .statusCode(SC_FORBIDDEN)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));
    }

    @Step("Проверка ошибки при отсутствии обязательных полей")
    public void checkMissingFieldError(Response response) {
        response.then()
                .statusCode(SC_FORBIDDEN)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    // Проверки для логина
    @Step("Проверка успешного логина")
    public void checkLoginSuccess(Response response) {
        response.then()
                .statusCode(SC_OK)
                .body("success", equalTo(true))
                .body("accessToken", startsWith("Bearer "))
                .body("refreshToken", notNullValue())
                .body("user.email", notNullValue())
                .body("user.name", notNullValue());
    }

    @Step("Проверка ошибки при неверных учетных данных")
    public void checkInvalidCredentialsError(Response response) {
        response.then()
                .statusCode(SC_UNAUTHORIZED)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }

}