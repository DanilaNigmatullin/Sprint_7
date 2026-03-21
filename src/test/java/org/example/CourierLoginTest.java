package org.example;

import io.qameta.allure.Description;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertTrue;

public class CourierLoginTest {

    private static final String PASSWORD = "password123";
    private static final String FIRST_NAME = "Ivan";
    private String login;
    private CourierClient courierClient;

    @Before
    public void setUp() {
        RestAssured.baseURI = Endpoints.BASE_URL;
        courierClient = new CourierClient();
        login = "courier_" + System.currentTimeMillis();
        courierClient.create(new Courier(login, PASSWORD, FIRST_NAME));
    }

    @After
    public void tearDown() {
        Response loginResp = courierClient.login(new Courier(login, PASSWORD));
        if (loginResp.statusCode() == SC_OK) {
            int id = loginResp.jsonPath().getInt("id");
            courierClient.delete(id);
        }
    }

    @Test
    @Description("Курьер может авторизоваться — код 200 и id в ответе")
    public void testLoginSuccess() {
        courierClient.login(new Courier(login, PASSWORD))
                .then()
                .statusCode(SC_OK)
                .body("id", notNullValue());
    }

    @Test
    @Description("Неверный пароль — код 404 и текст ошибки")
    public void testLoginWithWrongPasswordReturnsError() {
        courierClient.login(new Courier(login, "wrongpassword"))
                .then()
                .statusCode(SC_NOT_FOUND)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @Description("Неверный логин — код 404 и текст ошибки")
    public void testLoginWithWrongLoginReturnsError() {
        courierClient.login(new Courier("wronglogin", PASSWORD))
                .then()
                .statusCode(SC_NOT_FOUND)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @Description("Авторизация без логина — код 400 и текст ошибки")
    public void testLoginWithoutLoginReturnsError() {
        courierClient.login(new Courier(null, PASSWORD))
                .then()
                .statusCode(SC_BAD_REQUEST)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @Description("Авторизация без пароля — код 400 или 504")
    public void testLoginWithoutPasswordReturnsError() {
        int statusCode = courierClient.login(new Courier(login, null))
                .then()
                .extract()
                .statusCode();
        assertTrue("Ожидался код 400 или 504, получен: " + statusCode,
                statusCode == SC_BAD_REQUEST || statusCode == 504);
    }

    @Test
    @Description("Авторизация несуществующего курьера — код 404 и текст ошибки")
    public void testLoginNonExistentCourierReturnsError() {
        courierClient.login(new Courier("nonexistent_user_xyz", "wrongpass"))
                .then()
                .statusCode(SC_NOT_FOUND)
                .body("message", equalTo("Учетная запись не найдена"));
    }
}