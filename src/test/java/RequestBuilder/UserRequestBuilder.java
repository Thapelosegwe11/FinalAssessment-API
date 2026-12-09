package RequestBuilder;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import payloadsBuilder.UserPayload;

import static commons.Routes.BASE_URL;
import static io.restassured.RestAssured.given;

public class UserRequestBuilder {

    public static String registeredUserID;
    public static String userToken;
    public static String ActiveGroupID;

    public static Response registerUserRequest(String firstName, String lastName, String email, String password, String groupID){

        String Endpoint = "APIDEV/register";

        Response response = given()
                    .log().all()
                    .baseUri(BASE_URL)
                    .basePath(Endpoint)
                    .contentType(ContentType.JSON)
                    .body(UserPayload.userRegistrationPayload(firstName,lastName,email,password,groupID))
                .when()
                    .post()
                .then()
                    .extract().response();

        registeredUserID = response.jsonPath().getString("data.id");
        System.out.println("RegisteredUserID: " + registeredUserID);

        return response;
    }

    public static Response userLoginRequest(String email, String password){

        String Endpoint = "APIDEV/login";

        Response response = given()
                    .log().all()
                    .baseUri(BASE_URL)
                    .basePath(Endpoint)
                    .contentType(ContentType.JSON)
                    .body(UserPayload.loginPayload(email,password))
                .when()
                    .post()
                .then()
                    .extract().response();

        userToken = response.jsonPath().getString("data.token");

        return response;
    }


    public static Response getGroupID(){

        String Endpoint = "APIDEV/groups";

        Response response = given()
                    .log().all()
                    .baseUri(BASE_URL)
                    .basePath(Endpoint)
                    .contentType(ContentType.JSON)
                .when()
                    .get()
                .then()
                    .extract().response();

        ActiveGroupID = response.jsonPath().getString("data.find { it.Name == 'Do Not Use'}.Id");
        System.out.println("Retrieved groupID: " + ActiveGroupID);

        return response;
    }

}
