package dev.gbppimentel.zzz;

/**
 * One planning decision per approaching tile. Each decision
 * describes the tile where a turn will take effect about one cell later.
 * A short interruption in eye visibility may use the already chosen route.
 * This class never sends input or chooses a destination.
 */
final class ArcadeMotion {
    private static final int COL = 29, ROW = 25;
    private static final int[] DX = {1,0,-1,0}, DY = {0,1,0,-1};
    private static final double PERIOD = 185.4, SPEED_PERIOD = 121.0;
    private static final double X0 = 250.5, Y0 = 109.5, SX = 16.36, SY = 16.50;
    private static final double EYE = 1.55;
    private static final long COVER_LIMIT = 412;
    private static final long BODY_LIMIT = 1015;

    private int anchor = -1, outgoing = -1;
    private int behind = -1, older = -1, forecastCount;
    private long bodyAt = -1;
    private long decided, observed;
    private double period = PERIOD, crossing;
    private double approachPeriod;
    private long quickUntil, sampleFrom;
    private final long[] sampleTime = new long[16];
    private final double[] samplePos = new double[16];
    private int sequence, samples;
    private int paceDirection=-1;
    private long laneSince, slowAt, lagSince;
    private double slowPos, lanePos;
    private int trackDirection=-1, advances;
    private long trackStart, lastFrame;
    private double firstPosition, lastPosition, trackLane;
    private double recoveryX, recoveryY;
    private int recoveryAxis = -1, rapidSamples, rapidHeading;
    private long rapidUntil;
    private long recoveryAt;
    private long shiftedAt;
    private int shiftedTile=-1,shiftedDirection=-1;
    private double shiftedProgress;
    int corrected=-1;
    int heading = -1;
    double phase;
    boolean covered;

    /** Called once the selected tile is known to contain the green speed item. */
    void accelerated(long time) {
        if (anchor<0) return;
        if (quickUntil==0) {
            // We are still entering the pickup. Its crossing time was estimated
            // using the incoming speed and must not jump forward by a cell.
            approachPeriod=period;
            period=SPEED_PERIOD;
        }
        sampleFrom=Math.round(crossing);
        quickUntil=Math.max(time,sampleFrom)+11000;
        samples=0;
    }

    int course(){return outgoing;}
    double periodMs() {return period;}

    private double expected(long time) {
        return (time-crossing)/(approachPeriod>0 && time<crossing ? approachPeriod : period);
    }

    private void ordinary(long time, double progress) {
        quickUntil=rapidUntil=0;
        approachPeriod=0;
        period=PERIOD;
        crossing=time-progress*period;
    }

    /** A missed turn or pickup flash can briefly look like a slowdown. */
    private void checkPace(long time, double progress, double residual, int d) {
        if (time<sampleFrom) return;
        double pos=sequence+progress;
        if(samples==0 || paceDirection!=d || time-observed>210) {
            slowAt=0;
            paceDirection=d;
            lanePos=pos;
            laneSince=time;
        }
        if(samples==0)lagSince=0;
        if(residual>6){
            if(lagSince==0)lagSince=time;
        }else lagSince=0;
        for(int i=1;i<=Math.min(samples,16);i++){
            int j=(samples-i)&15;
            long duration=time-sampleTime[j];
            if (duration<135) continue;
            // The first reliable position after two covered cells can be
            // more than a quarter second after the last visible position.
            if (duration>475) break;
            double distance=pos-samplePos[j];
            if (distance>0.55 && duration>156*distance && residual>14) {
                // Require two separated slow windows on a straight of
                // at least two cells. Never carry this vote around a corner.
                if(sampleTime[j]>=laneSince && (slowAt==0 || time-slowAt>470)){
                    slowAt=time;
                    slowPos=pos;
                }
                boolean straight=slowAt>0 && time-slowAt>=130 && pos-lanePos>=2
                        && pos-slowPos>=.65;
                // Near natural expiry the eyes can disappear again before
                // two clean cells are visible. Look for repeated lag or
                // a long slow interval followed by a strong late reading.
                boolean expiring=time-sampleFrom>6000
                        && (time-lagSince>=20 || duration>=245 && residual>=30);
                if(straight || expiring){
                    ordinary(time,progress);
                    return;
                }
            }
            if (distance>0.8 && duration<141*distance){
                slowAt=0;
                quickUntil=Math.max(quickUntil,time+600);
            }
            break;
        }
        int j=samples++&15;
        sampleTime[j]=time;
        samplePos[j]=pos;
    }

