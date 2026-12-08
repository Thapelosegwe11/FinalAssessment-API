package payloadsBuilder;

import org.json.simple.JSONObject;

public class UserPayload {

    public static JSONObject userRegistrationPayload(String firstName, String lastName, String email, String password, String groupID){
        JSONObject registerUser = new JSONObject();
        registerUser.put("firstName", firstName);
        registerUser.put("lastName", lastName);
        registerUser.put("email", email);
        registerUser.put("password", password);
        registerUser.put("confirmPassword", password);
        registerUser.put("groupId", groupID);

        return registerUser;
    }

    public static JSONObject loginPayload(String email, String password){
        JSONObject login = new JSONObject();
        login.put("email", email);
        login.put("password", password);

        return login;

    }
}
