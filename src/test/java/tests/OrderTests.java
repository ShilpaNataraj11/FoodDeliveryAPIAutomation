package tests;

import utils.RestAssuredManager;
import models.User;
import models.Restaurant;
import models.Menu;
import models.Order;
import models.OrderItem;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.restassured.response.Response;
import java.io.FileReader;
import java.util.List;
import java.util.Optional;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import static io.restassured.RestAssured.given;

public class OrderTests {

    private List<Restaurant> restaurants;
    private List<Menu> menus;

    @BeforeClass
    public void setup() throws Exception {
        RestAssuredManager.getRequestSpecification();

        ObjectMapper mapper = new ObjectMapper();

        // Load restaurants
        restaurants = mapper.readValue(
                new FileReader("src/test/resources/testdata/restaurants.json"),
                new TypeReference<List<Restaurant>>() {}
        );

        // Load menus
        menus = mapper.readValue(
                new FileReader("src/test/resources/testdata/menu.json"),
                new TypeReference<List<Menu>>() {}
        );
    }

    // -------------------------------
    // Data Provider for users
    // -------------------------------
    @DataProvider(name = "userData")
    public Object[][] userDataProvider() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        List<User> users = mapper.readValue(
                new FileReader("src/test/resources/testdata/users.json"),
                new TypeReference<List<User>>() {}
        );

        Object[][] data = new Object[users.size()][1];
        for (int i = 0; i < users.size(); i++) data[i][0] = users.get(i);
        return data;
    }

    // -------------------------------
    // Create Order
    // -------------------------------
    @Test(priority = 1, dataProvider = "userData")
    public void testCreateOrder(User user) {
        Restaurant restaurant = restaurants.get(0);
        Optional<Menu> menuOpt = menus.stream()
                .filter(m -> m.getRestaurantId() == restaurant.getId())
                .findFirst();

        Assert.assertTrue(menuOpt.isPresent(), "Menu should exist for restaurant " + restaurant.getName());

        Menu.Item item = menuOpt.get().getItems().stream()
                .filter(Menu.Item::isAvailable)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No available menu item"));

        // Create Order object
        OrderItem orderItem = new OrderItem(item.getId(), 2);
        Order order = new Order(user.getId(), List.of(orderItem));

        Response response = given()
                .spec(RestAssuredManager.getRequestSpecification())
                .body(order)
                .post("/carts")
                .then().log().all()
                .extract().response();

        Assert.assertEquals(response.statusCode(), 201);
        int orderId = response.jsonPath().getInt("id");
        Assert.assertTrue(orderId > 0, "Order ID should be returned");

        System.out.println("✅ Order created for user " + user.getEmail() + " | Order ID: " + orderId);
    }

    // -------------------------------
    // Modify Order
    // -------------------------------
    @Test(priority = 2, dataProvider = "userData")
    public void testModifyOrder(User user) {
        int orderId = 1; // Example order ID
        OrderItem updatedItem = new OrderItem(1, 3); // update quantity
        Order updatedOrder = new Order(user.getId(), List.of(updatedItem));

        Response response = given()
                .spec(RestAssuredManager.getRequestSpecification())
                .body(updatedOrder)
                .put("/carts/" + orderId)
                .then().log().all()
                .extract().response();

        Assert.assertEquals(response.statusCode(), 200);
        System.out.println("✅ Order modified for Order ID: " + orderId);
    }

    // -------------------------------
    // Cancel Order
    // -------------------------------
    @Test(priority = 3)
    public void testCancelOrder() {
        int orderId = 1; // Example order ID
        Order cancelOrder = new Order();
        cancelOrder.setStatus("cancelled");

        Response response = given()
                .spec(RestAssuredManager.getRequestSpecification())
                .body(cancelOrder)
                .put("/carts/" + orderId)
                .then().log().all()
                .extract().response();

        Assert.assertEquals(response.statusCode(), 200);
        System.out.println("✅ Order cancelled | Order ID: " + orderId);
    }

    // -------------------------------
    // Track Order Status
    // -------------------------------
    @Test(priority = 4)
    public void testTrackOrder() {
        int orderId = 1; // Example order ID

        Response response = given()
                .spec(RestAssuredManager.getRequestSpecification())
                .get("/carts/" + orderId)
                .then().log().all()
                .extract().response();

        Assert.assertEquals(response.statusCode(), 200);
        Assert.assertNotNull(response.jsonPath().getInt("id"), "Order ID should exist");

        System.out.println("✅ Order tracked | Order ID: " + orderId);
    }
}
