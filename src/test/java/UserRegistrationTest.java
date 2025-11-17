import io.qameta.allure.junit4.DisplayName;
import models.UserModel;
import org.junit.After;
import org.junit.Test;
import steps.UserSteps;

public class UserRegistrationTest extends BaseTest {

    private final UserSteps userSteps = new UserSteps();
    private String accessToken;

    @After
    public void tearDown() {
        // Очистка данных после теста, если пользователь был создан
        if (accessToken != null) {
            userSteps.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Создание уникального пользователя")
    public void createUniqueUserTest() {
        UserModel user = new UserModel(
                getRandomEmail(),
                PASSWORD,
                getRandomName()
        );

        var response = userSteps.registerUser(user);
        userSteps.checkRegistrationSuccess(response);

        // Сохраняем токен для очистки
        accessToken = response.path("accessToken");
    }

    @Test
    @DisplayName("Создание пользователя, который уже зарегистрирован")
    public void createDuplicateUserTest() {
        UserModel user = new UserModel(
                getRandomEmail(),
                PASSWORD,
                getRandomName()
        );

        var firstResponse = userSteps.registerUser(user);
        userSteps.checkRegistrationSuccess(firstResponse);
        accessToken = firstResponse.path("accessToken");

        // Вторая попытка регистрации с теми же данными
        var secondResponse = userSteps.registerUser(user);
        userSteps.checkDuplicateUserError(secondResponse);
    }

    @Test
    @DisplayName("Создание пользователя без обязательного поля 'password'")
    public void createUserWithoutRequiredFieldTest() {
        UserModel user = new UserModel(
                getRandomEmail(),
                "", // пустой пароль
                getRandomName()
        );

        var response = userSteps.registerUser(user);
        userSteps.checkMissingFieldError(response);
    }

    @Test
    @DisplayName("Создание пользователя без email")
    public void createUserWithoutEmailTest() {
        UserModel user = new UserModel(
                "", // пустой email
                PASSWORD,
                getRandomName()
        );

        var response = userSteps.registerUser(user);
        userSteps.checkMissingFieldError(response);
    }

    @Test
    @DisplayName("Создание пользователя без имени")
    public void createUserWithoutNameTest() {
        UserModel user = new UserModel(
                getRandomEmail(),
                PASSWORD,
                "" //пустое имя
        );

        var response = userSteps.registerUser(user);
        userSteps.checkMissingFieldError(response);
    }
}