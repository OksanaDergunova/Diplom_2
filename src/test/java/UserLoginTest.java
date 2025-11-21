import io.qameta.allure.junit4.DisplayName;
import models.LoginModel;
import models.UserModel;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import steps.UserSteps;

public class UserLoginTest extends BaseTest {

    private final UserSteps userSteps = new UserSteps();
    private String testEmail;
    private String testName;
    private String accessToken;

    @Before
    public void setUpUser() {
        testEmail = getRandomEmail();
        testName = getRandomName();

        UserModel user = new UserModel(testEmail, PASSWORD, testName);
        var response = userSteps.registerUser(user);
        userSteps.checkRegistrationSuccess(response);
        accessToken = response.path("accessToken");
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            userSteps.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Вход под существующим пользователем")
    public void loginWithValidCredentialsTest() {
        LoginModel loginData = new LoginModel(testEmail, PASSWORD);

        var response = userSteps.loginUser(loginData);
        userSteps.checkLoginSuccess(response);
    }

    @Test
    @DisplayName("Вход с неверным логином и паролем")
    public void loginWithInvalidCredentialsTest() {
        LoginModel loginData = new LoginModel("wrong@ya.ru", "wrongpass");

        var response = userSteps.loginUser(loginData);
        userSteps.checkInvalidCredentialsError(response);
    }

    @Test
    @DisplayName("Вход с неверным паролем")
    public void loginWithWrongPasswordTest() {
        LoginModel loginData = new LoginModel(testEmail, "wrongpassword");

        var response = userSteps.loginUser(loginData);
        userSteps.checkInvalidCredentialsError(response);
    }

    @Test
    @DisplayName("Вход с неверным логином")
    public void loginWithWrongEmailTest() {
        LoginModel loginData = new LoginModel("wrongemail", PASSWORD);

        var response = userSteps.loginUser(loginData);
        userSteps.checkInvalidCredentialsError(response);
    }

    @Test
    @DisplayName("Вход без email")
    public void loginWithoutEmailTest() {
        LoginModel loginData = new LoginModel("", PASSWORD);

        var response = userSteps.loginUser(loginData);
        userSteps.checkInvalidCredentialsError(response);
    }

    @Test
    @DisplayName("Вход без пароля")
    public void loginWithoutPasswordTest() {
        LoginModel loginData = new LoginModel(testEmail, "");

        var response = userSteps.loginUser(loginData);
        userSteps.checkInvalidCredentialsError(response);
    }
}