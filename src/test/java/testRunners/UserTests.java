package testRunners;

import RequestBuilder.AdminRequestBuilder;
import RequestBuilder.UserRequestBuilder;
import com.github.javafaker.Faker;
import org.testng.Assert;
import org.testng.annotations.Test;

import static RequestBuilder.AdminRequestBuilder.AdminPassword;
import static RequestBuilder.AdminRequestBuilder.AdminUsername;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class UserTests {

    static String firstName;
    static String lastName;
    static String email;
    static String password;
    static String groupID;

    static Faker faker = new Faker();

    public static void setupData(){

        firstName = faker.name().firstName();
        lastName = faker.name().lastName();
        email = "TheGoat" + faker.internet().emailAddress();
        groupID = UserRequestBuilder.ActiveGroupID;


    }

    @Test
    public void testUserRegistration(){

        UserRequestBuilder.registerUserRequest(firstName,lastName,email,password,groupID)
                .then()
                .log().all()
                .assertThat()
                .statusCode(201)
                .body("success", equalTo(true))
                .body("approvalStatus", equalTo("pending"))
                .body("groupId", notNullValue());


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
                .body("message", equalTo("Success"));
    }

}
