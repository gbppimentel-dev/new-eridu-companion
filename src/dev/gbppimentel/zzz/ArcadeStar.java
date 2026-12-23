package dev.gbppimentel.zzz;

/**
 * Locate the two slanted white marks on the player's rainbow head. The
 * outer ends of the marks point in the direction of travel. Sample both
 * sides independently so one mark may be partially hidden by a spike.
 */
final class ArcadeStar {
    private static final int W = 960;
    private static final int[] FORWARD = {1,W,-1,-W};
    int x, y;
    boolean rainbow;

    private static int light(int c) {
        return Math.min(c >> 16 & 255, Math.min(c >> 8 & 255, c & 255));
    }

    private static boolean colored(int c) {
        int r=c>>16&255, g=c>>8&255, b=c&255;
        // The same eyes pass through gold, pink, blue, cyan and green.
        // Keep both slashes and the filled patch in rank() mandatory.
        return r>223 && g>86 && b<211 && r-b>42
                || r>230 && b>180 && g>62 && g<215
                || b>228 && g>59 && r>32 && r<231
                || g>238 && b>47 && r>47 && b<229 && r<224;
    }

    private static int difference(int a,int b){
        return Math.max(Math.abs((a>>16&255)-(b>>16&255)),Math.max(
                Math.abs((a>>8&255)-(b>>8&255)), Math.abs((a&255)-(b&255))));
    }

    // A green speed pickup can be exactly the same size as the head.
    // The rainbow's green is a short transition between yellow and cyan.
    private static boolean gradient(int[] pixels,int k,int u,int v){
        int low=255,high=-255,count=0;
        for(int i=-5;i<=5;i+=2)for(int j=1;j<=6;j+=2){
            int c=pixels[k+i*v-j*u];
            if((c>>8&255)<232 || !colored(c))continue;
            int hue=(c>>16&255)-(c&255);
            low=Math.min(low,hue);
            high=Math.max(high,hue);
            count++;
        }
        return count>=10 && high-low>=62;
    }

    /** Reject a pair of 4x4 X marks left on the head after a collision. */
    static boolean crossed(int[] pixels, double px, double py, int direction) {
        int x=(int)px,y=(int)py;
        if (pixels==null || pixels.length!=W*540 || direction<0 ||
                x<240 || x>720 || y<100 || y>518) return false;
        int k=y*W+x;
        int center=pixels[k];
        if ((center>>16&255)<217 || (center>>8&255)>145 || (center&255)>119) return false;
        int u=(direction&1)==0 ? 1 : W, v=(direction&1)==0 ? W : 1;
        for (int i=-2; i<=0; i++) for (int j=-6; j<=-3; j++) {
            int a=k+i*u+j*v;
            if (cross(pixels,a,u,v) && cross(pixels,a+7*v,u,v)) return true;
        }
        return false;
    }

    private static boolean cross(int[] p,int a,int u,int v) {
        int tips=0,middle=0,dark=0;
        for (int i=0;i<2;i++)for (int j=0;j<2;j++) {
            if (light(p[a+3*i*u+3*j*v])>154) tips++;
            if (light(p[a+(i+1)*u+(j+1)*v])>217) middle++;
            if (light(p[a+3*i*u+(j+1)*v])<205) dark++;
            if (light(p[a+(i+1)*u+3*j*v])<205) dark++;
        }
        return tips>=3 && middle>=3 && dark>=4;
    }

