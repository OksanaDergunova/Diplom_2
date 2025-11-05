import io.qameta.allure.junit4.DisplayName;
import org.junit.Before;
import org.junit.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.*;

public class UserLoginTest extends BaseTest {

    private String testEmail;
    private String testName;

    @Before
    public void setUpUser() {
        // Генерируем уникальные данные для каждого теста
        testEmail = getRandomEmail();
        testName = getRandomName();

        createUser(testEmail, PASSWORD, testName);
    }

    @Test
    @DisplayName("Вход под существующим пользователем")
    public void loginWithValidCredentialsTest() {
        String loginRequestBody = "{\"email\": \"" + testEmail + "\", \"password\": \"" + PASSWORD + "\"}";

        given()
                .header("Content-type", "application/json")
                .body(loginRequestBody)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("accessToken", startsWith("Bearer "))
                .body("refreshToken", notNullValue())
                .body("user.email", equalTo(testEmail))
                .body("user.name", equalTo(testName));
    }

    @Test
    @DisplayName("Вход с неверным логином и паролем")
    public void loginWithInvalidCredentialsTest() {
        String loginRequestBody = "{\"email\": \"wrong@ya.ru\", \"password\": \"wrongpass\"}";

        given()
                .header("Content-type", "application/json")
                .body(loginRequestBody)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(401)
                .body("success", equalTo(false));
    }
}