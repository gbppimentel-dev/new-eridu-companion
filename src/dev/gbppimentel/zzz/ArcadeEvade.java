package dev.gbppimentel.zzz;

import static dev.gbppimentel.zzz.ArcadeGrid.*;

/** Evaluate a defensive sprint along the currently selected straight.
 * A return value is the verified lane length. Dash owns A and its deadline.
 * No current direction, path, tile or enemy state is modified here.
 */
final class ArcadeEvade {
    private ArcadeEvade(){}

    static int distance(ArcadeGrid b){
        if(b==null||b.hunt==null||b.at<0||b.at>=N||b.dir<0||b.dir>=4
                ||b.turn>=0||b.motion.covered||b.motion.periodMs()<169
                ||b.phase<-.10||b.phase>.18||b.length<5||b.walls>=46||b.noiseWalls>=13)return 0;
        ArcadeHunt h=b.hunt;
        int d=b.dir;
        if(h.grid!=b||h.depth<1||h.route[1]!=d||h.invincible||h.gold.noBoost()
                ||!empty(b,b.at)||!pursued(b))return 0;
        int v=b.at,best=0;
        boolean previousExit=false;
        for(int length=1;length<=10;length++){
            v=b.next[v][d];
            if(!empty(b,v)||b.edge(v)==0||b.danger[v]>=5||b.crossing[v]>=22
                    ||b.risk[v]>=14||contested(b,v,length))break;
            boolean turn=exit(b,v,(d+1)&3)||exit(b,v,(d+3)&3);
            // A release may bring the first pivot one cell earlier or
            // later. Require two exits and a spare unobstructed cell.
            if(length>=5&&turn&&previousExit&&empty(b,b.next[v][d]))best=length;
            previousExit=turn;
        }
        return best;
    }

    private static boolean empty(ArcadeGrid b,int v){
        return v>=0&&b.cells[v]==OPEN&&b.features[v]==ArcadeItems.NONE
                &&b.hunt.loot[v]==0&&b.hunt.threats.tier(v)==ArcadeThreats.UNKNOWN;
    }

    private static boolean enemy(ArcadeGrid b,int v){
        return v>=0&&b.cells[v]==BLOCK&&b.hunt.loot[v]==0&&b.features[v]!=ArcadeItems.SPIKE;
    }

    private static boolean pursued(ArcadeGrid b){
        int d=b.dir,side=(d+1)&3,near=0;
        boolean ambiguous=false;
        for(int v=0;v<N;v++){
            int kind=b.hunt.threats.tier(v);
            if(kind!=ArcadeThreats.RED&&kind!=ArcadeThreats.BLACK&&kind!=ArcadeThreats.PINK)continue;
            if(!enemy(b,v))continue;
            int dx=v%COL-b.at%COL,dy=v/COL-b.at/COL;
            int behind=-dx*DX[d]-dy*DY[d];
            int offset=dx*DX[side]+dy*DY[side],lateral=Math.abs(offset);
            if(behind<1||lateral<1||lateral>2||behind+lateral>5)continue;
            near++;
            // The current turn tile is already one ahead of our eyes.
            // On a clear straight a fast pursuer can erase a three-
            // cell lead before we return to the interior. Break away
            // before the last crossing rather than at the wall.
            if(behind>2&&(kind==ArcadeThreats.PINK||b.hunt.depth<5||
                    b.hunt.route[2]!=d||b.hunt.route[3]!=d||b.hunt.route[4]!=d))continue;
            int out=offset>0?side:side^2;
            // A neck farther down the lane means this tip is receding.
            // A neck on the outside indicates a turn toward our lane.
            boolean rear=enemy(b,b.next[v][d^2]),front=enemy(b,b.next[v][d]);
            boolean far=enemy(b,b.next[v][out]),inside=enemy(b,b.next[v][out^2]);
            if(rear&&!front||far&&!inside)return true;
            // Two saturated cells can temporarily bracket a pink head.
            // Only count that reading when another nearby tip agrees
            // that we are under pressure from behind.
            if(kind==ArcadeThreats.PINK&&rear&&front&&!inside&&!far)ambiguous=true;
        }
        return ambiguous&&near>=2;
    }

    private static boolean exit(ArcadeGrid b,int v,int side){
        int x=b.next[v][side];
        if(!empty(b,x)||b.danger[x]>=5)return false;
        int y=b.next[x][side];
        if(!empty(b,y)||b.danger[y]>=5)return false;
        return empty(b,b.next[y][b.dir])||empty(b,b.next[y][b.dir^2]);
    }

    static boolean contested(ArcadeGrid b,int target,int distance){
        // A takes roughly 108 ms to appear on screen. Then each cell
        // takes about 86 ms. Compare with a conservative rival arrival,
        // including the time lost again when braking near the exit.
        int ours=60+88*(distance+1)+Math.max(0,distance-6)*62;
        double period=b.motion.periodMs();
        int eta=Math.max(1,(int)Math.round(ours/period-1+b.phase));
        ArcadeThreats threats=b.hunt.threats;
        if(threats.penalty(target,eta)>=650)return true;
        for(int i=0;i<N;i++){
            int kind=threats.tier(i);
            if(kind==ArcadeThreats.UNKNOWN&&b.features[i]!=ArcadeItems.HEAD
                    &&b.hunt.loot[i]!=ArcadeLoot.TROPHY)continue;
            int rival=kind==ArcadeThreats.PURPLE?214:kind==ArcadeThreats.PINK?165:118;
            if(b.minDistance(i,target)*rival<=ours+75)return true;
        }
        return false;
    }
}
