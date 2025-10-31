package testrunner;
import com.github.javafaker.Faker;
import config.ItemModel;
import config.Setup;
import config.UserModel;
import controller.UserController;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.apache.commons.configuration.ConfigurationException;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import utils.Utils;


public class UserTestRunner extends Setup {
    UserController userController;

    @BeforeClass
    public void myUserController() {
        userController = new UserController(prop);
    }
    @Test(priority=1, description="Register user with missing email")
    public void registerUserMissingEmail() {
        UserModel userModel = new UserModel();
        userModel.setFirstName("Test");
        userModel.setLastName("User");
        userModel.setPassword("1234");
        userModel.setPhoneNumber("01201234567");
        userModel.setAddress("123 Street");
        userModel.setGender("Female");
        userModel.setTermsAccepted(true);

        Response res = userController.createUser(userModel);
        System.out.println(res.asString());
        Assert.assertEquals(res.getStatusCode(), 500);
        Assert.assertTrue(res.asString().contains("Server error"),"User should be not registered.");
    }

    @Test(priority = 2, description = "Register a new user")
    public void registerUser() throws ConfigurationException {
        UserModel userModel = new UserModel();
        Faker faker = new Faker();
        userModel.setFirstName(faker.name().firstName());
        userModel.setLastName(faker.name().lastName());
        userModel.setEmail(faker.internet().emailAddress().toString());
        userModel.setPassword("1234");
        userModel.setPhoneNumber("0120" + Utils.generateRandomNumber(1000000, 9999999));
        userModel.setAddress("123456789");
        userModel.setGender("Female");
        userModel.setTermsAccepted(true);
        Response res = userController.createUser(userModel);
        System.out.println(res.asString());

        JsonPath jsonObj = res.jsonPath();
        String userId = jsonObj.getString("_id");
        String firstName = jsonObj.getString("firstName");
        String email = jsonObj.getString("email");
        String role = jsonObj.getString("role");

        Utils.setEnv("userId", userId);
        Utils.setEnv("name", firstName);
        Utils.setEnv("email", email);
        Utils.setEnv("userPassword", userModel.getPassword());

        Assert.assertNotNull(userId, "User ID should not be null");
        Assert.assertEquals(firstName, userModel.getFirstName(), "First name should match");
        Assert.assertEquals(email, userModel.getEmail(), "Email should match");
        Assert.assertEquals(role, "user", "Role should be 'user'");
    }

    @Test(priority = 3, description = "Register a user with existing email")
    public void registerUserWithExistingEmail() throws ConfigurationException {
        UserModel userModel = new UserModel();
        userModel.setFirstName("Test");
        userModel.setLastName("User");
        userModel.setEmail(prop.getProperty("email"));
        userModel.setPassword("1234");
        userModel.setPhoneNumber("0120" + Utils.generateRandomNumber(1000000, 9999999));
        userModel.setAddress("123 Street");
        userModel.setGender("Female");
        userModel.setTermsAccepted(true);

        Response res = userController.createUser(userModel);
        System.out.println(res.asString());

        Assert.assertEquals(res.getStatusCode(), 400, "Status code should be 400 for duplicate email");
        Assert.assertTrue(res.asString().contains("User already exists with this email address"), "Error message should indicate duplicate email");
    }

    @Test(priority = 4, description = "Admin login with wrong password")
    public void adminLoginWrongPassword() {
        UserModel userModel = new UserModel();
        userModel.setEmail("admin@test.com");
        userModel.setPassword("wrongpassword");

        Response res = userController.doLogin(userModel);
        System.out.println(res.asString());

        // Expect unauthorized
        Assert.assertEquals(res.getStatusCode(), 401, "Status code should be 401");
        Assert.assertTrue(res.asString().contains("Invalid email or password"), "Error message should indicate invalid login");
    }
  @Test(priority = 5, description = "Admin Login with correct credential")
    public void doAdminLogin() throws ConfigurationException {
        UserModel userModel = new UserModel();
        userModel.setEmail("admin@test.com");
        userModel.setPassword("admin123");

        Response res = userController.doLogin(userModel);
        JsonPath jsonObj = res.jsonPath();
        String Admintoken = jsonObj.get("token");
        Utils.setEnv("Admintoken", Admintoken);
        System.out.println(Admintoken);
        System.out.println(res.asString());
    }

