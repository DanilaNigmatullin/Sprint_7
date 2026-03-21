package org.example;

import io.qameta.allure.Description;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.*;

public class CourierCreateTest {

    private static final String PASSWORD = "password123";
    private static final String FIRST_NAME = "Ivan";
    private String login;
    private CourierClient courierClient;

    @Before
    public void setUp() {
        RestAssured.baseURI = Endpoints.BASE_URL;
        courierClient = new CourierClient();
        login = "courier_" + System.currentTimeMillis();
    }

    @After
    public void tearDown() {
        Courier courier = new Courier(login, PASSWORD);
        Response loginResp = courierClient.login(courier);
        if (loginResp.statusCode() == SC_OK) {
            int id = loginResp.jsonPath().getInt("id");
            courierClient.delete(id);
        }
    }

    @Test
    @Description("Курьера можно создать — код 201 и ok: true")
    public void testCreateCourierSuccess() {
        courierClient.create(new Courier(login, PASSWORD, FIRST_NAME))
                .then()
                .statusCode(SC_CREATED)
                .body("ok", equalTo(true));
    }

    @Test
    @Description("Нельзя создать двух одинаковых курьеров — код 409 и текст ошибки")
    public void testCreateDuplicateCourierReturnsError() {
        courierClient.create(new Courier(login, PASSWORD, FIRST_NAME));
        courierClient.create(new Courier(login, PASSWORD, FIRST_NAME))
                .then()
                .statusCode(SC_CONFLICT)
                .body("message", equalTo("Этот логин уже используется. Попробуйте другой."));
    }

    @Test
    @Description("Нельзя создать курьера без логина — код 400 и текст ошибки")
    public void testCreateCourierWithoutLoginReturnsError() {
        courierClient.create(new Courier(null, PASSWORD, FIRST_NAME))
                .then()
                .statusCode(SC_BAD_REQUEST)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @Description("Нельзя создать курьера без пароля — код 400 и текст ошибки")
    public void testCreateCourierWithoutPasswordReturnsError() {
        courierClient.create(new Courier(login, null, FIRST_NAME))
                .then()
                .statusCode(SC_BAD_REQUEST)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }
}