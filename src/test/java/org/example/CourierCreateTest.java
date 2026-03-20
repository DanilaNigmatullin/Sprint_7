package org.example;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class CourierCreateTest {

    private static final String BASE_URL = "https://qa-scooter.praktikum-services.ru";
    private static final String PASSWORD = "password123";
    private static final String FIRST_NAME = "Ivan";
    private String login;

    @Before
    public void setUp() {
        RestAssured.baseURI = BASE_URL;
        login = "courier_" + System.currentTimeMillis();
    }

    @After
    public void tearDown() {
        deleteCourier(login, PASSWORD);
    }

    @Step("Отправить запрос на создание курьера: логин={login}")
    private Response createCourier(String login, String password, String firstName) {
        Courier courier = new Courier(login, password, firstName);
        return given()
                .header("Content-type", "application/json")
                .body(courier)
                .post("/api/v1/courier");
    }

    @Step("Удалить курьера: логин={login}")
    private void deleteCourier(String login, String password) {
        Courier courier = new Courier(login, password);
        Response loginResp = given()
                .header("Content-type", "application/json")
                .body(courier)
                .post("/api/v1/courier/login");
        if (loginResp.statusCode() == 200) {
            int id = loginResp.jsonPath().getInt("id");
            given().delete("/api/v1/courier/" + id);
        }
    }

    @Test
    @Step("Проверка: курьера можно создать — код 201")
    public void testCreateCourierSuccess() {
        createCourier(login, PASSWORD, FIRST_NAME)
                .then()
                .statusCode(201);
    }

    @Test
    @Step("Проверка: успешный запрос возвращает ok: true")
    public void testCreateCourierReturnsOkTrue() {
        createCourier(login, PASSWORD, FIRST_NAME)
                .then()
                .body("ok", equalTo(true));
    }

    @Test
    @Step("Проверка: нельзя создать двух одинаковых курьеров — код 409")
    public void testCreateDuplicateCourierReturnsError() {
        createCourier(login, PASSWORD, FIRST_NAME);
        createCourier(login, PASSWORD, FIRST_NAME)
                .then()
                .statusCode(409)
                .body("message", notNullValue());
    }

    @Test
    @Step("Проверка: нельзя создать курьера без логина — код 400")
    public void testCreateCourierWithoutLoginReturnsError() {
        Courier courier = new Courier(null, PASSWORD, FIRST_NAME);
        given()
                .header("Content-type", "application/json")
                .body(courier)
                .post("/api/v1/courier")
                .then()
                .statusCode(400)
                .body("message", notNullValue());
    }

    @Test
    @Step("Проверка: нельзя создать курьера без пароля — код 400")
    public void testCreateCourierWithoutPasswordReturnsError() {
        Courier courier = new Courier(login, null, FIRST_NAME);
        given()
                .header("Content-type", "application/json")
                .body(courier)
                .post("/api/v1/courier")
                .then()
                .statusCode(400)
                .body("message", notNullValue());
    }
}