    // Only a release on this same straight can arm the second check.
    // The first recovered pivot may look normal even when the following
    // several moves are still running at the A-button speed.
    private long checkBoostUntil;
    private int dashCourse=-1;
    void afterBoost(long now,int d){
        checkBoostUntil=now+730;
        dashCourse=d;
        trackDirection=-1;
    }

    // Measure the raw lane even when a previous forecast was on the wrong
    // row. Several consistent advances can restore a missed green pickup.
    // Keep this separate from the 85.5 ms residual A-button boost below.
    private boolean observeSpeed(long time, double x, double y, int d) {
        double pos=x*DX[d]+y*DY[d];
        double side=DX[d]==0?x:y;
        if(Math.abs(side-Math.rint(side))>.22 || rapidUntil>time || quickUntil>0){
            trackDirection=-1;
            return false;
        }
        if(trackDirection!=d || time-lastFrame>130 || time<=lastFrame
                || Math.abs(side-trackLane)>.15 || pos<lastPosition-.035
                || pos-lastPosition>(time-lastFrame)/85.5+.18 || time-trackStart>420){
            firstPosition=pos;
            trackStart=time;
            trackDirection=d;
            trackLane=side;
            advances=0;
        }else if(pos>lastPosition+.08)advances++;
        long duration=time-trackStart;
        lastFrame=time;
        lastPosition=pos;
        double distance=pos-firstPosition;
        if(duration<145 || distance<1.15 || advances<3)return false;
        double speed=duration/distance;
        // On Thor the first two frames after braking can lose the strict
        // single-step pace test to pixel rounding. Measure the whole lane
        // before an outdated forecast carries us several cells past a turn.
        if(time<=checkBoostUntil&&d==dashCourse&&advances>=4&&distance>=1.55
                &&speed>=76&&speed<=98&&(!covered||outgoing==d)){
            rapidUntil=quickUntil=time+460;
            period=85.5;
            samples=0;sampleFrom=time;
            checkBoostUntil=0;
            return true;
        }
        // Allow for pixel rounding at both ends of this short sample.
        if(speed<107 || speed>139)return false;
        period=Math.max(111,Math.min(134,speed));
        quickUntil=time+800;
        samples=0;
        sampleFrom=time;
        if(anchor>=0 && (d==heading || d==outgoing)) {
            double progress=along(x,y,d);
            double off=side-(DX[d]==0?anchor%COL:anchor/COL);
            if(Math.abs(off)<.24 && Math.abs(progress)<1.45)crossing=time-progress*period;
        }
        return true;
    }

    /** Record the search's chosen exit, including straight moves. */
    void accept(int direction) {
        if (anchor >= 0 && direction >= 0 && direction <= 3 && direction != (heading ^ 2)) {
            outgoing = direction;
        }
    }

    private static int tile(int x, int y) {
        return x < 0 || x >= COL || y < 0 || y >= ROW ? -1 : y * COL + x;
    }

    private static boolean body(int[] pixels, int z) {
        if (z < 0) return false;
        int k = (int)Math.round(Y0 + SY * (z / COL))*960 + (int)Math.round(X0 + SX * (z % COL));
        int count=0;
        for (int j=-6; j<=6; j+=3) for (int i=-6; i<=6; i+=3) {
            int p=pixels[k+j*960+i], green=p>>8&255;
            if ((p>>16&255)>223 && green>60 && green<143 && (p&255)<73) count++;
        }
        return count>=10;
    }

