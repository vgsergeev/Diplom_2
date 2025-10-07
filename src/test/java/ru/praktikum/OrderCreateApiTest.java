package ru.praktikum;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import net.datafaker.Faker;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import ru.praktikum.baseapimethods.OrderBaseApiMethods;
import ru.praktikum.baseapimethods.UserBaseApiMethods;
import ru.praktikum.pojos.OrderPojo;
import ru.praktikum.pojos.UserPojo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static java.net.HttpURLConnection.*;
import static org.hamcrest.CoreMatchers.*;

public class OrderCreateApiTest extends BaseTest {

    private OrderPojo orderPojo;
    private UserPojo userPojo;
    private final Faker faker = new Faker();

    @Before
    public void setUpTest() {

        //Get 3 random ingredients ids as test data
        List<String> allIngredientsIds = OrderBaseApiMethods
                .getIngredientsList()
                .extract()
                .jsonPath()
                .getList("data._id");
        Collections.shuffle(allIngredientsIds);
        List<String> testIngredientsIds = new ArrayList<>();
        testIngredientsIds.add(allIngredientsIds.get(0));
        testIngredientsIds.add(allIngredientsIds.get(1));
        testIngredientsIds.add(allIngredientsIds.get(2));

        //Create user and get authorization token
        userPojo = new UserPojo();
        userPojo.setEmail(faker.internet().emailAddress())
                .setPassword(faker.internet().password())
                .setName(faker.name().firstName());
        String accessToken = UserBaseApiMethods
                .createUser(userPojo)
                .extract().body().path("accessToken");

        //Transfer test data to the order and set authorization token
        orderPojo = new OrderPojo();
        orderPojo.setIngredients(testIngredientsIds);
        orderPojo.setAccessToken(accessToken);
    }

    @Test
    @DisplayName("Check create order with valid ingredients and authorized user")
    @Description("Проверка успешного создания заказа из валидных ингредиентов авторизованным пользователем")
    public void createOrderAuthorizedUserSuccessCheck() {
        OrderBaseApiMethods
                .createOrder(orderPojo)
                .statusCode(HTTP_OK)
                .body("success", is(true),
                        "order._id", notNullValue());
    }

    @Test
    @DisplayName("Check order belongs to authorized user")
    @Description("Позитивная проверка принадлежности созданного заказа авторизованному пользователю")
    public void orderBelongsToAuthorizedUserSuccessCheck() {
        String userEmailFromResponse = OrderBaseApiMethods
                .createOrder(orderPojo)
                .extract()
                .jsonPath()
                .getString("order.owner.email");
        Assert.assertEquals("Email в заказе и email пользователя не совпадают",
                userPojo.getEmail(), userEmailFromResponse);
    }

    @Test
    @DisplayName("Check create order with unauthorized user")
    @Description("Проверка возврата ошибки при создании заказа неавторизованным пользователем")
    public void createOrderUnauthorizedUserErrorCheck() {
        orderPojo.setAccessToken("");
        OrderBaseApiMethods
                .createOrder(orderPojo)
                .statusCode(HTTP_UNAUTHORIZED)
                .body("success", is(false));
    }

    @Test
    @DisplayName("Check create order without ingredients")
    @Description("Проверка возврата ошибки при создании заказа без ингредиентов")
    public void createOrderWithoutIngredientsErrorCheck() {
        orderPojo.setIngredients(null);
        OrderBaseApiMethods
                .createOrder(orderPojo)
                .statusCode(HTTP_BAD_REQUEST)
                .body("success", is(false),
                        "message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Check create order with invalid hash (a-z) for one of ingredients")
    @Description("Проверка возврата ошибки при создании заказа с неверным хэшем (a-z) одного из ингредиентов")
    public void createOrderWithInvalidHashOneIngredientAZErrorCheck() {
        orderPojo.getIngredients().set(0, faker.regexify("[a-z0-9]{24}"));
        System.out.println(orderPojo.getIngredients());
        OrderBaseApiMethods
                .createOrder(orderPojo)
                .statusCode(HTTP_INTERNAL_ERROR);
    }

    @Test
    @DisplayName("Check create order with invalid hash (a-f) for one of ingredients")
    @Description("Проверка возврата ошибки при создании заказа с неверным хэшем (a-f) одного из ингредиентов")
    public void createOrderWithInvalidHashOneIngredientAFErrorCheck() {
        orderPojo.getIngredients().set(0, faker.regexify("[a-f0-9]{24}"));
        OrderBaseApiMethods
                .createOrder(orderPojo)
                .statusCode(HTTP_INTERNAL_ERROR);
    }

    @Test
    @DisplayName("Check create order with invalid hash (a-f) for all ingredients")
    @Description("Проверка возврата ошибки при создании заказа с неверным хэшем (a-f) всех ингредиентов")
    public void createOrderWithInvalidHashAllIngredientsAFErrorCheck() {
        orderPojo.getIngredients().replaceAll(ignored -> faker.regexify("[a-f0-9]{24}"));
        OrderBaseApiMethods
                .createOrder(orderPojo)
                .statusCode(HTTP_INTERNAL_ERROR);
    }

    @After
    public void tearDown() {
        String accessToken = UserBaseApiMethods
                .loginUser(userPojo)
                .extract().body().path("accessToken");
        if (accessToken != null) {
            userPojo.setAccessToken(accessToken);
            UserBaseApiMethods
                    .deleteUser(userPojo)
                    .statusCode(HTTP_ACCEPTED)
                    .body("success", is(true));
        }
    }

}