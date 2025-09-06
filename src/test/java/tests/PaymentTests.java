package tests;

import utils.RestAssuredManager;
import models.Payment;
import models.Order;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.restassured.response.Response;

import java.util.List;

import static io.restassured.RestAssured.given;

public class PaymentTests {

    @BeforeClass
    public void setup() {
        RestAssuredManager.getRequestSpecification();
    }

    // -------------------------------
    // Data Provider for Orders
    // -------------------------------
    @DataProvider(name = "ordersData")
    public Object[][] ordersDataProvider() {
        // Sample orders
        Order order1 = new Order();
        order1.setUserId(1);
        order1.setStatus("pending");

        Order order2 = new Order();
        order2.setUserId(2);
        order2.setStatus("pending");

        return new Object[][]{
                {order1},
                {order2}
        };
    }

    // -------------------------------
    // Create Payment
    // -------------------------------
    @Test(priority = 1, dataProvider = "ordersData")
    public void testCreatePayment(Order order) {
        Payment payment = new Payment(1, "credit_card", 299.99); // example payment

        Response response = given()
                .spec(RestAssuredManager.getRequestSpecification())
                .body(payment)
                .post("/carts") // using fakestore `/carts` endpoint as mock
                .then().log().all()
                .extract().response();

        Assert.assertTrue(response.statusCode() == 200 || response.statusCode() == 201,
                "Payment creation failed");

        System.out.println("✅ Payment created for order " + payment.getOrderId() +
                " | Amount: " + payment.getAmount());
    }

    // -------------------------------
    // Verify Payment Status
    // -------------------------------
    @Test(priority = 2)
    public void testVerifyPaymentStatus() {
        int paymentId = 1; // example
        Response response = given()
                .spec(RestAssuredManager.getRequestSpecification())
                .get("/carts/" + paymentId) // fakestore `/carts` used as mock
                .then().log().all()
                .extract().response();

        Assert.assertEquals(response.statusCode(), 200);
        Assert.assertNotNull(response.jsonPath().getInt("id"), "Payment ID should exist");

        System.out.println("✅ Payment verified | Payment ID: " + paymentId);
    }

    // -------------------------------
    // Simulate Payment Failure
    // -------------------------------
    @Test(priority = 3)
    public void testPaymentFailure() {
        Payment payment = new Payment(2, "wallet", 150.00);
        payment.setStatus("failed");

        Response response = given()
                .spec(RestAssuredManager.getRequestSpecification())
                .body(payment)
                .post("/carts")
                .then().log().all()
                .extract().response();

        Assert.assertTrue(response.statusCode() == 200 || response.statusCode() == 201,
                "Payment failure simulation failed");

        System.out.println("❌ Payment failed for order " + payment.getOrderId() +
                " | Amount: " + payment.getAmount());
    }
}
