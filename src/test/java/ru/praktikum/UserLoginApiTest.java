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

public class UserLoginApiTest extends BaseTest {

    private UserPojo userPojo;
    private UserPojo errorUserPojo;
    private final Faker faker = new Faker();

    @Before
    public void setUpTest() {
        userPojo = new UserPojo();
        errorUserPojo = new UserPojo();
        userPojo.setEmail(faker.internet().emailAddress())
                .setPassword(faker.internet().password())
                .setName(faker.name().firstName());
        UserBaseApiMethods
                .createUser(userPojo);
    }

    @Test
    @DisplayName("Check login user status code and body")
    @Description("Проверка успешной авторизации пользователя")
    public void loginUserSuccessCheck() {
        UserBaseApiMethods
                .loginUser(userPojo)
                .statusCode(HTTP_OK)
                .body("success", is(true));
    }

    @Test
    @DisplayName("Check error login user with invalid email and password")
    @Description("Проверка возврата ошибки при авторизации пользователя с неверным email и неверным паролем")
    public void loginUserWithInvalidEmailAndPasswordErrorCheck() {
        UserBaseApiMethods
                .loginUser(errorUserPojo
                        .setEmail(faker.internet().emailAddress())
                        .setPassword(faker.internet().password()))
                .statusCode(HTTP_UNAUTHORIZED)
                .body("success", is(false),
                        "message", equalTo("email or password are incorrect"));
    }

    @Test
    @DisplayName("Check error login user with invalid email and valid password")
    @Description("Проверка возврата ошибки при авторизации пользователя с неверным email и верным паролем")
    public void loginUserWithInvalidEmailAndValidPasswordErrorCheck() {
        UserBaseApiMethods
                .loginUser(errorUserPojo
                        .setEmail(faker.internet().emailAddress())
                        .setPassword(userPojo.getPassword()))
                .statusCode(HTTP_UNAUTHORIZED)
                .body("success", is(false),
                        "message", equalTo("email or password are incorrect"));
    }

    @Test
    @DisplayName("Check error login user with valid email and invalid password")
    @Description("Проверка возврата ошибки при авторизации пользователя с верным email и неверным паролем")
    public void loginUserWithValidEmailAndInvalidPasswordErrorCheck() {
        UserBaseApiMethods
                .loginUser(errorUserPojo
                        .setEmail(userPojo.getEmail())
                        .setPassword(faker.internet().password()))
                .statusCode(HTTP_UNAUTHORIZED)
                .body("success", is(false),
                        "message", equalTo("email or password are incorrect"));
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