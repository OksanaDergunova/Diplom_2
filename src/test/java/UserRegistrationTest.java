import io.qameta.allure.junit4.DisplayName;
import org.junit.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;

public class UserRegistrationTest extends BaseTest {

    @Test
    @DisplayName("Создание уникального пользователя")
    public void createUniqueUserTest() {
        String email = getRandomEmail();
        String name = getRandomName();

        String registerRequestBody = "{\"email\": \"" + email + "\", \"password\": \"" + PASSWORD + "\", \"name\": \"" + name + "\"}";

        given()
                .header("Content-type", "application/json")
                .body(registerRequestBody)
                .when()
                .post("/api/auth/register")
                .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(email))
                .body("user.name", equalTo(name))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue());
    }

    @Test
    @DisplayName("Создание пользователя, который уже зарегистрирован")
    public void createDuplicateUserTest() {
        String email = getRandomEmail();
        String name = getRandomName();

        // Регистрируем пользователя первый раз
        createUser(email, PASSWORD, name);

        // Пытаемся зарегистрировать того же пользователя второй раз
        String registerRequestBody = "{\"email\": \"" + email + "\", \"password\": \"" + PASSWORD + "\", \"name\": \"" + name + "\"}";

        given()
                .header("Content-type", "application/json")
                .body(registerRequestBody)
                .when()
                .post("/api/auth/register")
                .then()
                .statusCode(403)
                .body("success", equalTo(false));
    }

    @Test
    @DisplayName("Создание пользователя без обязательного поля 'password'")
    public void createUserWithoutRequiredFieldTest() {
        String email = getRandomEmail();
        String name = getRandomName();

        // Отсутствует поле "password"
        String registerRequestBody = "{\"email\": \"" + email + "\", \"name\": \"" + name + "\"}";

        given()
                .header("Content-type", "application/json")
                .body(registerRequestBody)
                .when()
                .post("/api/auth/register")
                .then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", notNullValue());
    }
}