    private static int rank(int[] p, int k, int u, int v) {
        // A narrow colored gap separates the two marks.
        if (light(p[k]) > 211 || !colored(p[k])) return -1;
        int r=p[k]>>16&255,g=p[k]>>8&255,b=p[k]&255;
        if(g>r+16 && g>b+16 && !gradient(p,k,u,v))return -1;
        int gap = 0;
        for (int i=-1; i<=1; i++) for (int j=-1; j<=0; j++)
            if (light(p[k+i*v+j*u]) > 211) gap++;
        if (gap > 1) return -1;
        int score=0, strong=0, outside=0;
        for (int s=-1; s<=1; s+=2) {
            int side=0;
            for (int h=3; h<=6; h++) {
                int a = k + h*s*v + ((h-3)*3+2)/4*u;
                int center=light(p[a]);
                int near=Math.max(light(p[a-u]),light(p[a+u]));
                int strength=Math.max(center, near-21);
                if (strength>205) side++;
                if (h>=5 && strength>211) outside++;
                if (center>229) strong++;
                score += Math.max(-30, strength-194);
                // Diagonal slashes should leave the area behind them clear.
                if (light(p[k+h*s*v-2*u])>225) score-=31;
            }
            if (side<2) return -1;
            // Both slashes tilt forward. Straight white bars or a block
            // of bright score text can satisfy the original brightness test.
            int inner=k+3*s*v,outer=k+6*s*v,tilt=0;
            // A long bright column beyond the tip belongs to a popup.
            if(light(p[outer+4*u])>219 && light(p[outer+5*u])>219)return -1;
            for(int j=0;j<2;j++,inner+=u,outer+=u){
                tilt+=light(p[inner])-light(p[inner+2*u])
                        +light(p[outer+2*u])-light(p[outer]);
            }
            if(tilt<25)return -1;
        }
        if (strong<3 || outside<1) return -1;
        if (light(p[k+3*v])>=227 && light(p[k-3*v])>=227) score+=72;
        // Check the patch immediately behind the eyes against the
        // center color. Reward text and particles break this continuity.
        int body=0;
        for (int i=-6; i<=6; i+=3) for (int j=2; j<=6; j+=2) {
            int a=k+i*v-j*u;
            if (colored(p[a]) && difference(p[a],p[k])<=88
                    && difference(p[a],p[a-u])<=34) body++;
        }
        if (body<8) return -1;
        return score + body*6 + strong*7;
    }

    /** Result is Right, Down, Left, Up as 0..3. -1 means no clear contact. */
    int find(int[] pixels, double lastX, double lastY, long age) {
        rainbow=false;
        if (pixels==null || pixels.length!=W*540) return -1;
        // Keep a physical travel bound through long score animations. A
        // timeout must never promote an unrelated glint across the board.
        int r = (lastX<=0 || lastY<=0) ? W
                : Math.max(19,15+(int)Math.max(0,Math.min(6000,age))/8);
        int mx = r==W ? 480 : (int)lastX, my = r==W ? 310 : (int)lastY;
        int x0=Math.max(244,mx-r), x1=Math.min(716,mx+r);
        int y0=Math.max(103,my-r), y1=Math.min(512,my+r);
        int best=0, answer=-1;
        for (int j=y0; j<=y1; j++) for (int i=x0; i<=x1; i++) {
            int k=j*W+i;
            for (int axis=0; axis<=1; axis++) {
                int v=axis==0 ? W : 1;
                if (light(pixels[k-3*v]) < 201 || light(pixels[k+3*v]) < 201) continue;
                for (int d=axis; d<=3; d+=2) {
                    int score=rank(pixels,k,FORWARD[d],v);
                    if (score<337) continue;
                    if (r!=W) score-=Math.abs(i-mx)+Math.abs(j-my);
                    if (score>best) {
                        best=score;
                        x=i;
                        y=j;
                        answer=d;
                    }
                }
            }
        }
        if (answer >= 0) {
            // Ordinary orange heads can carry the same marks. Require a
            // rainbow tint across the patch before reporting invincibility.
            int k=y*W+x, u=FORWARD[answer], v=(answer & 1)==0 ? W : 1;
            int tinted=0;
            for (int i=-6; i<=6; i+=3) for (int j=1; j<=7; j+=2) {
                int c=pixels[k+i*v-j*u], g=c>>8&255, b=c&255;
                if (colored(c) && (b>176 || g>=149 && b>=57)) tinted++;
            }
            rainbow=tinted>=10;
        }
        return answer;
    }
}
