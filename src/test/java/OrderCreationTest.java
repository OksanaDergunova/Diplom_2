import io.qameta.allure.junit4.DisplayName;
import models.LoginModel;
import models.OrderModel;
import models.UserModel;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import steps.OrderSteps;
import steps.UserSteps;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;

public class OrderCreationTest extends BaseTest {

    private final OrderSteps orderSteps = new OrderSteps();
    private final UserSteps userSteps = new UserSteps();

    private String testEmail;
    private String testName;
    private String accessToken;

    @Before
    public void setUpUser() {
        // Создаем пользователя перед каждым тестом
        testEmail = getRandomEmail();
        testName = getRandomName();

        UserModel user = new UserModel(testEmail, PASSWORD, testName);
        var registerResponse = userSteps.registerUser(user);
        userSteps.checkRegistrationSuccess(registerResponse);

        LoginModel loginData = new LoginModel(testEmail, PASSWORD);
        var loginResponse = userSteps.loginUser(loginData);
        userSteps.checkLoginSuccess(loginResponse);

        accessToken = loginResponse.path("accessToken");
    }

    @After
    public void tearDown() {
        // Очистка данных после тестов
        if (accessToken != null) {
            userSteps.deleteUser(accessToken);
        }
    }

    // Вспомогательный метод для получения списка валидных ингредиентов
    private List<String> getValidIngredientIds() {
        var response = orderSteps.getIngredients();
        orderSteps.checkIngredientsListSuccess(response);

        String idFirstIng = response.path("data[0]._id");
        String idSecondIng = response.path("data[1]._id");

        List<String> ids = new ArrayList<>();
        ids.add(idFirstIng);
        ids.add(idSecondIng);
        return ids;
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и с ингредиентами")
    public void createOrderWithAuthAndIngredientsTest() {
        List<String> ingredients = getValidIngredientIds();
        OrderModel order = new OrderModel(ingredients);

        var response = orderSteps.createOrder(order, accessToken);
        orderSteps.checkOrderCreationSuccess(response);
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    public void createOrderWithoutAuthTest() {
        List<String> ingredients = getValidIngredientIds();
        OrderModel order = new OrderModel(ingredients);

        var response = orderSteps.createOrder(order, null);
        orderSteps.checkOrderCreationWithoutAuthSuccess(response);
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    public void createOrderWithoutIngredientsTest() {
        OrderModel order = new OrderModel(new ArrayList<>());

        var response = orderSteps.createOrder(order, accessToken);
        orderSteps.checkOrderWithoutIngredientsError(response);
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиентов")
    public void createOrderWithInvalidIngredientHashTest() {
        List<String> invalidIngredients = Arrays.asList("invalid_hash_1", "invalid_hash_2");
        OrderModel order = new OrderModel(invalidIngredients);

        var response = orderSteps.createOrder(order, accessToken);
        orderSteps.checkOrderWithInvalidIngredientsError(response);
    }

    @Test
    @DisplayName("Получение списка ингредиентов")
    public void getIngredientsListTest() {
        var response = orderSteps.getIngredients();
        orderSteps.checkIngredientsListSuccess(response);
    }

    @Test
    @DisplayName("Получение заказов пользователя")
    public void getUserOrdersTest() {
        List<String> ingredients = getValidIngredientIds();
        OrderModel order = new OrderModel(ingredients);
        orderSteps.createOrder(order, accessToken);

        var response = orderSteps.getUserOrders(accessToken);
        orderSteps.checkOrdersListSuccess(response);
    }
}