package ru.praktikum;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import net.datafaker.Faker;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.praktikum.baseapimethods.UserBaseApiMethods;
import ru.praktikum.pojos.UserPojo;

import static java.net.HttpURLConnection.*;
import static org.hamcrest.CoreMatchers.*;

public class UserCreateApiTest extends BaseTest {

    private UserPojo userPojo;
    private final Faker faker = new Faker();

    @Before
    public void setUpTest() {
        userPojo = new UserPojo();
        userPojo.setEmail(faker.internet().emailAddress())
                .setPassword(faker.internet().password())
                .setName(faker.name().firstName());
    }

    @Test
    @DisplayName("Check create new unique user status code and body")
    @Description("Проверка успешного создания нового уникального пользователя")
    public void createUserSuccessCheck() {
        UserBaseApiMethods
                .createUser(userPojo)
                .statusCode(HTTP_OK)
                .body("success", is(true));
    }

    @Test
    @DisplayName("Check error create duplicant user")
    @Description("Проверка возврата ошибки при создании дубля пользователя с уже имеющимися данными")
    public void createDuplicantUserErrorCheck() {
        UserBaseApiMethods
                .createUser(userPojo);
        UserBaseApiMethods
                .createUser(userPojo)
                .statusCode(HTTP_FORBIDDEN)
                .body("success", is(false),
                        "message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Check error create user without email")
    @Description("Проверка возврата ошибки при создании пользователя без email")
    public void createUserWithoutEmailErrorCheck() {
        UserBaseApiMethods
                .createUser(userPojo.setEmail(null))
                .statusCode(HTTP_FORBIDDEN)
                .body("success", is(false),
                        "message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Check error create user without password")
    @Description("Проверка возврата ошибки при создании пользователя без пароля")
    public void createUserWithoutPasswordErrorCheck() {
        UserBaseApiMethods
                .createUser(userPojo.setPassword(null))
                .statusCode(HTTP_FORBIDDEN)
                .body("success", is(false),
                        "message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Check error create user without name")
    @Description("Проверка возврата ошибки при создании пользователя без имени")
    public void createUserWithoutNameErrorCheck() {
        UserBaseApiMethods
                .createUser(userPojo.setName(null))
                .statusCode(HTTP_FORBIDDEN)
                .body("success", is(false),
                        "message", equalTo("Email, password and name are required fields"));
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