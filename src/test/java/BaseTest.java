import io.restassured.RestAssured;
import org.junit.Before;
import java.util.UUID;

import static io.restassured.RestAssured.given;

public class BaseTest {

    @Before
    public void setUp() {
        RestAssured.baseURI = "https://stellarburgers.education-services.ru";
    }

    protected String getRandomEmail() {
        return "test-" + UUID.randomUUID() + "@yandex.ru";
    }

    protected String getRandomName() {
        return "User-" + UUID.randomUUID();
    }

    protected final String PASSWORD = "password";

    // Метод для регистрации пользователя
    protected void createUser(String email, String password, String name) {
        String registerRequestBody = String.format(
                "{\"email\": \"%s\", \"password\": \"%s\", \"name\": \"%s\"}",
                email, password, name
        );

        given()
                .header("Content-type", "application/json")
                .body(registerRequestBody)
                .when()
                .post("/api/auth/register")
                .then()
                .statusCode(200);
    }
}