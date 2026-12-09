package testRunners;

import RequestBuilder.AdminRequestBuilder;
import RequestBuilder.UserRequestBuilder;
import com.github.javafaker.Faker;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import utils.DBConnection;

import java.sql.SQLException;

import static RequestBuilder.AdminRequestBuilder.AdminPassword;
import static RequestBuilder.AdminRequestBuilder.AdminUsername;
import static org.hamcrest.Matchers.*;

public class UserTests {

    static String firstName;
    static String lastName;
    static String email;
    static String password;
    static String groupID;

    static Faker faker = new Faker();

    @BeforeClass
    public static void setupData() throws SQLException {

        //Runs first then populates ActiveGroupId this side.
        UserRequestBuilder.getGroupID();

        firstName = faker.name().firstName();
        lastName = faker.name().lastName();
        email = "TheGoat" + faker.internet().emailAddress();
        password = faker.internet().password(8, 16, true,true,true);
        groupID = UserRequestBuilder.ActiveGroupID;


        DBConnection.insertUserDetails(email, password);
        DBConnection.getUserDetails(email);
    }

    @Test
    public void testUserRegistration(){

        UserRequestBuilder.registerUserRequest(firstName,lastName,email,password,groupID)
                .then()
                .log().all()
                .assertThat()
                .statusCode(201)
                .body("success", equalTo(true))
                .body("message", containsString("pending admin approval"))
                .body("data.approvalStatus", equalTo("pending"))
                .body("data.groupName", equalTo("Do Not Use"))
                .body("data.groupId", notNullValue());



    }

    @Test(dependsOnMethods = "testUserRegistration")
    public void testAdminLogin(){

        AdminRequestBuilder.AdminLogin()
                .then()
                .log().all()
                .assertThat()
                .statusCode(200)
                .body("success",equalTo(true));
    }
    @Test(dependsOnMethods = {"testAdminLogin"})
    public void testUserApproval(){

        AdminRequestBuilder.UserApproval()
                .then()
                .log().all()
                .assertThat()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("message", containsString("approved successfully"))
                .body("data.approvalStatus", equalTo("approved"));

    }

    @Test (dependsOnMethods = "testUserApproval")
    public void testUserRoleUpdate(){

        AdminRequestBuilder.UserRoleUpdate()
                .then()
                .log().all()
                .assertThat()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("message", containsString("role updated successfully"))
                .body("data.role", containsString("admin"));

    }

    @Test(dependsOnMethods = "testUserRoleUpdate")
    public void testUserLoginAndAdminRole(){

//        UserRequestBuilder.userLoginRequest(email,password)
        UserRequestBuilder.userLoginRequest(DBConnection.emailFromDB,DBConnection.passwordFromDB)
                .then()
                .log().all()
                .assertThat()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("message", equalTo("Login successful"))
                .body("data.user.role", equalTo("admin"));
    }


}
