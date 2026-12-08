package RequestBuilder;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.checkerframework.checker.units.qual.A;
import payloadsBuilder.AdminPayload;

import static commons.Routes.BASE_URL;
import static io.restassured.RestAssured.given;


public class AdminRequestBuilder {

    public static String AdminToken;
    public static String AdminUsername = "segwe.bz@gmail.com";
    public static String AdminPassword = "rA!ny@$14";

    public static Response AdminLogin(){

        Response response = UserRequestBuilder.userLoginRequest(AdminUsername, AdminPassword);

        AdminToken = response.jsonPath().getString("data.token");
        System.out.println("AdminToken: "+ AdminToken);

        return response;

    }

    public static Response UserApproval(){

        String Endpoint ="APIDEV/admin/users/"+UserRequestBuilder.registeredUserID+"/approve";

        Response response = given()
                    .baseUri(BASE_URL)
                    .basePath(Endpoint)
                    .contentType(ContentType.JSON)
                    .header("Authorization","Bearer "+ AdminToken)
                    .log().all()
                .when()
                    .put()
                .then()
                    .extract().response();

        return response;
    }

    public static Response UserRoleUpdate(){

        String Endpoint = "APIDEV/admin/users/"+UserRequestBuilder.registeredUserID + "/role";

        Response response = given()
                    .baseUri(BASE_URL)
                    .basePath(Endpoint)
                    .contentType(ContentType.JSON)
                    .header("Authorization", "Bearer " + AdminToken)
                    .body(AdminPayload.userRolePayload())
                    .log().all()
                .when()
                    .put()
                .then()
                    .extract().response();

        return response;
    }
}
