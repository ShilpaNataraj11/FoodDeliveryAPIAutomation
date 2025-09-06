package tests;

import utils.RestAssuredManager;
import models.Menu;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import io.restassured.response.Response;

import java.io.FileReader;
import java.util.List;
import java.util.stream.Collectors;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import static io.restassured.RestAssured.given;

public class MenuTests {

    private List<Menu> menus;

    @BeforeClass
    public void setup() throws Exception {
        RestAssuredManager.getRequestSpecification();

        // Load menus from JSON
        ObjectMapper mapper = new ObjectMapper();
        menus = mapper.readValue(
                new FileReader("src/test/resources/testdata/menu.json"),
                new TypeReference<List<Menu>>() {}
        );
    }

    // -------------------------------
    // Fetch all menu items and verify
    // -------------------------------
    @Test(priority = 1)
    public void testFetchAllMenuItems() {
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
    // Search menu items by name
    // -------------------------------
    @Test(priority = 2)
    public void testSearchMenuItems() {
        String searchQuery = "Fjallraven"; // Example search keyword

        Response response = given()
                .spec(RestAssuredManager.getRequestSpecification())
                .queryParam("q", searchQuery)
                .get("/products")
                .then().log().all()
                .extract().response();

        Assert.assertEquals(response.statusCode(), 200);

        List<String> matchingItems = response.jsonPath().getList("title");
        Assert.assertTrue(matchingItems.stream().anyMatch(name -> name.contains("Fjallraven")),
                "At least one menu item should match search query");
    }

    // -------------------------------
    // Filter menu items by availability (from menu.json)
    // -------------------------------
    @Test(priority = 3)
    public void testFilterAvailableItems() {
        for (Menu menu : menus) {
            List<Menu.Item> availableItems = menu.getItems().stream()
                    .filter(Menu.Item::isAvailable)
                    .collect(Collectors.toList());

            Assert.assertTrue(availableItems.size() > 0,
                    "There should be at least one available item in menu for restaurantId " + menu.getRestaurantId());
        }
    }
}
