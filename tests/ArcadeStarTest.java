package dev.gbppimentel.zzz;

/** Synthetic chevrons, glints and collision markers in a blank image. */
final class ArcadeStarTest {
    private static void chevrons(int[] p,int k,int u,int v) {
        for(int sign=-1;sign<=1;sign+=2)for(int i=3;i<=6;i++){
            int z=k+i*sign*v+((i-3)*3+2)/4*u;
            p[z]=0xffffffff;
            p[z+u]=0xfff2e7d7;
        }
    }
    private static void template(int d, boolean rainbow,int color) {
        ArcadeStar c=new ArcadeStar();
        int[] pixels=new int[960*540];
        int k=198*960+381;
        int u=new int[]{1,960,-1,-960}[d],v=(d&1)==0 ? 960 : 1;
        for(int a=-7;a<=7;a++)for(int b=-7;b<=7;b++)
            pixels[k+960*a+b]=color;
        chevrons(pixels,k,u,v);
        if(c.find(pixels,385,199,30)!=d || c.x!=381 || c.y!=198 || c.rainbow!=rainbow)
            throw new AssertionError("Chevron direction or tint "+d);
        if(c.find(pixels,320,505,910)>=0)
            throw new AssertionError("Impossible jump after a covered pickup");
        if(ArcadeStar.crossed(pixels,381,198,d))throw new AssertionError("Active head");
    }
    private static void coolPhase(int d) {
        int[] p=new int[960*540];
        int k=198*960+381;
        int u=new int[]{1,960,-1,-960}[d],v=(d&1)==0?960:1;
        ArcadeStar eyes=new ArcadeStar();
        // Measured yellow, green and cyan along the star trail.
        int[] ramp={0xfffffb49,0xffedff4d,0xffdbff4f,0xffc7ff53,0xffb4ff55,
                0xffa2ff57,0xff90ff5b,0xff7dff5e,0xff68ff61,0xff64ff76,
                0xff5ffe8e,0xff5afe9f,0xff56feb1,0xff53fec1,0xff50fecf,0xff4efede};
        for(int i=-7;i<=7;i++)for(int j=-7;j<=7;j++)p[k+i*v+j*u]=ramp[8+j];
        chevrons(p,k,u,v);
        if(eyes.find(p,381,198,30)!=d || !eyes.rainbow || eyes.x!=381 || eyes.y!=198)
            throw new AssertionError("Green transition "+d);
        // A purple segment next to bright horizontal strokes can have
        // the same center color as the head, without angled eyes.
        for(int i=-7;i<=7;i++)for(int j=-7;j<=7;j++)
            p[k+i*v+j*u]=Math.abs(i)>=3&&Math.abs(i)<=6&&Math.abs(j)<=1?0xffffffff:0xff7551fc;
        if(eyes.find(p,381,198,30)>=0)throw new AssertionError("Straight glint "+d);
        // A score flash does not have a continuous patch behind its eyes.
        for(int i=-7;i<=7;i++)for(int j=-7;j<=7;j++)
            p[k+i*v+j*u]=(j<0&&j%2==0)?0xfffe6035:0xff6362ff;
        chevrons(p,k,u,v);
        if(eyes.find(p,381,198,30)>=0)throw new AssertionError("Score particle "+d);
    }
    private static void crossed(int d) {
        int[] pixels=new int[960*540];
        int center=286*960+544;
        int u=(d&1)==0 ? 1 : 960, v=(d&1)==0 ? 960 : 1;
        for(int i=-7;i<=7;i++)for(int j=-7;j<=7;j++)
            pixels[center+i*u+j*v]=0xfffe492b;
        for(int side:new int[]{-4,3}) {
            int origin=center-u+side*v;
            for(int i=0;i<4;i++) {
                pixels[origin+i*u+i*v]=0xffffffff;
                pixels[origin+i*u+(3-i)*v]=0xffffffff;
            }
        }
        if(!ArcadeStar.crossed(pixels,544,286,d))throw new AssertionError("Missed collision "+d);
        // One X alone must never stop a turn.
        for(int i=1;i<=7;i++)for(int j=-7;j<=7;j++)pixels[center+i*v+j*u]=0xfffe492b;
        if(ArcadeStar.crossed(pixels,544,286,d))throw new AssertionError("Single mark "+d);
    }
    private static void glint() {
        ArcadeStar c=new ArcadeStar();
        int[] pixels=new int[960*540];
        int k=224*960+445;
        for(int i=-7;i<=7;i++)for(int j=-7;j<=7;j++)pixels[k+i+j*960]=0xff84ffb2;
        for(int i=3;i<=6;i++)for(int s:new int[]{-1,1})
            pixels[k+i*s-((i-3)*3+2)/4*960]=0xffffffff;
        if(c.find(pixels,445,224,30)>=0)throw new AssertionError("Green pickup assigned to player");
        if(c.find(null,445,224,10)>=0 || c.find(new int[1],445,224,10)>=0)
            throw new AssertionError("Invalid pixel buffer");
    }
    public static void main(String[] args) {
        for (int d=0;d<4;d++) {
            template(d,true,0xfffed59b);
            template(d,true,0xfffe69e5);
            template(d,true,0xff58f9ff);
            template(d,true,0xff6362ff);
            template(d,true,0xff7367ff);
            template(d,true,0xff6073ff);
            coolPhase(d);
            template(d,false,0xfffe6035);
            crossed(d);
        }
        glint();
        System.out.println("Snake Duel star and collision checks passed");
    }
}