    @Test(priority=6, description="Get user list without token")
    public void getUserListNoToken() {
        Response res = userController.getUserListWithoutToken();
        Assert.assertEquals(res.getStatusCode(), 401);
        Assert.assertTrue(res.asString().contains("Not authorized, no token"),"Request should be unauthorized");
    }
    @Test(priority = 7, description = "Get list of all users")
    public void getUserList() {
        Response res = userController.getUserList();
        System.out.println(res.asString());
        Assert.assertEquals(res.getStatusCode(), 200, "Status code should be 200");

        JsonPath jsonObj = res.jsonPath();
        String firstUserName = jsonObj.getString("[0].firstName");
        String firstUserEmail = jsonObj.getString("[0].email");
        System.out.println("First user: " + firstUserName + ", Email: " + firstUserEmail);
    }

    @Test(priority=8, description="Search newly created user with invalid ID")
    public void searchUserInvalidId() {
        Response res = userController.searchUserById("invalidId123");
        Assert.assertEquals(res.getStatusCode(), 404,"Status Code should be 404");
        Assert.assertTrue(res.asString().contains("User not found"),"User should be not found");
    }

    @Test(priority = 9, description = "Search newly created user by ID")
    public void searchUserById() {
        String userId = prop.getProperty("userId");
        Response res = userController.searchUserById(userId);
        System.out.println(res.asString());

        Assert.assertEquals(res.getStatusCode(), 200, "Status code should be 200");

        JsonPath jsonObj = res.jsonPath();
        String firstName = jsonObj.getString("firstName");
        String email = jsonObj.getString("email");
        Assert.assertEquals(firstName, prop.getProperty("name"), "First name should match");
        Assert.assertEquals(email, prop.getProperty("email"), "Email should match");
    }

    @Test(priority = 10, description = "Edit user info")
    public void editUser() {
        String userId = prop.getProperty("userId");

        Response getRes = userController.searchUserById(userId);
        JsonPath existingUser = getRes.jsonPath();

        UserModel userModel = new UserModel();
        userModel.setFirstName("Updated Test User"); // new value
        userModel.setLastName(existingUser.getString("lastName"));
        userModel.setEmail(existingUser.getString("email"));
        userModel.setPassword(existingUser.getString("password"));
        userModel.setPhoneNumber("01711" + Utils.generateRandomNumber(1000000, 9999999)); // new value
        userModel.setAddress(existingUser.getString("address"));
        userModel.setGender(existingUser.getString("gender"));
        userModel.setTermsAccepted(existingUser.getBoolean("termsAccepted"));

        Response res = userController.updateUser(userId, userModel);
        JsonPath jsonObj = res.jsonPath();
        Assert.assertEquals(jsonObj.getString("_id"), userId, "User ID should match");
        Assert.assertEquals(jsonObj.getString("firstName"), userModel.getFirstName(), "First name should be updated");
        Assert.assertEquals(jsonObj.getString("phoneNumber"), userModel.getPhoneNumber(), "Phone number should be updated");
    }

    @Test(priority = 11, description = "Login by any user and save token as Usertoken")
    public void loginAnyUser() throws ConfigurationException {
        UserModel userModel = new UserModel();
        userModel.setEmail("testuser114@test.com");
        userModel.setPassword(prop.getProperty("userPassword"));

        Response res = userController.doLogin(userModel);
        System.out.println(res.asString());

        Assert.assertEquals(res.getStatusCode(), 200, "Status code should be 200");

        JsonPath jsonObj = res.jsonPath();
        String Usertoken = jsonObj.getString("token");
        Utils.setEnv("Usertoken", Usertoken);

        Assert.assertNotNull(Usertoken, "Token should not be null");
    }

    @Test(priority = 12, description = "Get item list")
    public void getItemList() {
        Response res = userController.getItemList();
        System.out.println(res.asString());
        JsonPath jsonObj = res.jsonPath();
        if (jsonObj.getList("$").size() > 0) {
            String firstItemName = jsonObj.getString("[0].itemName"); // use 'itemName'
            String firstItemId = jsonObj.getString("[0]._id");
            System.out.println("First item: " + firstItemName + ", ID: " + firstItemId);
            Assert.assertEquals(firstItemName, "Wireless Headphones", "First item name should match expected value");

        } else {
            System.out.println("No items found.");
        }
    }

