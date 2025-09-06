package tests;

import utils.RestAssuredManager;
import models.User;
import models.Restaurant;
import models.Menu;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.restassured.response.Response;
import java.io.FileReader;
import java.util.List;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import static io.restassured.RestAssured.given;

public class RestaurantTests {

    private List<Restaurant> restaurants;
    private List<Menu> menus;

    @BeforeClass
    public void setup() throws Exception {
        RestAssuredManager.getRequestSpecification();

        // Load restaurants from JSON
        ObjectMapper mapper = new ObjectMapper();
        restaurants = mapper.readValue(
                new FileReader("src/test/resources/testdata/restaurants.json"),
                new TypeReference<List<Restaurant>>() {}
        );

        // Load menus from JSON
        menus = mapper.readValue(
                new FileReader("src/test/resources/testdata/menu.json"),
                new TypeReference<List<Menu>>() {}
        );
    }

    // -------------------------------
    // Fetch all restaurants
    // -------------------------------
    @Test(priority = 1)
    public void testGetRestaurants() {
        Response response = given()
                .spec(RestAssuredManager.getRequestSpecification())
                .get("/users") // using fakestore API as restaurant list
                .then().log().all()
                .extract().response();

        Assert.assertEquals(response.statusCode(), 200);
        Assert.assertTrue(response.jsonPath().getList("$").size() > 0, "Restaurants list should not be empty");
    }

    // -------------------------------
    // Fetch menu for each restaurant
    // -------------------------------
    @Test(priority = 2)
    public void testGetRestaurantMenus() {
        for (Restaurant restaurant : restaurants) {
            Response response = given()
                    .spec(RestAssuredManager.getRequestSpecification())
                    .get("/products") // fakestore API products as menu items
                    .then().log().all()
                    .extract().response();

            Assert.assertEquals(response.statusCode(), 200);
            Assert.assertTrue(response.jsonPath().getList("$").size() > 0,
                    "Menu for restaurant " + restaurant.getName() + " should not be empty");
        }
    }

    // -------------------------------
    // Check item availability
    // -------------------------------
    @Test(priority = 3)
    public void testItemAvailability() {
        for (Menu menu : menus) {
            for (Menu.Item item : menu.getItems()) {
                Response response = given()
                        .spec(RestAssuredManager.getRequestSpecification())
                        .get("/products/" + item.getId())
                        .then().log().all()
                        .extract().response();

                Assert.assertEquals(response.statusCode(), 200);
                Assert.assertNotNull(response.jsonPath().getString("title"),
                        "Menu item " + item.getName() + " should exist");
            }
        }
    }

    // -------------------------------
    // Create an order
    // -------------------------------
    @Test(priority = 4)
    public void testCreateOrder() {
        // Example: create order for first restaurant, first menu item
        Restaurant restaurant = restaurants.get(0);
        Menu menu = menus.stream().filter(m -> m.getRestaurantId() == restaurant.getId()).findFirst().orElse(null);
        Menu.Item item = menu.getItems().get(0);

        String payload = "{ \"userId\": 1, \"items\": [{\"productId\":" + item.getId() + ",\"quantity\":2}] }";

        Response response = given()
                .spec(RestAssuredManager.getRequestSpecification())
                .body(payload)
                .post("/carts")
                .then().log().all()
                .extract().response();

        Assert.assertEquals(response.statusCode(), 201);
        Assert.assertNotNull(response.jsonPath().getInt("id"));
    }

    // -------------------------------
    // Modify an order
    // -------------------------------
    @Test(priority = 5)
    public void testModifyOrder() {
        int orderId = 1; // example order ID
        String payload = "{ \"items\": [{\"productId\":1,\"quantity\":3}] }";

        Response response = given()
                .spec(RestAssuredManager.getRequestSpecification())
                .body(payload)
                .put("/carts/" + orderId)
                .then().log().all()
                .extract().response();

        Assert.assertEquals(response.statusCode(), 200);
    }

    // -------------------------------
    // Cancel an order
    // -------------------------------
    @Test(priority = 6)
    public void testCancelOrder() {
        int orderId = 1;
        String payload = "{ \"status\": \"cancelled\" }";

        Response response = given()
                .spec(RestAssuredManager.getRequestSpecification())
                .body(payload)
                .put("/carts/" + orderId)
                .then().log().all()
                .extract().response();

        Assert.assertEquals(response.statusCode(), 200);
    }

    // -------------------------------
    // Search restaurants
    // -------------------------------
    @Test(priority = 7)
    public void testSearchRestaurants() {
        Response response = given()
                .spec(RestAssuredManager.getRequestSpecification())
                .queryParam("q", "Leanne")
                .get("/users")
                .then().log().all()
                .extract().response();

        Assert.assertEquals(response.statusCode(), 200);
    }

    // -------------------------------
    // Search dishes
    // -------------------------------
    @Test(priority = 8)
    public void testSearchDishes() {
        Response response = given()
                .spec(RestAssuredManager.getRequestSpecification())
                .queryParam("q", "Fjallraven")
                .get("/products")
                .then().log().all()
                .extract().response();

        Assert.assertEquals(response.statusCode(), 200);
    }
}
