package org.example;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class CourierClient {

    @Step("Создать курьера")
    public Response create(Courier courier) {
        return given()
                .header("Content-type", "application/json")
                .body(courier)
                .post(Endpoints.COURIER);
    }

    @Step("Авторизоваться курьером")
    public Response login(Courier courier) {
        return given()
                .header("Content-type", "application/json")
                .body(courier)
                .post(Endpoints.COURIER_LOGIN);
    }

    @Step("Удалить курьера по id={id}")
    public Response delete(int id) {
        return given()
                .delete(Endpoints.COURIER + "/" + id);
    }
}