    /**
     * Optional corroboration when several pickups in a row cover the eyes.
     * Require orange segments in two cells along the route, including the
     * cell behind the expected head. Repeat the check for each hidden tile.
     */
    void support(int[] pixels, long time) {
        support(pixels,time,false);
    }

    // Only use the multi-colour trail after a recent sighting of the
    // rainbow head. Three successive sections must match this route.
    private static boolean spectrum(int[] p, int v) {
        if(v<0)return false;
        int k=(int)Math.round(Y0+SY*(v/COL))*960+(int)Math.round(X0+SX*(v%COL));
        int filled=0;
        for(int j=-5;j<=5;j+=2)for(int i=-5;i<=5;i+=2){
            int c=p[k+j*960+i],r=c>>16&255,g=c>>8&255,b=c&255;
            if((r>226&&g>170&&b>46&&b<188) || (b>223&&g>220&&r>51&&r<209)
                    || (r>223&&b>183&&g>63&&g<215))filled++;
        }
        return filled>=22;
    }

    void support(int[] pixels,long time,boolean rainbow) {
        if (anchor<0 || time-observed<(quickUntil>0?155:270) || time-observed>BODY_LIMIT
                || time-crossing < -65 || time-crossing>68
                || pixels==null || pixels.length!=960*540) return;
        if (body(pixels,behind) && (body(pixels,anchor) || body(pixels,older))) bodyAt=time;
        else if(rainbow && spectrum(pixels,behind) && spectrum(pixels,older)
                && spectrum(pixels,anchor)) bodyAt=time;
    }

    private double along(double x, double y, int d) {
        return DX[d] * (x - anchor % COL) + DY[d] * (y - anchor / COL)
                - EYE / ((d & 1) == 0 ? SX : SY);
    }

    private boolean inLane(double x, double y, int axis, int d, double expected) {
        if ((d & 1) != (axis & 1)) return false;
        double off = (d & 1) == 0 ? y - anchor / COL : x - anchor % COL;
        double lag=expected-along(x,y,d);
        // A hidden speed expiry can leave the visible head a cell behind
        // its projected position. Keep the perpendicular lane check strict.
        double tolerance=quickUntil==0 ? .48 : covered ? 1.35 : .95;
        return Math.abs(off)<.40 && lag>-.48 && lag<tolerance;
    }

    /** Optional candidate filter before a score glyph can replace the two eyes. */
    boolean fits(long time, int px, int py, int axis) {
        if (anchor < 0 || time - observed > 128 || covered) return true;
        double x = (px - X0) / SX, y = (py - Y0) / SY;
        double expected = expected(time);
        return inLane(x, y, axis, heading, expected)
                || (expected > -.32 && inLane(x, y, axis, outgoing, expected));
    }

    private int start(long time, double x, double y, int d, int previous) {
        x -= EYE * DX[d] / SX;
        y -= EYE * DY[d] / SY;
        double forward = x * DX[d] + y * DY[d];
        int arrival = (int) Math.floor(forward + (rapidUntil>time ? 1.65 : quickUntil>0 ? 1.36 : .965));
        int z = tile(DX[d] == 0 ? (int) Math.round(x) : arrival * DX[d],
                     DY[d] == 0 ? (int) Math.round(y) : arrival * DY[d]);
        if (z < 0 || z == previous) return -1;
        double progress = forward - arrival + 1;
        if (progress > .48) return -1;
        // The first frame after Start may still show the stationary spawn.
        if (previous == 20 * COL + 8 && decided == 0 && progress < .135) return -1;
        observed = time;
        return decide(time, z, d, progress, false);
    }

