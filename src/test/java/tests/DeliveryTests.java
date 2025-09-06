package tests;

import utils.RestAssuredManager;
import models.DeliveryStatus;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import io.restassured.response.Response;

import java.util.List;
import java.io.FileReader;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import static io.restassured.RestAssured.given;

public class DeliveryTests {

    private List<DeliveryStatus> deliveries;

    @BeforeClass
    public void setup() throws Exception {
        RestAssuredManager.getRequestSpecification();

        // Load delivery test data from JSON
        ObjectMapper mapper = new ObjectMapper();
        deliveries = mapper.readValue(
                new FileReader("src/test/resources/testdata/delivery.json"),
                new TypeReference<List<DeliveryStatus>>() {}
        );
    }

    // -------------------------------
    // Fetch Delivery Status
    // -------------------------------
    @Test(priority = 1)
    public void testFetchDeliveryStatus() {
        for (DeliveryStatus delivery : deliveries) {
            Response response = given()
                    .spec(RestAssuredManager.getRequestSpecification())
                    .get("/carts/" + delivery.getOrderId())  // using fakestore `/carts` as mock
                    .then().log().all()
                    .extract().response();

            Assert.assertEquals(response.statusCode(), 200);
            System.out.println("✅ Delivery fetched for Order ID: " + delivery.getOrderId());
        }
    }

    // -------------------------------
    // Update Delivery Status
    // -------------------------------
    @Test(priority = 2)
    public void testUpdateDeliveryStatus() {
        DeliveryStatus delivery = deliveries.get(0);
        delivery.setStatus("on_the_way");
        delivery.setCurrentLocation("Downtown, City");

        Response response = given()
                .spec(RestAssuredManager.getRequestSpecification())
                .body(delivery)
                .put("/carts/" + delivery.getOrderId())  // fakestore `/carts` as mock
                .then().log().all()
                .extract().response();

        Assert.assertEquals(response.statusCode(), 200);
        System.out.println("✅ Delivery updated | Order ID: " + delivery.getOrderId() +
                " | Status: " + delivery.getStatus());
    }

    // -------------------------------
    // Verify Delivery Person Location
    // -------------------------------
    @Test(priority = 3)
    public void testVerifyDeliveryLocation() {
        DeliveryStatus delivery = deliveries.get(0);

        Response response = given()
                .spec(RestAssuredManager.getRequestSpecification())
                .get("/carts/" + delivery.getOrderId())
                .then().log().all()
                .extract().response();

        String location = response.jsonPath().getString("currentLocation");
        Assert.assertNotNull(location, "Delivery location should be present");

        System.out.println("✅ Delivery location verified | Order ID: " + delivery.getOrderId() +
                " | Location: " + location);
    }
}
