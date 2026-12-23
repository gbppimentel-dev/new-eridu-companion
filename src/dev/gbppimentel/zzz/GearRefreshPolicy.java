package dev.gbppimentel.zzz;

import org.json.JSONArray;
import org.json.JSONObject;

/** An explicit gear check is for one linked agent and one network response. */
final class GearRefreshPolicy {
    static final int TIMEOUT_MS = 22000;
    static final int COOLDOWN_MS = 5000;

    private GearRefreshPolicy() {}

    static boolean validRequest(String id, String token) {
        return id != null && id.matches("[1-9][0-9]{3,5}") && token != null
                && token.matches("[A-Za-z0-9_.:-]{1,64}");
    }

    static boolean linked(String uid, String server, JSONObject state) {
        return uid != null && uid.matches("[1-9][0-9]{7,11}") && server != null
                && server.matches("prod_gf_(jp|us|eu|sg)") && state != null
                && uid.equals(state.optString("uid")) && server.equals(state.optString("server"))
                && "connected".equals(state.optString("session"));
    }

    // Never convert a partial summary, empty response, or another agent's
    // details into a successful loadout. Empty equipment is valid when explicit.
    static boolean validDetails(String id, JSONObject response) {
        JSONArray avatars = response == null ? null : response.optJSONArray("avatar_list");
        if (avatars == null || avatars.length() != 1) return false;
        JSONObject agent = avatars.optJSONObject(0);
        if (agent == null || !id.equals(agent.optString("id")) || agent.optInt("level") < 1
                || !agent.has("weapon") || (!agent.isNull("weapon") && agent.optJSONObject("weapon") == null))
            return false;
        JSONArray skills = agent.optJSONArray("skills"), equipment = agent.optJSONArray("equip");
        if (skills == null || skills.length() == 0 || equipment == null || equipment.length() > 6)
            return false;
        int slots = 0;
        for (int i = 0; i < equipment.length(); i++) {
            JSONObject item = equipment.optJSONObject(i);
            if (item == null || item.optLong("id") <= 0 || item.optInt("level", -1) < 0) return false;
            int slot = item.optInt("equipment_type");
            JSONArray main = item.optJSONArray("main_properties"), subs = item.optJSONArray("properties");
            if (slot < 1 || slot > 6 || (slots & (1 << slot)) != 0
                    || main == null || main.length() != 1 || subs == null || subs.length() == 0)
                return false;
            slots |= (1 << slot);
        }
        return true;
    }

    /** A negative wait means account verification is required, not a timed retry. */
    static long waitMs(SyncPolicy service, SyncPolicy refresh, String key, long now) {
        long global = service.retryIn(key, now), local = refresh.retryIn(key, now);
        return global < 0 || local < 0 ? -1 : Math.max(global, local);
    }
}