    @Test(priority = 13, description = "Add new item with missing field")
    public void addNewItemWithMissingField() throws ConfigurationException {
        ItemModel itemModel = new ItemModel();
        itemModel.setPurchaseDate("2025-10-29T00:00:00.000Z");
        itemModel.setMonth("October");
        itemModel.setRemarks("Office use and meetings");

        Response res = userController.addItem(itemModel);
        Assert.assertTrue(res.asString().contains("Server error"),"Item should not be added.");
    }

    @Test(priority = 14, description = "Add new item")
    public void addNewItem() throws ConfigurationException {
        ItemModel itemModel = new ItemModel();
        itemModel.setItemName("Wireless Headphones");
        itemModel.setQuantity(1);
        itemModel.setAmount("8500");
        itemModel.setPurchaseDate("2025-10-29T00:00:00.000Z");
        itemModel.setMonth("October");
        itemModel.setRemarks("Office use and meetings");

        Response res = userController.addItem(itemModel);
        System.out.println(res.asString());

        Assert.assertEquals(res.getStatusCode(), 201, "Status code should be 201");

        JsonPath jsonObj = res.jsonPath();
        String itemId = jsonObj.getString("_id");
        String itemName = jsonObj.getString("itemName");
        String itemAmount = jsonObj.getString("amount");

        Utils.setEnv("itemId", itemId);
        Utils.setEnv("itemId", itemId);
        Utils.setEnv("itemQuantity", String.valueOf(itemModel.getQuantity()));
        Utils.setEnv("itemAmount", itemModel.getAmount());
        Utils.setEnv("itemPurchaseDate", itemModel.getPurchaseDate());
        Utils.setEnv("itemMonth", itemModel.getMonth());
        Utils.setEnv("itemRemarks", itemModel.getRemarks());
    }

   @Test(priority = 15, description = "Update only item name of the newly added item")
    public void editNewItemNameOnly() throws ConfigurationException {
        String itemId = prop.getProperty("itemId");

        ItemModel updatedItem = new ItemModel();
        updatedItem.setItemName("Updated Item");
        updatedItem.setQuantity(Integer.parseInt(prop.getProperty("itemQuantity")));
        updatedItem.setAmount(prop.getProperty("itemAmount"));
        updatedItem.setPurchaseDate(prop.getProperty("itemPurchaseDate"));
        updatedItem.setMonth(prop.getProperty("itemMonth"));
        updatedItem.setRemarks(prop.getProperty("itemRemarks"));

        Response res = userController.updateItem(itemId, updatedItem);
        JsonPath jsonObj = res.jsonPath();
        Assert.assertEquals(jsonObj.getString("itemName"), "Updated Item", "Item name should be updated");

    }

    @Test(priority = 16, description = "Update Item with Invalid Id")
    public void editNewItemWithInvalidId() throws ConfigurationException {
        String itemId = "random123";
        ItemModel updatedItem = new ItemModel();
        updatedItem.setItemName("Updated Item");
        updatedItem.setQuantity(Integer.parseInt(prop.getProperty("itemQuantity")));
        updatedItem.setAmount(prop.getProperty("itemAmount"));
        updatedItem.setPurchaseDate(prop.getProperty("itemPurchaseDate"));
        updatedItem.setMonth(prop.getProperty("itemMonth"));
        updatedItem.setRemarks(prop.getProperty("itemRemarks"));

        Response res = userController.updateItem(itemId, updatedItem);
        Assert.assertEquals(res.getStatusCode(), 404,"Status Code should be 404");
        Assert.assertTrue(res.asString().contains("Cost not found"),"Item should not update.");

    }
   @Test(priority = 17, description = "Delete an existing item")
    public void deleteItem() {
        String itemId = prop.getProperty("itemId"); // Use the ID saved after adding item

        Response res = userController.deleteItem(itemId);
        JsonPath jsonObj = res.jsonPath();
        String message = jsonObj.getString("message");
        Assert.assertEquals(message, "Cost deleted successfully");
    }


    @Test(priority = 18, description = "Delete an item with invalid ID")
    public void deleteItemInvalidId() {
        String invalidItemId = "invalidItem123";
        Response res = userController.deleteItem(invalidItemId);
        System.out.println(res.asString());

        JsonPath jsonObj = res.jsonPath();
        String message = jsonObj.getString("message");

        Assert.assertEquals(res.getStatusCode(), 404, "Status code should be 404");
        Assert.assertTrue(message.contains("Cost not found") || message.contains("Item not found"),
                "Error message should indicate item not found");
    }
}