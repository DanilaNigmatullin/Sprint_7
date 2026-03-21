package org.example;

import io.qameta.allure.Description;
import io.restassured.RestAssured;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.*;

@RunWith(Parameterized.class)
public class OrderCreateTest {

    private static final String FIRST_NAME = "Ivan";
    private static final String LAST_NAME = "Ivanov";
    private static final String ADDRESS = "Moscow";
    private static final int METRO_STATION = 4;
    private static final String PHONE = "+7 800 355 35 35";
    private static final int RENT_TIME = 5;
    private static final String DELIVERY_DATE = "2024-06-06";
    private static final String COMMENT = "test";

    private final List<String> color;
    private OrderClient orderClient;
    private int track;

    public OrderCreateTest(List<String> color) {
        this.color = color;
    }

    @Parameterized.Parameters(name = "Цвет: {0}")
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][]{
                {List.of("BLACK")},
                {List.of("GREY")},
                {List.of("BLACK", "GREY")},
                {List.of()}
        });
    }

    @Before
    public void setUp() {
        RestAssured.baseURI = Endpoints.BASE_URL;
        orderClient = new OrderClient();
    }

    @After
    public void tearDown() {
        if (track != 0) {
            orderClient.cancel(track);
        }
    }

    @Test
    @Description("Создание заказа с цветом — код 201 и track в ответе")
    public void testCreateOrderWithColor() {
        Order order = new Order(
                FIRST_NAME, LAST_NAME, ADDRESS, METRO_STATION,
                PHONE, RENT_TIME, DELIVERY_DATE, COMMENT, color
        );
        track = orderClient.create(order)
                .then()
                .statusCode(SC_CREATED)
                .body("track", notNullValue())
                .extract()
                .jsonPath()
                .getInt("track");
    }
}