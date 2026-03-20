package org.example;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertTrue;

public class CourierLoginTest {

    private static final String BASE_URL = "https://qa-scooter.praktikum-services.ru";
    private static final String PASSWORD = "password123";
    private static final String FIRST_NAME = "Ivan";
    private String login;

    @Before
    public void setUp() {
        RestAssured.baseURI = BASE_URL;
        login = "courier_" + System.currentTimeMillis();
        Courier courier = new Courier(login, PASSWORD, FIRST_NAME);
        given()
                .header("Content-type", "application/json")
                .body(courier)
                .post("/api/v1/courier");
    }

    @After
    public void tearDown() {
        deleteCourier(login, PASSWORD);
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

    @Step("Отправить запрос на логин курьера: логин={login}")
    private Response loginCourier(String login, String password) {
        Courier courier = new Courier(login, password);
        return given()
                .header("Content-type", "application/json")
                .body(courier)
                .post("/api/v1/courier/login");
    }

    @Test
    @Step("Проверка: курьер может авторизоваться — код 200")
    public void testLoginSuccess() {
        loginCourier(login, PASSWORD)
                .then()
                .statusCode(200);
    }

    @Test
    @Step("Проверка: успешный логин возвращает id")
    public void testLoginReturnsId() {
        loginCourier(login, PASSWORD)
                .then()
                .body("id", notNullValue());
    }

    @Test
    @Step("Проверка: неверный пароль возвращает ошибку — код 404")
    public void testLoginWithWrongPasswordReturnsError() {
        loginCourier(login, "wrongpassword")
                .then()
                .statusCode(404)
                .body("message", notNullValue());
    }

    @Test
    @Step("Проверка: неверный логин возвращает ошибку — код 404")
    public void testLoginWithWrongLoginReturnsError() {
        loginCourier("wronglogin", PASSWORD)
                .then()
                .statusCode(404)
                .body("message", notNullValue());
    }

    @Test
    @Step("Проверка: авторизация без логина возвращает ошибку — код 400")
    public void testLoginWithoutLoginReturnsError() {
        Courier courier = new Courier(null, PASSWORD);
        given()
                .header("Content-type", "application/json")
                .body(courier)
                .post("/api/v1/courier/login")
                .then()
                .statusCode(400)
                .body("message", notNullValue());
    }

    @Test
    @Step("Проверка: авторизация без пароля возвращает ошибку — код 400 или 504")
    public void testLoginWithoutPasswordReturnsError() {
        Courier courier = new Courier(login, null);
        int statusCode = given()
                .header("Content-type", "application/json")
                .body(courier)
                .post("/api/v1/courier/login")
                .then()
                .extract()
                .statusCode();
        assertTrue("Ожидался код 400 или 504, получен: " + statusCode,
                statusCode == 400 || statusCode == 504);
    }

    @Test
    @Step("Проверка: авторизация несуществующего курьера — код 404")
    public void testLoginNonExistentCourierReturnsError() {
        loginCourier("nonexistent_user_xyz", "wrongpass")
                .then()
                .statusCode(404)
                .body("message", notNullValue());
    }
}