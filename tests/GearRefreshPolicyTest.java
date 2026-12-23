package dev.gbppimentel.zzz;

import org.json.JSONArray;
import org.json.JSONObject;

public final class GearRefreshPolicyTest {
    private static int checks;
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError("Gear refresh check " + (checks + 1));
        checks++;
    }

    public static void main(String[] args) throws Exception {
        check(GearRefreshPolicy.validRequest("1611","gear-123.0:a_b"));
        check(!GearRefreshPolicy.validRequest("1611&other=1","ok"));
        check(!GearRefreshPolicy.validRequest("1611",""));
        check(!GearRefreshPolicy.validRequest("1611","unexpected()"));
        check(!GearRefreshPolicy.validRequest("1611",new String(new char[65]).replace('\0','1')));

        String uid = "1000000001", server = "prod_gf_jp";
        JSONObject account = new JSONObject().put("uid",uid).put("server",server).put("session","connected");
        check(GearRefreshPolicy.linked(uid,server,account));
        check(!GearRefreshPolicy.linked("1000000002",server,account));
        check(!GearRefreshPolicy.linked(uid,"prod_gf_us",account));
        check(!GearRefreshPolicy.linked(uid,server,account.put("session","offline")));

        JSONObject agent = new JSONObject().put("id",1611).put("level",60);
        JSONArray list = new JSONArray().put(agent);
        JSONObject data = new JSONObject().put("avatar_list",list);
        check(!GearRefreshPolicy.validDetails("1611",null));
        check(!GearRefreshPolicy.validDetails("1611",data));
        JSONArray equip = new JSONArray();
        agent.put("skills",new JSONArray().put(new JSONObject().put("level",1)))
                .put("weapon",JSONObject.NULL).put("equip",equip);
        check(GearRefreshPolicy.validDetails("1611",data));
        check(!GearRefreshPolicy.validDetails("1101",data));
        JSONObject disc = new JSONObject().put("equipment_type",1).put("level",15).put("id",34241);
        equip.put(disc);
        check(!GearRefreshPolicy.validDetails("1611",data));
        disc.put("main_properties",new JSONArray().put(new JSONObject().put("property_id",11103)))
                .put("properties",new JSONArray().put(new JSONObject().put("property_id",12103)));
        check(GearRefreshPolicy.validDetails("1611",data));
        disc.put("equipment_type",7);
        check(!GearRefreshPolicy.validDetails("1611",data));
        disc.put("equipment_type",1);
        equip.put(disc);
        check(!GearRefreshPolicy.validDetails("1611",data));
        agent.put("equip",new JSONArray());
        list.put(agent);
        check(!GearRefreshPolicy.validDetails("1611",data));

        SyncPolicy service = new SyncPolicy(), local = new SyncPolicy();
        String key = "agent:1611";
        local.success(key,1000,GearRefreshPolicy.COOLDOWN_MS);
        check(GearRefreshPolicy.waitMs(service,local,key,2000)==4000);
        check(GearRefreshPolicy.waitMs(service,local,"agent:1211",2000)==0);
        service.failure(2000,429,120000);
        check(GearRefreshPolicy.waitMs(service,local,key,3000)==119000);
        check(GearRefreshPolicy.waitMs(service,local,key,122000)==0);
        local.failure(123000,1034,0);
        check(GearRefreshPolicy.waitMs(service,local,key,999000)==-1);
        local.reconnect();
        check(GearRefreshPolicy.waitMs(service,local,key,999000)==0);
        System.out.println(checks + " manual gear refresh checks passed");
    }
}
