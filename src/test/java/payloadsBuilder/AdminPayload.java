package payloadsBuilder;

import org.json.simple.JSONObject;

public class AdminPayload {

    public static JSONObject userRolePayload(){
        JSONObject updateRole = new JSONObject();
        updateRole.put("role","admin");

        return updateRole;
    }
}
