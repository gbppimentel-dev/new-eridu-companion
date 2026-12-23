package dev.gbppimentel.zzz;

import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import org.json.JSONArray;
import org.json.JSONObject;

public final class DiscInventoryTest {
    private static int checks;
    static void check(boolean ok) {
        if (!ok) throw new AssertionError("Inventory test " + checks);
        checks++;
    }
    public static void main(String[] args) throws Exception {
        String user = "1000000001";
        Path tmp = Files.createTempDirectory("disc-inventory-test");
        Path file = tmp.resolve(DiscInventory.filename(user));
        try {
            JSONObject empty = DiscInventory.read(tmp.toFile(), user);
            check(empty.getString("phase").equals("idle"));
            JSONArray rows = new JSONArray().put(DiscFormatTest.row()).put(DiscFormatTest.row());
            JSONObject result = DiscInventory.snapshot(user,"one",rows,new JSONArray(),200,120,100);
            check(result.getInt("scanned") == 2 && result.getInt("total") == 202 && result.getBoolean("complete"));
            check(result.getJSONArray("discs").length() == 2);
            Files.writeString(file,result.toString());
            JSONObject saved = DiscInventory.read(tmp.toFile(),user);
            check(saved.getLong("updated") == 100);
            check(DiscInventory.read(tmp.toFile(),"1000000002").getJSONArray("discs").isEmpty());
            JSONObject job = new JSONObject().put("discAccount",user).put("action","discs").put("id","two")
                    .put("stageIndex",40).put("discFailed",1).put("running",true).put("state","running");
            JSONObject progress = DiscInventory.state(saved,job,false);
            check(progress.getInt("scanned")==40 && !progress.has("discs") && progress.getBoolean("running"));
            job.put("state","stopped").put("at",160).put("running",false);
            JSONObject stopped = DiscInventory.state(saved,job,true);
            check("stopped".equals(stopped.getString("phase")) && stopped.getJSONArray("discs").length()==2);
            JSONObject partial = DiscInventory.snapshot(user,"three",rows,new JSONArray().put("Disc 2"),0,10,200);
            check(!partial.getBoolean("complete") && partial.getInt("failed")==1);
            check(DiscInventory.state(partial,job,true).getString("phase").equals("partial"));
            check(DiscInventory.state(partial,job.put("at",230).put("id","three"),true).has("returnWarning"));
            check(DiscInventory.snapshot(user,"empty",new JSONArray(),new JSONArray(),23,0,0).getInt("skipped")==23);
            try { DiscInventory.snapshot(user,"none",new JSONArray(),new JSONArray().put("Bad"),0,0,0); throw new AssertionError(); }
            catch (IOException ok) { checks++; }
            try { DiscInventory.filename("../foo"); throw new AssertionError(); } catch (IOException ok) { checks++; }
            Files.writeString(file,partial.put("uid","1000000002").toString());
            try { DiscInventory.read(tmp.toFile(),user); throw new AssertionError(); } catch (IOException ok) { checks++; }
        } finally { Files.deleteIfExists(file); Files.deleteIfExists(tmp); }
        DiscGrid.Cursor start = new DiscGrid.Cursor(0,0,355,0);
        check(start.first() && start.moved(null,false) && !start.moved(start,false));
        check(new DiscGrid.Cursor(1,0,355,0).moved(start,false));
        check(!new DiscGrid.Cursor(2,0,355,0).moved(start,false));
        check(start.moved(new DiscGrid.Cursor(8,0,355,0),false));
        check(new DiscGrid.Cursor(0,1,529,0).moved(start,true));
        DiscGrid.Cursor bottom = new DiscGrid.Cursor(0,3,878,0);
        check(!bottom.moved(bottom,true));
        check(new DiscGrid.Cursor(0,3,878,4).moved(bottom,true));
        check(!new DiscGrid.Cursor(0,3,878,0).moved(new DiscGrid.Cursor(0,3,878,4),true));
        System.out.println("Disc inventory and navigation checks passed: " + checks);
    }
}
