package dev.gbppimentel.zzz;
/** Bounded coffee conversation and payment guards, independent of account records. */
final class CoffeePolicy {
 static boolean special(String text){String s=" "+DailyPolicy.clean(text)+" ";return s.contains(" tin master special ")||s.contains(" tin master s special ");}
 static boolean served(String body){String s=DailyPolicy.clean(body);return s.contains("coffee")&&s.contains("come back tomorrow")&&s.contains("for your health");}
 static boolean price(String body){String s=DailyPolicy.clean(body);return !DailyPolicy.forbidden(body)&&java.util.regex.Pattern.compile("(?:^| )(?:(?:2 ?000)|(?:2 ?500)|free)(?: |$)").matcher(s).find();}
 static boolean advance(boolean world,boolean speaker,int total,int repeats){return !world&&speaker&&total<6&&repeats<2;}
}
