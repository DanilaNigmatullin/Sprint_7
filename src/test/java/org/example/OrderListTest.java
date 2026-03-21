package org.example;

import io.qameta.allure.Description;
import io.restassured.RestAssured;
import org.junit.Before;
import org.junit.Test;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.Matchers.*;

public class OrderListTest {

    private OrderClient orderClient;

    @Before
    public void setUp() {
        RestAssured.baseURI = Endpoints.BASE_URL;
        orderClient = new OrderClient();
    }

    @Test
    @Description("Список заказов возвращается в теле ответа — код 200")
    public void testGetOrderListReturnsOrders() {
        orderClient.getList()
                .then()
                .statusCode(SC_OK)
                .body("orders", notNullValue());
    }
}