    /** Ignore a frozen pair of Xs or a floating score after an extended loss. */
    private int recover(long time, double x, double y, int d, int previous, boolean measuredSpeed) {
        int axis=d&1;
        double lateral=axis==0 ? y : x;
        if (Math.abs(lateral-Math.rint(lateral)) > .24) return -1;
        double advance=axis==0 ? x-recoveryX : y-recoveryY;
        double sideways=axis==0 ? y-recoveryY : x-recoveryX;
        long gap=time-recoveryAt;
        boolean confirmed=axis==recoveryAxis && gap>=12 && gap<=130
                && Math.abs(sideways)<.13 && Math.abs(advance)>=.10
                && Math.abs(Math.abs(advance)-gap/period)<.145;
        // Acceleration can persist after A-up. A single fast reading
        // could also be a score animation. Require three consecutive
        // on-axis advances with a consistent sign before changing pace.
        int course=axis+(advance<0?2:0);
        if(measuredSpeed && d==course)confirmed=true;
        boolean rapid=axis==recoveryAxis&&gap>=19&&gap<=90&&Math.abs(sideways)<.10
                &&Math.abs(advance)>.19&&Math.abs(Math.abs(advance)-gap/85.5)<.069;
        rapidSamples=rapid?(rapidHeading==course?rapidSamples+1:1):0;
        rapidHeading=course;
        if(rapidSamples>=3){
            rapidUntil=time+460;
            quickUntil=Math.max(rapidUntil,quickUntil);
            period=85.5;
            sampleFrom=time;
            samples=0;
            confirmed=true;
        }
        recoveryX=x;
        recoveryY=y;
        recoveryAt=time;
        recoveryAxis=axis;
        if (!confirmed) return -1;
        return start(time,x,y,axis+(advance<0?2:0),previous);
    }

    private int decide(long time, int z, int d, double progress, boolean blind) {
        older = anchor < 0 ? -1 : behind;
        behind = anchor < 0 ? tile(z % COL - DX[d], z / COL - DY[d]) : anchor;
        forecastCount = blind ? forecastCount + 1 : 0;
        bodyAt = -1;
        sequence++;
        approachPeriod=0;
        anchor = z;
        recoveryAxis = -1;
        rapidSamples=0;
        heading = outgoing = d;
        decided = time;
        phase = progress;
        crossing = time + (1.0 - progress) * period;
        covered = blind;
        return z;
    }

