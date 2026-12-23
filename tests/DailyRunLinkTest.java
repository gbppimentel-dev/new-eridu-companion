package dev.gbppimentel.zzz;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.json.JSONObject;

public final class DailyRunLinkTest {
    private static int checks;
    private static final String ACCOUNT = "1000000001";

    private static void check(boolean ok) {
        if (!ok) throw new AssertionError("Run request " + checks);
        checks++;
    }

    private static void reject(File dir, String action, String json) throws Exception {
        try {
            DailyRunLink.request(dir, action, ACCOUNT, json);
            throw new AssertionError("Unexpected " + action + " request " + json);
        } catch (IOException e) {
            checks++;
        }
    }

    public static void main(String[] args) throws Exception {
        Path tmp = Files.createTempDirectory("run-link-test");
        File dir = tmp.toFile();
        Path command = tmp.resolve("daily-command.json"), status = tmp.resolve("daily-status.json");
        try {
            DailyRunLink.request(dir, "unknown", ACCOUNT, "{}");
            check(!Files.exists(command));
            for (String invalid : new String[]{"-1","0","2","3","6","11","10000000000","1.5","true","null","\"1\"","[]","{}"})
                reject(dir, "arcade", "{\"rounds\":" + invalid + "}");
            reject(dir, "arcade", "{}");
            for (String invalid : new String[]{"0","1","null","\"true\"","\"false\"","[]","{}"})
                reject(dir, "arcade", "{\"rounds\":1,\"scoreRun\":" + invalid + "}");
            for (int n : new int[]{0,2,5,10})
                reject(dir, "arcade", "{\"rounds\":" + n + ",\"scoreRun\":true}");
            reject(dir, "arcade", "{\"scoreRun\":true}");
            check(!Files.exists(command));
            for (int n : new int[]{1,5,10}) {
                JSONObject requested = new JSONObject().put("rounds",n).put("scoreRun",n==1)
                    .put("arcadeScore",30000000).put("arcadeLength",120).put("battery",true);
                DailyRunLink.request(dir,"arcade",ACCOUNT,requested.toString());
                JSONObject queued = new JSONObject(Files.readString(command)), plan = queued.getJSONObject("plan");
                check(!queued.getBoolean("battery") && DailyRunLink.arcadeRounds(plan)==n);
                check(plan.opt("scoreRun") instanceof Boolean && plan.getBoolean("scoreRun")== (n==1));
                check(plan.length()==2 && !plan.has("arcadeScore") && !plan.has("arcadeLength"));
                Files.writeString(status, queued.put("running",false).toString());
            }
            for (int n : new int[]{1,5,10}) {
                JSONObject requested = new JSONObject().put("rounds", n).put("battery", true)
                    .put("reserve", true).put("target", "discs").put("keys", "A").put("bosses", true);
                String requestId = DailyRunLink.request(dir, "arcade", ACCOUNT, requested.toString());
                check(DailyRunLink.current(dir, requestId, "arcade"));
                check(!DailyRunLink.current(dir, requestId, "start"));
                check(!DailyRunLink.current(dir, "other", "arcade"));
                JSONObject queued = new JSONObject(Files.readString(command));
                check(queued.getString("action").equals("arcade") && !queued.getBoolean("battery"));
                check(queued.getJSONObject("plan").length() == 1 && DailyRunLink.arcadeRounds(queued.getJSONObject("plan")) == n);
                long issuedAt = queued.getLong("issuedAt");
                check(!DailyRunLink.fresh(queued, issuedAt-1));
                check(DailyRunLink.fresh(queued, issuedAt+9999));
                check(!DailyRunLink.fresh(queued, issuedAt+10000));
                check(DailyRunLink.busy(dir));
                for (String action : new String[]{"weekly","weekly-scan","start","scan","discs","arcade"})
                    reject(dir, action, "{\"rounds\":1}");
                check(queued.getString("id").equals(new JSONObject(Files.readString(command)).getString("id")));
                JSONObject job = new JSONObject().put("id", queued.getString("id")).put("action", "arcade")
                    .put("running", true).put("at", System.currentTimeMillis());
                Files.writeString(status, job.toString());
                check(DailyRunLink.busy(dir));
                DailyRunLink.request(dir, "stop", ACCOUNT, "{}");
                check(!DailyRunLink.current(dir, requestId, "arcade"));
                JSONObject stop = new JSONObject(Files.readString(command));
                check("stop".equals(stop.getString("action")) && !DailyRunLink.fresh(stop,System.currentTimeMillis()));
                reject(dir, "start", "{}");
                Files.writeString(status, job.put("running", false).toString());
                check(!DailyRunLink.busy(dir));
            }
            JSONObject stale = new JSONObject().put("action","arcade").put("running",true).put("at",System.currentTimeMillis()-12000);
            Files.writeString(status, stale.toString());
            JSONObject expired = DailyRunLink.status(dir);
            check(!expired.getBoolean("running") && expired.getString("state").equals("interrupted"));
            check(expired.getString("message").contains("Snake Duel"));
            for (String action : new String[]{"start","weekly","discs","scan","weekly-scan"}) {
                DailyRunLink.request(dir,action,ACCOUNT,"{\"rounds\":10,\"battery\":true,\"scoreRun\":true}");
                JSONObject other = new JSONObject(Files.readString(command));
                check(!other.getJSONObject("plan").has("rounds"));
                check(!other.getJSONObject("plan").has("scoreRun"));
                check(other.getBoolean("battery") == action.equals("start"));
                reject(dir,"arcade","{\"rounds\":1}");
                Files.writeString(status, other.put("running",false).toString());
                check(!DailyRunLink.busy(dir));
            }
            check(!Files.exists(tmp.resolve("daily-history.json")));
            Files.writeString(command, "unreadable legacy data");
            Files.setLastModifiedTime(command,java.nio.file.attribute.FileTime.fromMillis(System.currentTimeMillis()-30000));
            check(!DailyRunLink.busy(dir));
            check(!DailyRunLink.request(dir,"arcade",ACCOUNT,"{\"rounds\":1}").isEmpty());
        } finally {
            Files.deleteIfExists(command);
            Files.deleteIfExists(status);
            Files.deleteIfExists(tmp.resolve("daily-command.next"));
            Files.deleteIfExists(tmp);
        }
        System.out.println(checks + " task request and arcade isolation checks passed");
    }
}
