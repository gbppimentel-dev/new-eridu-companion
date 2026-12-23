package dev.gbppimentel.zzz;

import java.util.Random;

/** Timing and occlusion cases for normal movement and the green speed pickup. */
final class ArcadeMotionTest {
    private static final int[] DX = {1,0,-1,0}, DY = {0,1,0,-1};
    private static int steps, turns, covered, misses;
    private static int speedSteps;
    private static double worst;
    private static void check(boolean ok, String msg) {
        if (!ok) throw new AssertionError(msg);
    }
    private static int next(int z, int d) {
        return z + DX[d] + DY[d] * 29;
    }
    private static int coordinate(int x,int y) {return x + 29*y;}
    private static int x(int z, int d, double step) {
        return (int)Math.round(250.5 + 16.36 * (z%29 + DX[d]*step) + DX[d]*1.55);
    }
    private static int y(int z, int d, double step) {
        return (int)Math.round(109.5 + 16.50 * (z/29 + DY[d]*step) + DY[d]*1.55);
    }
    private static double position(double ms,double normal,double speed,int from,int to) {
        double fast=Math.min((to-from)*speed,Math.max(0,ms-from*normal));
        return (ms-fast)/normal+fast/speed;
    }
    private static void trial(int seed, boolean cover, boolean drops, boolean speed) {
        Random random = new Random(seed);
        ArcadeMotion clock = new ArcadeMotion();
        int[] dir = new int[401], tile = new int[401], plan = new int[401];
        tile[0] = coordinate(8,20);
        dir[0]=plan[0]=3;
        for (int i=1; i<tile.length; i++) {
            tile[i] = next(tile[i-1],dir[i-1]);
            do {
                int r = random.nextInt(5);
                dir[i]=(dir[i-1]+(r==0?3:r==1?1:0))&3;
                int candidate = next(tile[i],dir[i]);
                if (candidate%29>=1 && candidate%29<28 && candidate/29>=1 && candidate/29<24) break;
            } while(true);
            plan[i]=dir[i];
            if (drops && i%19==12 && dir[i]==dir[i-1]) {
                plan[i]=(dir[i]+1)&3;
                misses++;
            }
        }
        int prior=tile[0], index=0;
        long t=5000;
        double period=180+random.nextInt(12);
        double quick=speed ? 117+random.nextInt(9) : period;
        int from=8,to=from+(speed?57+random.nextInt(52):0);
        for (;position(t-5000,period,quick,from,to)<398;t+=23+random.nextInt(14)) {
            double actual=position(t-5000,period,quick,from,to);
            double sample=position(Math.rint((t-5000 + random.nextInt(11)-5)*.06)/.06,period,quick,from,to);
            int n=(int)Math.floor(sample);
            int d=dir[n];
            int px=x(tile[n],d,sample-n), py=y(tile[n],d,sample-n);
            boolean blind=cover && sample%9>4.70 && sample%9<6.52;
            boolean canSee=!blind && clock.fits(t,px,py,d&1);
            int z=clock.next(t,canSee,px,py,d,prior,index>0);
            if (z<0) continue;
            index++;
            if(speed && index==from)clock.accelerated(t);
            String debug=" seed="+seed+" index="+index+" actual="+actual+" desired="+tile[index]+" got="+z+" hidden="+blind+" period="+clock.periodMs()+" fast="+quick+" until="+to;
            check(z==tile[index] && clock.heading==dir[index-1],"wrong tile"+debug);
            double delta=Math.abs(actual-index+1);
            if(speed && index>=from && index<=to+3){
                // The clock cannot observe a slowdown under a popup until
                // the eyes return. It must still preserve the tile order.
                boolean hiddenExpiry=clock.covered && index>to;
                check(delta < (hiddenExpiry?1.0:.64),"speed timing"+debug);
                if(index<=to-1)check(clock.periodMs()<145,"early slowdown"+debug);
                speedSteps++;
            }else{
                check(delta < .46,"late"+debug);
                check(clock.periodMs()>160,"stale speed"+debug);
                worst=Math.max(worst,delta);
            }
            prior=z;
            steps++;
            if(clock.covered)covered++;
            int key=plan[index];
            clock.accept(key);
            if (key!=clock.heading) {
                turns++;
                t+=59+random.nextInt(23);
            }
        }
        check(index>=397,"stalled "+seed+" step="+index);
    }
    private static void limits() {
        ArcadeMotion clock=new ArcadeMotion();
        int spawn=coordinate(8,20);
        int z=clock.next(5000,true,x(spawn,3,.16),y(spawn,3,.16),3,spawn,false);
        check(z==next(spawn,3),"spawn");
        clock.accept(2);
        check(clock.next(5170,false,0,0,3,z,false)<0,"no plan");
        check(clock.next(5180,true,x(z,3,0),y(z,3,0),3,z,true)<0,"pending turn");
        check(clock.next(5190,false,0,0,3,z,true)==next(z,2),"occluded corner");
        z=next(z,2);
        clock.accept(1);
        check(clock.next(5700,false,0,0,2,z,true)<0,"expired route");
        for (int t=5710;t<6020;t+=34)
            check(clock.next(t,true,479,390,0,z,false)<0,"stationary death animation");
        int here=coordinate(12,21);
        check(clock.next(6150,true,x(here,0,0),y(here,0,0),2,z,false)<0,"one stale detection");
        check(clock.next(6184,true,x(here,0,.2),y(here,0,.2),2,z,false)==next(here,0),
                "recovery from two moving frames");
        check(clock.heading==0,"recovered sign");
    }
    private static void pickupLine(boolean evidence) {
        ArcadeMotion clock=new ArcadeMotion();
        int[] pixels=new int[960*540];
        int start=coordinate(4,24);
        int prev=clock.next(3000,true,x(start,0,.09),y(start,0,.09),0,start,false);
        check(prev==start+1,"pickup line start");
        clock.accept(0);
        for (int i=1;i<=6;i++) {
            long t=3000+Math.round((i-.09)*185.4)+5;
            if(evidence)for (int offset=1;offset<=2;offset++) {
                int k=x(prev-offset,1,0)+960*y(prev-offset,0,0);
                for(int a=-6;a<=6;a++)for(int b=-6;b<=6;b++)pixels[k+960*b+a]=0xfffd7014;
            }
            clock.support(pixels,t);
            int z=clock.next(t,false,0,0,0,prev,true);
            if(i>(evidence ? 5 : 2)) {
                check(z<0,"overlong blind route");
                break;
            }
            check(z==prev+1,"pickup line cell "+i);
            clock.accept(0);
            prev=z;
        }
    }
    private static void rainbowLine(int mode) {
        ArcadeMotion clock=new ArcadeMotion();
        int[] p=new int[960*540];
        int start=coordinate(5,12);
        int prev=clock.next(3000,true,x(start,0,.09),y(start,0,.09),0,start,false);
        int[] tint={0xfffb72db,0xff5fedf8,0xfffeee65};
        for(int i=1;i<=6;i++){
            clock.accept(0);
            long now=3005+Math.round((i-.09)*185.4);
            java.util.Arrays.fill(p,0xff1ec6d9);
            for(int j=0;j<(mode==2?2:3);j++){
                int k=x(prev-j,1,0)+960*y(prev-j,0,0);
                for(int a=-6;a<=6;a++)for(int b=-6;b<=6;b++)p[k+960*b+a]=tint[j];
            }
            clock.support(p,now,mode!=1);
            int next=clock.next(now,false,0,0,0,prev,true);
            if(i>(mode==0?5:2)){
                check(next<0,"limit rainbow support "+mode);
                return;
            }
            check(next==prev+1,"star trail continuity "+mode+"/"+i);
            prev=next;
        }
    }
    private static void paceGuard() {
        ArcadeMotion clock=new ArcadeMotion();
        int start=coordinate(4,12),previous=start;
        double ordinary=clock.periodMs();
        for(int i=0;i<45;i++) {
            long time=3000+i*30L;
            double pos=.14+i*30/ordinary;
            int px=x(start,0,pos),py=y(start,0,pos);
            int z=clock.next(time,clock.fits(time,px,py,0),px,py,0,previous,true);
            if(z<0)continue;
            check(z==previous+1,"false pickup must preserve next tile");
            if(i==0){
                clock.accelerated(time);
                check(clock.periodMs()==121.0,"green speed prediction");
            }
            if(i>20)check(clock.periodMs()>165,"recover from a missed pickup");
            clock.accept(0);
            previous=z;
        }
        check(previous>=start+7,"missed pickup should not stall motion");
        clock.accelerated(4500);
        check(clock.next(17000,false,0,0,0,previous,true)<0,"no stale movement");
        check(clock.periodMs()==ordinary,"reset after prolonged loss");
    }
    private static void residualBoost(){
        ArcadeMotion clock=new ArcadeMotion();
        int prev=coordinate(23,8);
        check(clock.next(83651,true,626,246,1,prev,false)==prev+29,"downward seed");
        prev=coordinate(23,16);
        int[] times={84461,84496,84523,84555,84589,84622};
        int[] rows={390,396,403,409,415,422};
        int move=-1;
        for(int i=0;i<rows.length;i++){
            move=clock.next(times[i],true,626,rows[i],1,prev,false);
            if(i<3)check(clock.periodMs()>165,"confirm the speed across three steps");
            if(move>=0)break;
        }
        check(move>=coordinate(23,19)&&move<=coordinate(23,21)&&move%29==23,"moving eyes before the edge");
        check(clock.heading==1&&clock.periodMs()<100,"recover boost speed");
        check(clock.next(86000,false,0,0,1,move,true)<0&&clock.periodMs()>165,"forget stale speed");
    }
    private static void afterLongSprint(){
        // Visible eyes after the long northbound sprint in round 95856-2.
        // The old clock was still forecasting row 4 at the top edge.
        int[] t={18863,18896,18931,18960,18990,19022,19051,19083,19115,19149,19175,19207,19238,19268};
        int[] raw={234,228,222,215,209,203,196,193,187,180,174,168,161,155};
        for(int mode=0;mode<5;mode++){
            ArcadeMotion clock=new ArcadeMotion();
            int last=coordinate(9,9),closest=9;
            if(mode!=1)clock.afterBoost(mode==2?17000:18650,mode==3?1:3);
            for(int i=0;i<t.length;i++){
                int y=mode==4?234-(int)Math.round((t[i]-t[0])*16.5/185):raw[i];
                int step=clock.next(t[i],true,397,y,3,last,true);
                if(i<5)check(clock.periodMs()>=165,"a single jump does not set rapid speed");
                if(step<0)continue;
                check(step%29==9&&step<=last,"northbound sprint keeps its lane");
                closest=step/29;last=step;clock.accept(3);
            }
            if(mode==0){
                check(clock.periodMs()<100,"measured residual sprint");
                check(closest<=2,"turn before the wall after braking, row "+closest);
            }else check(clock.periodMs()>160,"unarmed, changed, expired or slowing lane "+mode);
        }
    }
    private static void interruptedPickup() {
        ArcadeMotion clock=new ArcadeMotion();
        int start=coordinate(14,11);
        int turn=clock.next(5000,true,x(start,2,.19),y(start,2,.19),2,start,false);
        check(turn==start-1,"pickup approach");
        clock.accelerated(5000);
        clock.accept(2);
        int z=clock.next(5165,true,x(turn,2,.01),y(turn,2,.01),2,turn,true);
        check(z==turn-1,"first fast pivot");
        clock.accept(3);
        // A delayed incoming frame straddles the corner and spans just .8
        // cells in 150 ms. A single slow interval must retain the pickup.
        clock.next(5315,true,x(turn,2,.81),y(turn,2,.81),2,z,true);
        check(clock.periodMs()>=111 && clock.periodMs()<=134,"one slow approach");
        clock.next(5343,true,x(z,3,.12),y(z,3,.12),3,z,true);
        check(clock.periodMs()>=111 && clock.periodMs()<=134,"corner retains pickup speed");
    }
    private static void missedPickup() {
        // Recorded 38588-2. The eyes crossed an old predicted lane
        // after a missed turn. The one 6 px jump alone resembles A.
        ArcadeMotion clock=new ArcadeMotion();
        int origin=coordinate(11,10);
        int prev=clock.next(156665,true,x(origin,3,.10),y(origin,3,.10),3,origin,false);
        int[] times={156869,156900,156934,156966,156996,157029};
        int[] col={363,357,353,347,343,341},row={290,291,291,290,289,291};
        int move=-1;
        for(int i=0;i<times.length;i++){
            move=clock.next(times[i],true,col[i],row[i],2,prev,false);
            if(i<3)check(clock.periodMs()>165,"isolated jump must not trigger speed");
            if(move>=0)prev=move;
        }
        check(prev==coordinate(5,11)&&clock.heading==2,"recover on the actual lane");
        check(clock.periodMs()>=111 && clock.periodMs()<=134,"recover green speed separately from A");
        check(clock.next(158200,false,0,0,2,prev,true)<0 && clock.periodMs()>165,"bound unconfirmed speed");
    }
    private static void straightPace() {
        for(int d=0;d<4;d++)for(int pace:new int[]{111,121,134,174,185}) {
            ArcadeMotion clock=new ArcadeMotion();
            int start=coordinate(14,12),prev=start;
            for(int i=0;i<=12;i++){
                long t=10000+30L*i;
                double pos=.12+30.*i/pace;
                int px=x(start,d,pos),py=y(start,d,pos);
                int z=clock.next(t,clock.fits(t,px,py,d&1),px,py,d,prev,true);
                if(z>=0){
                    check(z==next(prev,d),"reacquisition must not skip a pivot");
                    prev=z;
                    clock.accept(d);
                }
            }
            double measured=clock.periodMs();
            check(pace<145 ? measured>=111&&measured<=134 : measured>=165,"on-axis pace "+d+" "+pace+" got "+measured);
        }
    }
    public static void main(String[] args) {
        // A blocked turn changed lanes early. One apparent shift is
        // insufficient, the next moving eye pair confirms the new lane.
        ArcadeMotion clock=new ArcadeMotion();
        int prior=clock.next(118479,true,526,175,2,coordinate(17,4),false);
        int z=clock.next(118646,true,512,175,2,prior,true);
        check(z==coordinate(15,4),"initial forecast before contact");
        clock.accept(3);
        check(clock.next(118775,true,512,172,3,z,true)<0,"one shifted reading");
        check(clock.next(118811,true,512,170,3,z,true)==coordinate(16,3)
                &&clock.corrected==coordinate(16,4),"realign after the blocked approach");
        // Thor, 74.881 s. The key registered one column early. After
        // the eyes return, the head is already almost at the next row.
        clock=new ArcadeMotion();
        prior=clock.next(74710,true,346,274,2,coordinate(6,10),false);
        z=clock.next(74881,true,332,274,2,prior,true);
        check(z==coordinate(4,10),"expected pivot before early Down");
        clock.accept(1);
        check(clock.next(75037,true,332,290,1,z,true)<0,"first shifted eye is not enough");
        check(clock.next(75069,true,332,293,1,z,true)==coordinate(5,12)
                &&clock.corrected==coordinate(5,11)&&!clock.covered&&Math.abs(clock.phase)<.1,
                "replan from visible lane before issuing a blind turn");
        for(int d=0;d<4;d++)for(int hand:new int[]{1,3})for(int mode=0;mode<4;mode++){
            clock=new ArcadeMotion();
            int from=coordinate(14,12),out=(d+hand)&3;
            z=clock.next(2000,true,x(from,d,.14),y(from,d,.14),d,from,false);
            clock.accept(out);
            int off=mode==1?next(from,d^2):from;
            double v=mode==2?1.59:mode==3?.87:1.04;
            check(clock.next(2156,true,x(off,out,.87),y(off,out,.87),out,z,false)<0,"unconfirmed displacement");
            int res=clock.next(2188,true,x(off,out,v),y(off,out,v),out,z,false);
            check(mode==0?res==next(next(from,out),out)&&clock.corrected==next(from,out)
                    :res<0&&clock.corrected<0,"pivot offset bounds "+mode+" "+d+" "+hand);
        }
        residualBoost();
        afterLongSprint();
        interruptedPickup();
        missedPickup();
        straightPace();
        limits();
        paceGuard();
        pickupLine(false);
        pickupLine(true);
        for(int mode=0;mode<3;mode++)rainbowLine(mode);
        for(int seed=1;seed<=50;seed++) {
            trial(seed,false,false,false);
            trial(seed,true,false,false);
            trial(seed,false,true,false);
            trial(seed,false,false,true);
            trial(seed,true,false,true);
        }
        System.out.printf(java.util.Locale.ROOT,"Snake Duel motion checks passed for %d steps, %d speed checks, %d turns, %d covered, %d dropped inputs, max normal error %.3f cells%n",
                steps,speedSteps,turns,covered,misses,worst);
    }
}