    /**
     * Return a new tile or -1 for no decision. Read heading and phase on success.
     * previous is the most recent planned tile. canForecast requires a retained
     * path with at least two directions, including the previous chosen exit.
     */
    int next(long time, boolean eyes, double px, double py, int direction,
             int previous, boolean canForecast) {
        corrected=-1;
        boolean valid = eyes && direction >= 0 && direction < 4 && px > 0 && py > 0;
        double x = (px - X0) / SX, y = (py - Y0) / SY;
        if (quickUntil>0 && time>quickUntil) ordinary(time,expected(time));
        if (previous != anchor || time - decided > 314) {
            anchor = -1;
            approachPeriod=0;
            samples=0;
            period = rapidUntil>time ? 85.5 : quickUntil>0 ? SPEED_PERIOD : PERIOD;
        }
        if(valid&&direction!=dashCourse)checkBoostUntil=0;
        boolean measuredSpeed=valid && observeSpeed(time,x,y,direction);
        if(measuredSpeed&&rapidUntil>time){
            anchor=-1;
            return start(time,x,y,direction,previous);
        }
        if (anchor < 0) {
            if (!valid) return -1;
            return decided == 0 ? start(time, x, y, direction, previous)
                    : recover(time, x, y, direction, previous, measuredSpeed);
        }
        double expected = expected(time);
        boolean turning = heading != outgoing;
        boolean exit = valid && (!turning || expected >= -.35)
                && inLane(x, y, direction, outgoing, expected);
        boolean approach = valid && !exit && inLane(x, y, direction, heading, expected);
        // Contact can halt the approach, making a queued turn land
        // one tile early. Two moving observations on the new axis
        // outweigh the stored route, which now belongs to another lane.
        if(valid&&!exit&&!approach&&direction==outgoing&&quickUntil==0
                &&(turning||covered)&&time-decided>=100&&time-decided<=280){
            double across=DX[outgoing]==0?x-anchor%COL:y-anchor/COL;
            double advance=along(x,y,outgoing);
            int offset=(int)Math.round(across);
            // A turn can already be a full cell along the parallel lane
            // by the time both eyes are clear again. Wait for two readings
            // at the measured pace before overriding the old heading.
            boolean shiftedAhead=advance>=.74&&advance<=1.45;
            if(Math.abs(offset)==1&&Math.abs(offset-across)<.18&&
                    (advance>=-.10&&advance<.58||shiftedAhead)){
                int origin=tile(anchor%COL+(DX[outgoing]==0?offset:0),anchor/COL+(DY[outgoing]==0?offset:0));
                int z=origin<0?-1:tile(origin%COL+DX[outgoing],origin/COL+DY[outgoing]);
                long delta=time-shiftedAt;
                double travel=advance-shiftedProgress;
                if(z>=0&&origin==shiftedTile&&direction==shiftedDirection&&delta>=15&&delta<=95
                        &&travel>.075&&Math.abs(travel-delta/period)<.15){
                    if(shiftedAhead){
                        if(shiftedProgress<.74||advance<.94){
                            shiftedAt=time;shiftedProgress=advance;
                            return -1;
                        }
                        int forward=tile(z%COL+DX[outgoing],z/COL+DY[outgoing]);
                        if(forward<0)return -1;
                        behind=origin;
                        origin=z;
                        z=forward;
                        advance-=1;
                    }
                    shiftedTile=-1;
                    samples=0;
                    observed=time;
                    anchor=corrected=origin;
                    return decide(time,z,direction,advance,false);
                }
                shiftedDirection=direction;shiftedTile=origin;shiftedAt=time;shiftedProgress=advance;
                return -1;
            }
        }
        int d = exit ? outgoing : heading;
        double progress = along(x, y, d);
        if (exit || approach) {
            forecastCount = 0;
            // Reconcile the step clock with the measured motion, leaving some
            // margin for frame quantization and the pivot of the eye sprite.
            double residual = Math.max(-35, Math.min(35, (expected - progress) * period));
            if (time > observed) {
                crossing += residual * .24;
                if (quickUntil>0) {
                    period=rapidUntil>time?85.5:Math.max(111,Math.min(134,period+residual*.015));
                    checkPace(time,progress,residual,d);
                } else {
                    period = Math.max(170, Math.min(200, period + residual * .015));
                }
                observed = time;
            }
        }
        boolean fast=quickUntil>0;
        if (time - decided < (rapidUntil>time?52:fast?68:110)) return -1;
        double late = time - crossing;
        if (late < (fast?-51:-12)) return -1;
        if (exit || approach) {
            // At 121 ms a turn has to be sent while the previous key's effect
            // is still travelling through the display. Honor the queued exit.
            if (approach && fast && late<=8) d=outgoing;
            else if (approach && (late < 24 || progress < .095)) return -1;
            if (progress < (fast?-.48:-.15)) return -1;
            if (progress > .55) return -1;
        } else {
            // While the pickup text covers the eyes the prior route already
            // specifies the next move. Never infer another cell from a blank
            // screen once the brief forecast window or path has expired.
            if (!canForecast || late < (fast?-43:0) || late > (fast?42:68) ||
                    time - observed > BODY_LIMIT || forecastCount>=5)
                return -1;
            if ((forecastCount>=2 || time-observed>COVER_LIMIT) && (bodyAt<0 || time-bodyAt>45))
                return -1;
            d = outgoing;
        }
        int z = tile(anchor % COL + DX[d], anchor / COL + DY[d]);
        if (z < 0) return -1;
        return decide(time, z, d, late / period, !exit && !approach);
    }
}
