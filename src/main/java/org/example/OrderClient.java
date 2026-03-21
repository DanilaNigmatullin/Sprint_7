package org.example;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class OrderClient {

    @Step("Создать заказ")
    public Response create(Order order) {
        return given()
                .header("Content-type", "application/json")
                .body(order)
                .post(Endpoints.ORDERS);
    }

    @Step("Отменить заказ по track={track}")
    public Response cancel(int track) {
        return given()
                .header("Content-type", "application/json")
                .body("{\"track\": " + track + "}")
                .put(Endpoints.ORDERS_CANCEL);
    }

    @Step("Получить список заказов")
    public Response getList() {
        return given()
                .get(Endpoints.ORDERS);
    }
}