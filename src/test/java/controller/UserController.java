package controller;

import config.ItemModel;
import config.UserModel;
import io.restassured.RestAssured;
import io.restassured.response.Response;

import java.util.Properties;

import static io.restassured.RestAssured.given;

public class UserController {
    Properties prop;
    public UserController(Properties prop){
        RestAssured.baseURI="https://dailyfinanceapi.roadtocareer.net";
        this.prop=prop;
    }
    public Response createUser(UserModel userModel){
        Response res=given().contentType("application/json")
                .body(userModel)
                .when().post("/api/auth/register");
        return res;
    }
    public Response doLogin(UserModel userModel){
        Response res=given().contentType("application/json").body(userModel).when().post("/api/auth/login");
        return res;

    }
    public Response getUserList() {
        Response res = given()
                .contentType("application/json")
                .header("Authorization", "Bearer " + prop.getProperty("Admintoken"))
                .when()
                .get("/api/user/users");
        return res;
    }
    public Response getUserListWithoutToken() {
        Response res = given()
                .contentType("application/json")
                .when()
                .get("/api/user/users");
        return res;
    }
    public Response searchUserById(String userId) {
        Response res = given()
                .contentType("application/json")
                .header("Authorization", "Bearer " + prop.getProperty("Admintoken"))
                .when()
                .get("/api/user/" + userId);
        return res;
    }
    public Response updateUser(String userId, UserModel userModel) {
        Response res = given()
                .contentType("application/json")
                .header("Authorization", "Bearer " + prop.getProperty("Admintoken"))
                .body(userModel)
                .when()
                .put("/api/user/" + userId); // PUT endpoint with user ID
        return res;
    }
    public Response getItemList() {
        return given()
                .contentType("application/json")
                .header("Authorization", "Bearer " + prop.getProperty("Usertoken")) // use user token
                .when()
                .get("/api/costs");
    }

    public Response addItem(ItemModel itemModel) {
        Response res = given()
                .contentType("application/json")
                .header("Authorization", "Bearer " + prop.getProperty("Usertoken"))
                .body(itemModel)
                .when()
                .post("/api/costs");
        return res;
    }
    public Response deleteItem(String itemId) {
        Response res = given()
                .contentType("application/json")
                .header("Authorization", "Bearer " + prop.getProperty("Usertoken"))
                .when()
                .delete("/api/costs/" + itemId);

        return res;
    }
    public Response updateItem(String itemId, ItemModel itemModel) {
        Response res = given()
                .contentType("application/json")
                .header("Authorization", "Bearer " + prop.getProperty("Usertoken"))
                .body(itemModel)
                .when()
                .put("/api/costs/" + itemId);
        return res;
    }
}
