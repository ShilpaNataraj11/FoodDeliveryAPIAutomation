package tests;

import utils.RestAssuredManager;
import utils.FakeAuthManager;
import config.ConfigManager;
import models.User;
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

public class UserTests {

    @BeforeClass
    public void setup() {
        RestAssuredManager.getRequestSpecification();
    }

    @DataProvider(name = "userData")
    public Object[][] userDataProvider() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        List<User> users = mapper.readValue(
                new FileReader("src/test/resources/testdata/users.json"),
                new TypeReference<List<User>>() {}
        );

        Object[][] data = new Object[users.size()][1];
        for (int i = 0; i < users.size(); i++) {
            data[i][0] = users.get(i);
        }
        return data;
    }

    // Registration Test
    @Test(dataProvider = "userData", priority = 1)
    public void testRegisterUser(User user) {
        Response response = given()
                .spec(RestAssuredManager.getRequestSpecification())
                .body(user)
                .post("/users")
                .then()
                .log().all()
                .extract().response();

        Assert.assertTrue(response.statusCode() == 201 || response.statusCode() == 200);
        Assert.assertNotNull(response.jsonPath().getString("id"));
    }

    // Login Test (using FakeAuthManager)
    @Test(dataProvider = "userData", priority = 2)
    public void testLoginUser(User user) {
        String token = FakeAuthManager.login(user);
        Assert.assertNotNull(token);
        System.out.println("✅ Login successful for " + user.getEmail() + " | Token: " + token);
    }

    // Fetch Profile
    @Test(dataProvider = "userData", priority = 3)
    public void testGetProfile(User user) {
        Response response = given()
                .spec(RestAssuredManager.getRequestSpecification())
                .header("Authorization", "Bearer " + user.getToken())
                .get("/users/1")
                .then()
                .log().all()
                .extract().response();

        Assert.assertEquals(response.statusCode(), 200);
        Assert.assertNotNull(response.jsonPath().getString("email"));
    }

    // Update Profile
    @Test(dataProvider = "userData", priority = 4)
    public void testUpdateProfile(User user) {
        String updatedPayload = "{ \"phone\": \"9998887776\" }";

        Response response = given()
                .spec(RestAssuredManager.getRequestSpecification())
                .header("Authorization", "Bearer " + user.getToken())
                .body(updatedPayload)
                .put("/users/1")
                .then()
                .log().all()
                .extract().response();

        Assert.assertEquals(response.statusCode(), 200);
        Assert.assertNotNull(response.jsonPath().getString("phone"));
    }

    // Google Login
    @Test(dataProvider = "userData", priority = 5)
    public void testGoogleLogin(User user) {
        String token = FakeAuthManager.googleLogin(user);
        Assert.assertNotNull(token);
        System.out.println("✅ Google Login successful for " + user.getEmail() + " | Token: " + token);
    }
}
