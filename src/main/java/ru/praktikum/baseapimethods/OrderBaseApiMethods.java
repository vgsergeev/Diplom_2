package ru.praktikum.baseapimethods;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.ValidatableResponse;
import ru.praktikum.pojos.OrderPojo;

import static ru.praktikum.configconstants.ConfigConstants.*;

public class OrderBaseApiMethods {

    @Step("Get ingredients list API method")
    public static ValidatableResponse getIngredientsList() {
        return RestAssured.given()
                .when()
                .get(GET_ORDER_LIST_ENDPOINT)
                .then();
    }

    @Step("Create order API method")
    public static ValidatableResponse createOrder(OrderPojo orderPojo) {
        return RestAssured.given()
                .header("Authorization", orderPojo.getAccessToken())
                .body(orderPojo)
                .when()
                .post(CREATE_ORDER_ENDPOINT)
                .then();
    }

}