package ru.praktikum.baseapimethods;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.ValidatableResponse;
import ru.praktikum.pojos.UserPojo;

import static ru.praktikum.configconstants.ConfigConstants.*;

public class UserBaseApiMethods {

    @Step("Create user API method")
    public static ValidatableResponse createUser(UserPojo userPojo) {
        return RestAssured.given()
                .body(userPojo)
                .when()
                .post(CREATE_USER_ENDPOINT)
                .then();
    }

    @Step("Login user API method")
    public static ValidatableResponse loginUser(UserPojo userPojo) {
        return RestAssured.given()
                .body(userPojo)
                .when()
                .post(LOGIN_USER_ENDPOINT)
                .then();
    }

    @Step("Delete user API method")
    public static ValidatableResponse deleteUser(UserPojo userPojo) {
        return RestAssured.given()
                .header("Authorization", userPojo.getAccessToken())
                .when()
                .delete(STATUS_USER_ENDPOINT)
                .then();
    }

}