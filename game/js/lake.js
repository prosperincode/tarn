'use strict';
/* ===================================================================== THE LAKE (WebGL2, no rules)
   One surface of water and light. The view hands over a plain list of what is where; this file only draws it.
   Everything is worked out per pixel: sky and hills once, their reflection through the ripples, and each stone as a solid
   lit by the same sun. If WebGL2 is missing or its context is lost, view.js draws the flat version from art.js instead. */
const Lake = (() => {
  const HEAD = `#version 300 es
precision highp float;
uniform vec2 uR,uSun,uCam;uniform float uHy,uT,uE,uPx,uGlow,uDisc,uStar,uPaint;
uniform vec3 cSky0,cSky1,cSky2,cSun,cMist,cDeep,cMid,cKey,cAmb,cHill[4];
/* the lake is as wide as the window, but everything in it has the size it has in the board's box: where the box begins, how wide it is, and how
   many boxes wide the hills go on to each side of it, 0 on a phone */
uniform vec3 uBox;
uniform sampler2D uN,uRidge,uWave;
float across(float x){return (x-uBox.x)/uBox.y;}
/* the ripples live in the box. The more of the lake there is beside it, the earlier they fade out before its edge, or the edge could be seen */
vec2 rip(vec2 p){float x=across(p.x);vec2 r=texture(uWave,vec2(x,(p.y-uHy)/(uR.y-uHy))).rg;
  return uBox.z>0.?r*smoothstep(0.,min(.24,uBox.x/uBox.y*2.),min(x,1.-x)):r;}
`;
  const VS_FULL = `#version 300 es
void main(){vec2 p=vec2(float((gl_VertexID<<1)&2),float(gl_VertexID&2));gl_Position=vec4(p*2.-1.,0.,1.);}`;

  /* four tiling noises, drawn once at start-up: two soft ones, a fine grain, and cells for speckles */
  const FS_NOISE = `#version 300 es
precision highp float;out vec4 o;
vec2 h2(vec2 p,float P,float s){p=mod(p,P)+s*17.3;vec3 q=fract(vec3(p.xyx)*vec3(.1031,.1030,.0973));q+=dot(q,q.yzx+33.33);return fract((q.xx+q.yz)*q.zy);}
float pn(vec2 p,float P,float s){vec2 i=floor(p),f=p-i,u=f*f*f*(f*(f*6.-15.)+10.);
#define G(a) dot(h2(i+a,P,s)*2.-1.,f-a)
return mix(mix(G(vec2(0)),G(vec2(1,0)),u.x),mix(G(vec2(0,1)),G(vec2(1)),u.x),u.y);}
float fbm(vec2 u,float P,float s){float v=0.,a=1.;for(int i=0;i<5;i++){v+=a*pn(u*P,P,s+float(i));P*=2.;a*=.5;}return v;}
void main(){vec2 u=gl_FragCoord.xy/512.;vec2 c=u*48.,i=floor(c);float d=9.;
for(int y=-1;y<2;y++)for(int x=-1;x<2;x++){vec2 g=vec2(x,y);d=min(d,length(g+h2(i+g,48.,9.)-(c-i)));}
o=vec4(.5+.62*fbm(u,4.,1.),.5+.62*fbm(u,8.,7.),.5+.8*fbm(u,64.,3.),d);}`;

  /* what stands above the water line. q.x: 0..1 across the box, q.y: height above the horizon in widths of the box */
  const FAR = `
float hash(vec2 p){vec3 q=fract(vec3(p.xyx)*.1031);q+=dot(q,q.yzx+33.33);return fract((q.x+q.y)*q.z);}
vec3 far(vec2 q,float px,float soft){
  float h=max(q.y,0.);
  vec3 c=mix(cSky2,cSky1,smoothstep(0.,.34,h));c=mix(c,cSky0,smoothstep(.2,.95,h));
  vec2 s=q-uSun;s.y*=1.08;float r=length(s),g=exp(-r*3.4)*uGlow,g2=exp(-r*r*46.)*uGlow;
  if(uStar>0.&&soft<.5){vec2 k=q*46.,i=floor(k);float z=hash(i);vec2 o=vec2(hash(i+7.),hash(i+13.))*.6+.2;
    c+=vec3(.8,.88,1.)*step(.8,z)*smoothstep(.055*(.5+z),0.,length(k-i-o))*uStar*(.55+.25*sin(uT*.5+z*90.))*smoothstep(.1,.5,h);}
  /* high in the reflection the clouds have faded out, and no hill is taller than .21, so neither is worked out there */
  if(soft<.5||h<1.1){
  float a=texture(uN,vec2(q.x*.30+uT*.0010,h*1.05+.13)).r,b=texture(uN,vec2(q.x*.62-uT*.0006,h*3.4+.4)).g;
  float cl=smoothstep(.47,.80,a*.74+b*.32)*smoothstep(.02,.22,h);
  c=mix(c,mix(mix(cSky1,cSky0,.35),cSun,clamp(g*1.5+.12,0.,1.)),cl*mix(.62,.20,soft)*(1.-soft*smoothstep(.5,1.1,h)));}
  /* light is added the way film takes it: the brighter the sky already is, the less it gains */
  c+=(1.-c)*cSun*(g*.52+g2*.62);
  float R=.050;c=mix(c,max(c,mix(cSun,vec3(1.,.985,.95),.6)),smoothstep(R+px+.004*soft,R-px-.004*soft,r)*uDisc);
  if(q.y>.21+px)return c;
  float k=clamp(floor(q.x),-uBox.z,uBox.z);vec4 H=texture(uRidge,vec2(q.x-k,(k+2.5)/5.));
  for(int i=0;i<4;i++){float d=H[i]-q.y,m=smoothstep(-px*.7,px*.7,d);if(m<=0.)continue;
    float w=clamp(d/max(H[i],.01),0.,1.),fi=float(i);
    vec3 k=mix(cHill[i],cMist,(.62-fi*.12)*w*w+.05);
    k+=cSun*exp(-d*70.)*g*(.55-fi*.08);
    k*=.96+.10*texture(uN,vec2(q.x*2.3+fi*.3,q.y*4.)).r;
    c=mix(c,k,m);}
  return c;}
float veil(float x,float d){float a=texture(uN,vec2(x*.42+uT*.0032,d*.55+uT*.0006)).r,b=texture(uN,vec2(x*.85-uT*.0021,d*1.3+.3)).g;
  return smoothstep(.30,.86,a*.62+b*.44);}
vec2 breeze(vec2 p){float t=max((p.y-uHy)/(uR.y-uHy),0.),z=1./(t+.10);vec2 w=vec2((across(p.x)-.5)*z*.55+.5,z*.62);
  vec4 a=texture(uN,w*vec2(.55,.8)+uT*vec2(.004,.010)),b=texture(uN,w.yx*vec2(.9,1.3)+uT*vec2(-.008,.005));
  float patchy=smoothstep(.35,.75,texture(uN,w*.12+uT*.0016).g);
  return (vec2(a.r+b.g,a.g+b.r)-1.)*(.35+.65*patchy);}
vec3 dith(vec3 c){return c+(hash(gl_FragCoord.xy)-.5)/200.;}
`;
  const FS_SCENE =
    HEAD +
    FAR +
    `out vec4 o;
void main(){
  vec2 p=vec2(gl_FragCoord.x,0.)*uPx;p.y=uR.y-gl_FragCoord.y*uPx;
  if(uPaint>0.){vec4 j=texture(uN,p/uBox.y*1.7);p+=(vec2(j.r,j.g)-.5)*uBox.y*.055*uPaint;p+=(texture(uN,p/uBox.y*5.).gr-.5)*uBox.y*.022*uPaint;}
  float W=uBox.y,x=across(p.x),d=p.y-uHy,px=uPx/W;vec3 c;
  if(d<0.){c=far(vec2(x,-d/W),px,0.);}
  else{
    float t=d/(uR.y-uHy);
    vec2 b=breeze(p),r=rip(p),n=b*mix(.55,.30,t)+r;
    float dw=d/W;
    vec2 q=vec2(x+b.x*.030*(.3+t)+r.x*.060,dw+(b.y*.13+r.y*.42)*(.12+dw));
    vec3 sky=far(vec2(q.x,max(q.y,.0015)),px+.004+t*.01,1.);
    float F=mix(mix(.34,.62,uE),.97,exp(-t*mix(3.6,2.2,uE)));
    F=clamp(F+r.y*.30+b.y*.05,.08,1.);
    vec3 body=mix(cMid,cDeep,smoothstep(.0,.85,t));
        c=mix(body,sky,F);
    /* ripples: the side that faces the light catches it, the back of the wave shows the deep */
    float s=r.y*.9+r.x*.45*clamp((uSun.x-x)*3.,-1.,1.);
    c+=cSun*clamp(s,0.,.6)*.44*(.55+.45*uGlow);c*=1.-clamp(-s,0.,.6)*.62;
    /* the sun's path: slow, separate glints that never blink */
    float dx=(x-uSun.x)+n.x*.10,wd=.045+.13*t;
    float path=exp(-dx*dx/(wd*wd))*(1.-smoothstep(.08,.62,t)*mix(1.,.55,uE));
    if(path>.0005){
    float z=1./(t+.07);vec2 w=vec2((x-uSun.x)*z*1.5,z*2.1);
    float g=texture(uN,w*vec2(.5,1.7)+vec2(uT*.006,uT*.011)).g*texture(uN,w*vec2(.8,2.3)+vec2(-uT*.007,uT*.004)).r;
    g=smoothstep(.27,.44,g+s*.22-t*.05);
    c+=(1.-c*.7)*cSun*g*path*mix(mix(1.,.5,smoothstep(.1,.35,t)),1.,uE)*(.12+.66*uGlow);}
    c+=(1.-c)*cSun*exp(-dx*dx/(wd*wd*1.6))*.22*uGlow*(1.-t);
  }
  /* mist lies on the far water and hides the seam */
  float hm=abs(d)/W,m=exp(-hm*hm*mix(130.,60.,uE)*(d<0.?2.6:1.));
  if(m>.0005)m*=.22+.70*veil(x,d/W);
  m=max(m,exp(-hm*hm*9000.)*.72);
  c=mix(c,mix(cMist,cSun,.22*uGlow*exp(-abs(x-uSun.x)*4.)),m*.86);
  c=mix(c,cSky0*.62,.62*(1.-smoothstep(0.,.23,p.y/W))*(1.-.35*uE));
  vec2 v=p/uR-.5;c*=1.-dot(v,v)*(.20+.26*uE);
  if(uPaint>0.){float pg=texture(uN,gl_FragCoord.xy*uPx/90.).b;c*=1.+(pg-.5)*.16*uPaint;}
  o=vec4(dith(c),1.);}`;

  /* stones, quartz, moss and spires. Each is a solid cut by a ray, so the light and the camera can move freely */
  const VS_OBJ =
    HEAD +
    `layout(location=0) in vec4 a0;layout(location=1) in vec4 a1;layout(location=2) in vec4 a2;layout(location=3) in vec4 a3;
out vec2 vP;flat out vec4 v0,v1,v2,v3,vF[10];
float hash(vec2 p){vec3 q=fract(vec3(p.xyx)*.1031);q+=dot(q,q.yzx+33.33);return fract((q.x+q.y)*q.z);}
/* the faces of a quartz or a spire: which way each looks and how far out it is. Worked out here, once, and not for every dot */
vec4 plane(int i,float k,float s){float f=float(i),h1=hash(vec2(s,f+3.)),h2=hash(vec2(f+9.,s*1.3));
  if(k<1.5){ /* quartz: six sides, a cut crown, a flat foot */
    if(i<6){float a=f*1.0472+s+h1*.55;float e=-.06+.24*h2;return vec4(cos(a)*sqrt(1.-e*e),e,sin(a)*sqrt(1.-e*e),.80+.14*h1);}
    if(i<9){float a=f*2.0944+s*1.7+h1;float e=.62+.22*h2;return vec4(cos(a)*sqrt(1.-e*e),e,sin(a)*sqrt(1.-e*e),.84);}
    return vec4(0.,-1.,0.,.94);}
  /* spire: steep faces that meet near the top */
  if(i<6){float a=f*1.0472+.45+h1*.6,e=.50+.16*h2;return vec4(cos(a)*sqrt(1.-e*e),e,sin(a)*sqrt(1.-e*e),e*(.90+.22*h1));}
  float a=f*2.0944+s+h1*2.,e=.16+.12*h2;return vec4(cos(a)*sqrt(1.-e*e),e,sin(a)*sqrt(1.-e*e),.66+.12*h1);}
void main(){if(a1.y>.5&&(a1.y<1.5||a1.y>2.5))for(int i=0;i<10;i++)vF[i]=plane(i,a1.y,a1.z);
  vec2 k=vec2(float(gl_VertexID&1),float((gl_VertexID>>1)&1))*2.-1.;
  float a=a0.w,h=a*(a1.x*uCam.x*1.35+uCam.y*1.25)+6.,m=a3.x;
  float cy=a0.y+(m>.5?1.:-1.)*a0.z*uCam.x;
  vec2 p=vec2(a0.x,cy)+k*vec2(a*1.32+5.,h+(m>.5?a*.25:0.));
  if(m>.5)p.y=max(p.y,a0.y-a*uCam.y*1.2);
  vP=p;v0=a0;v1=a1;v2=a2;v3=a3;gl_Position=vec4(p.x/uR.x*2.-1.,1.-p.y/uR.y*2.,0.,1.);}`;
  const FS_OBJ =
    HEAD +
    FAR +
    `in vec2 vP;flat in vec4 v0,v1,v2,v3,vF[10];out vec4 o;
/* v0: x, water line y, height of centre, radius. v1: flatness, kind, seed, tilt. v2: colour, touching (1 below, 2 above). v3: mirror, alpha, lift glow, fade */
float bump(vec3 d,float s){float y2=d.y*d.y;return .25*y2*(1.-y2)+.050*sin(d.x*2.3+s*1.7+d.y*1.3)+.040*sin(d.z*2.9+s*2.9)+.030*sin(d.x*3.9-d.z*2.7+s*4.1)+.022*sin(d.y*4.6+d.x*2.2+s*.7);}
void main(){
  float a=v0.w,m=v3.x,s=v1.z,kd=v1.y;bool rock=kd>2.5,quartz=kd>.5&&kd<1.5,moss=kd>1.5&&kd<2.5;
  vec2 p=vP;float dist=max(p.y-v0.y,0.);
  float cphi=uCam.x,sphi=uCam.y;vec2 l;
  if(m>.5){vec2 b=breeze(p),r=rip(p);p.x+=(b.x*.10+r.x*.55)*(4.+dist*.5);p.y+=(b.y*.16+r.y*.70)*(5.+dist*.55);
    l=vec2(p.x-v0.x,(p.y-v0.y)-v0.z*cphi)/a;sphi=-sphi;}
  else l=vec2(p.x-v0.x,(v0.y-p.y)-v0.z*cphi)/a;
  float ct=cos(v1.w),st=sin(v1.w);l=vec2(l.x*ct+l.y*st,-l.x*st+l.y*ct);
  vec3 V=vec3(0.,sphi,cphi),O=vec3(l.x,l.y*cphi,-l.y*sphi)+V*6.,D=-V;
  vec3 rad=vec3(1.,v1.x,rock?.8:.86);
  vec3 q0=O/rad,qd=D/rad,P,N;float cov,edge=9.,px=uPx/a*(m>.5?2.6:1.);
  if(quartz||rock){
    float tn=-99.,tf=99.;
    for(int i=0;i<10;i++){if(rock&&i>8)break;vec4 pl=vF[i];float nd=dot(pl.xyz,qd),t=(pl.w-dot(pl.xyz,q0))/nd;
      if(nd<0.){if(t>tn){edge=t-tn;tn=t;N=pl.xyz;}else edge=min(edge,tn-t);}else tf=min(tf,t);
      if(tn>tf)discard;}
    cov=clamp((tf-tn)/(px*4.),0.,1.);if(cov<=0.)discard;edge=mix(1.,edge/max(1.,px*24.),smoothstep(.03,.22,tf-tn));P=O+D*tn;N=normalize(N/rad);
  }else{
    float A=dot(qd,qd),B=dot(q0,qd),C=dot(q0,q0),tc=-B/A;vec3 qc=q0+qd*tc;float mn=length(qc),R=1.+bump(qc/max(mn,1e-4),s);
    if(moss)R+=.05*(texture(uN,vec2(atan(qc.y,qc.x)*1.1,s)).b-.35)*smoothstep(-.3,.4,qc.y);
    cov=clamp((R-mn)/(px*1.5)+.5,0.,1.);if(cov<=0.)discard;
    float t=tc;vec3 q=qc;for(int i=0;i<3;i++){t=(-B-sqrt(max(B*B-A*(C-R*R),0.)))/A;q=normalize(q0+qd*t);R=1.+bump(q,s);}
    vec2 e=vec2(.07,0.);float b0=R-1.;vec3 g=vec3(bump(normalize(q+e.xyy),s),bump(normalize(q+e.yxy),s),bump(normalize(q+e.yyx),s))-b0;
    N=normalize((q-(g-q*dot(g,q))/.07)/rad);P=O+D*t;}
  float up=(v0.z+P.y*a)/a; /* height of this point above the water, in radii */
  if(m>.5&&up<0.)discard;
  /* the stone's own markings */
  vec2 uv=vec2(P.x,P.y*1.1-P.z*.8)*.21+vec2(s*.137,s*.313);
  vec4 t1=texture(uN,uv),t2=texture(uN,uv*3.1);
  vec3 c=v2.rgb;float gl=.10;
  if(quartz){float cloud=t1.r*.6+t2.g*.4;c=mix(vec3(.90,.92,.96),vec3(1.,.99,.97),smoothstep(.3,.7,cloud));N=normalize(N+(vec3(t2.r,t2.g,t2.b)-.5)*.10);gl=.55;}
  else if(rock){float str=texture(uN,vec2(P.x*.05+s,P.y*.55+P.x*.10)).r;c*=.70+.50*smoothstep(.3,.7,str);c*=1.-.35*smoothstep(.035,.0,abs(fract(P.y*2.3+P.x*.35+t1.r*.5)-.5));c=mix(c,vec3(.56,.56,.46),smoothstep(.60,.70,t1.g)*.30*smoothstep(.1,.6,up));
    N=normalize(N+(vec3(t2.r,t2.g,t2.b)-.5)*vec3(.30,.34,.25));gl=.05;}
  else{
    c*=.80+.42*t1.r;c*=.90+.22*t2.g;float sp=t2.a*(.75+.5*t2.b);
    float sharp=1.-uPaint*.8;
    c=mix(c,c*1.55+.05,smoothstep(.26,.15,sp)*.55*sharp);c=mix(c,c*.52,smoothstep(.66,.78,t2.b)*.5*sharp);
    float hv=hash(vec2(s,4.));if(hv<.46&&!moss){vec3 vn=normalize(vec3(hash(vec2(s,5.))-.5,1.1,hash(vec2(s,6.))-.5));
      float w=dot(P,vn)+(t1.g-.5)*.16-(hash(vec2(s,7.))-.5)*.34*v1.x*2.;
      float ln=smoothstep(.030,.012,abs(w))+.7*smoothstep(.016,.006,abs(w-.085))*step(hv,.24);c=mix(c,vec3(.90,.87,.80),ln*.72);}
    N=normalize(N+(vec3(t2.r,t2.g,t1.b)-.5)*.17);
    if(moss){vec4 f=texture(uN,uv*4.6);float mk=smoothstep(.02,.34,N.y+(t1.r-.5)*1.3+up*.15);
      vec3 mc=mix(vec3(.17,.23,.12),vec3(.50,.56,.27),smoothstep(.25,.75,f.r*.55+f.b*.5));c=mix(c,mc,mk);N=normalize(N+(vec3(f.r,f.g,f.b)-.5)*1.1*mk);gl=mix(.1,.0,mk);}}
  /* water darkens stone to a bit over half and deepens its colour; the line it leaves is never quite level */
  float wet=smoothstep(.20,.09,up+(t1.r-.5)*.16);
  if(!quartz){float lu=dot(c,vec3(.3,.6,.1));c=mix(c,mix(vec3(lu),c,1.35)*.56,wet);}gl=mix(gl,.8,wet);
  /* one low sun behind the hills, the open sky above, the lake below */
  vec3 L=normalize(vec3((uSun.x-across(v0.x))*.8+.16,mix(.86,.42,uE),mix(-.42,-.62,uE)));
  float nl=dot(N,L),lit=smoothstep(-.35,1.,nl);
  float occ=1.;if(mod(v2.a,2.)>.5)occ*=mix(.40,1.,smoothstep(-1.,-.15,P.y/v1.x));
  if(v2.a>1.5)occ*=mix(1.,.50,smoothstep(.50,.92,P.y/v1.x)*smoothstep(1.0,.5,length(P.xz)));
  vec3 amb=mix(mix(cDeep,cMid,.45)*.85,cAmb,N.y*.5+.5);amb+=cSky2*.20*clamp(-N.z*.6+.3,0.,1.);
  vec3 k=c*(amb*(.86+.20*max(N.z,0.))+cKey*lit*1.02)*occ;
  float fr=pow(clamp(1.-abs(dot(N,vec3(0.,sphi,cphi))),0.,1.),3.);
  k+=mix(cSky2,cSun,.5)*fr*smoothstep(-.15,.75,N.y-N.z*.35)*(.40+.45*uGlow)*occ;
  vec3 Hv=normalize(L+vec3(0.,sphi,cphi));k+=cSun*pow(max(dot(N,Hv),0.),quartz?60.:26.)*gl*(.35+.65*uGlow)*occ;
  if(quartz){float th=clamp(.55-.35*N.z+.30*l.y,0.,1.);k=k*1.12+.03;k=mix(k,mix(cSun,vec3(.96,.97,1.),.35)*(.80+.20*uGlow),.24+.44*th*(.6+.4*uE));k+=vec3(.55)*smoothstep(.05,.0,edge)*.42;k*=1.-.16*smoothstep(.13,.05,edge)*smoothstep(.02,.05,edge);}
  if(rock){ /* against the light a spire is nearly black, with one bright face and lit edges, so it reads in either light */
    float face=smoothstep(.45,.80,dot(N,normalize(vec3(.80,.42,.42)))),dusk=smoothstep(0.,.5,uStar);
    k=mix(k*mix(.52,.36,dusk),c*(cAmb*.9+mix(cSky2,cSun,.5)*.75)*mix(1.05,1.5,dusk),face)*mix(.75,1.,smoothstep(0.,1.2,up));
    k+=mix(cSky2,cSun,.6)*(smoothstep(clamp(fwidth(edge)*2.,.05,.3),.0,edge)*(.20+.55*smoothstep(-.1,.6,N.y-N.z*.6))+smoothstep(1.,1.75,up)*.16);}
  float al=cov*v3.y;
  if(m>.5){float F=mix(.50,.80,uE);k=mix(k,mix(cMid,cDeep,.4),.26);al*=F*exp(-dist/a*mix(.42,.16,uE))*smoothstep(0.,.05,up);
    float z=texture(uN,vec2(across(vP.x)*1.3,vP.y/uBox.y*7.+uT*.01)).g;al*=.80+.34*z;}
  else{
    k+=cSun*v3.z*.16*(.4+lit);
    if(up<0.){float dp=-up;k=mix(k,mix(cMid,cDeep,.6),clamp(.42+dp*2.,0.,1.));al*=exp(-dp*5.5);}
    float ln=exp(-abs(up*a)*1.1);k+=(cSky2*.5+cSun*.25)*ln*.26*step(-.5/a,up);}
  k=min(k,.66)+.34*(1.-exp(-max(k-.66,0.)/.34));k=mix(k,cMist,v3.w);
  o=vec4(dith(k)*al,al);}`;

  /* rings, dots, soft shadows and numbers: flat marks that lie on the water or sit on top */
  const VS_MARK =
    HEAD +
    `layout(location=0) in vec4 a0;layout(location=1) in vec4 a1;layout(location=2) in vec4 a2;out vec2 vP;flat out vec4 v0,v1,v2;
void main(){vec2 k=vec2(float(gl_VertexID&1),float((gl_VertexID>>1)&1))*2.-1.;vec2 e=vec2(a0.z,a0.z*a0.w)+a1.x*2.+5.;
  vec2 p=a0.xy+k*e;vP=p;v0=a0;v1=a1;v2=a2;gl_Position=vec4(p.x/uR.x*2.-1.,1.-p.y/uR.y*2.,0.,1.);}`;
  const FS_MARK =
    HEAD +
    `uniform sampler2D uGlyph;in vec2 vP;flat in vec4 v0,v1,v2;out vec4 o;
/* v0: x, y, radius, squash. v1: width, type, value, alpha. v2: colour, bend with the ripples */
void main(){vec2 p=vP;if(v2.a>0.&&vP.y>uHy)p+=rip(p)*7.*v2.a;
  vec2 d=p-v0.xy;float ty=v1.y;vec3 c=v2.rgb;float al;
  if(ty>2.5){vec2 u=d/v0.z*.5+.5;if(u.x<0.||u.x>1.||u.y<0.||u.y>1.)discard;float n=v1.z;u=(vec2(mod(n,8.),floor(n/8.))+u)/vec2(8.,4.);al=texture(uGlyph,u).a;}
  else{vec2 e=vec2(1.,1./v0.w);float r=length(d*e),g=length(d*e*e)/max(r,1e-3),s=(r-v0.z)/max(g,1e-3);
    if(ty<.5){float w=v1.x*.5;al=clamp(w-abs(s)+.6,0.,1.)*min(1.,v1.x+.3);
      float sh=clamp(w-abs(s-w*1.1)+1.4,0.,1.)*.40;vec3 dk=mix(cDeep,vec3(0.),.3);float t=al+sh*(1.-al);c=mix(dk,c,al/max(t,1e-3));al=t;
      al+=exp(-abs(s)*.35)*v1.z*.5*(1.-al);}
    else if(ty<1.5)al=clamp(.5-s,0.,1.);
    else al=pow(clamp(1.-r/v0.z,0.,1.),1.4);}
  al*=v1.w;if(al<=0.002)discard;o=vec4(c*al,al);}`;

  const rgb = (h) => (typeof h === 'string' ? hexRgb(h).map((v) => v / 255) : h);
  const U3 = ['Sky0', 'Sky1', 'Sky2', 'Sun', 'Mist', 'Deep', 'Mid', 'Key', 'Amb'];

  /* five places on one lake: the hills of shores 2 to 5, far to near. The first is in open(). x runs from 0 to 1, w is a slow wave and r one with sharp
     tops, both by number and by how often they turn. No hill may be taller than .205, see FAR. wood: how tall its trees are, and how close
     they stand. The sun is at .66 */
  const swell = (v) => ((v = Math.max(0, Math.min(1, v))), v * v * (3 - 2 * v)),
    aside = (x, from, to) => swell((Math.abs(x - 0.66) - from) / (to - from));
  const PLACES = [
    null,
    /* Moss: close, round and wooded */
    {
      seed: 34,
      wood: [0.006, 0.024, 0.0022, 0.0075],
      hills: (x, w, r) => [
        0.108 + 0.022 * w(0, 3.4) + 0.008 * w(1, 9),
        0.09 + 0.022 * w(4, 4.6) + 0.006 * w(5, 13) + 0.002 * r(7, 60),
        0.062 + 0.02 * w(8, 5.2) + 0.005 * w(9, 15) + 0.003 * r(10, 75),
        0.02 + 0.014 * w(12, 5.1) + 0.004 * w(13, 19) + 0.002 * w(14, 43),
      ],
    },
    /* Spires: high and steep */
    {
      seed: 23,
      wood: [0.003, 0.007, 0.002, 0.012],
      hills: (x, w, r) => [
        0.062 + 0.098 * r(0, 5.3) ** 1.6 + 0.032 * r(1, 13) + 0.008 * r(2, 41),
        0.042 + 0.07 * r(4, 7.4) ** 1.5 + 0.018 * r(5, 19) + 0.005 * r(6, 53),
        0.024 + 0.034 * r(8, 9.7) ** 1.4 + 0.009 * r(9, 27),
        0.006 + 0.012 * r(12, 8.2) ** 2,
      ],
    },
    /* Quartz: far away and flat, so most of it is sky */
    {
      seed: 25,
      wood: [0.001, 0.003, 0.002, 0.02],
      hills: (x, w) => [0.04 + 0.009 * w(0, 2.6) + 0.003 * w(1, 8), 0.027 + 0.006 * w(4, 3.7) + 0.0015 * w(5, 14), 0.016 + 0.004 * w(8, 4.4), 0.004 + 0.003 * w(12, 5)],
    },
    /* The ring: a bowl, open where the sun comes up */
    {
      seed: 26,
      wood: [0.004, 0.012, 0.0022, 0.007],
      hills: (x, w, r) => [
        0.03 + 0.105 * aside(x, 0.02, 0.5) + (0.3 + aside(x, 0.05, 0.4)) * (0.016 * w(0, 7.3) + 0.022 * r(1, 8.2) + 0.006 * r(2, 23)),
        0.018 + 0.078 * aside(x, 0.08, 0.6) + (0.25 + aside(x, 0.1, 0.5)) * (0.012 * w(4, 9.1) + 0.014 * r(5, 11) + 0.003 * w(6, 37)),
        0.01 + 0.05 * aside(x, 0.14, 0.64) + (0.25 + aside(x, 0.15, 0.55)) * (0.008 * w(8, 10.6) + 0.006 * r(9, 21)),
        0.004 + 0.034 * aside(x, 0.2, 0.66) + 0.002 * w(12, 17),
      ],
    },
  ];
  /* points across the screen at which the hills are worked out */
  const POINTS = 1024,
    CLEAR = 0.005 /* a tree beside the board stands this far from the edge of its box, so none is cut in two */,
    SIDES = 2 /* boxes on each side that have hills of their own. Further out the last point goes on */,
    FIRST = [1, 0, 0, 0, 0];
  /* beside the board the three far ridges are now and then lower, each in places of its own, or the same tops would come back at even steps.
     x: where, with 0 and 1 the edges of the board's box. Between them nothing changes */
  const lower = (x, ridge) => {
    const out = Math.max(-x, x - 1);
    return out > 0 ? 1 - 0.55 * swell(out / 0.3) * (0.5 + 0.5 * Math.sin(x * (6.1 + ridge * 1.7) + ridge * 2.3)) : 1;
  };
  /* k: 0 for the hills over the board, or how many boxes to the right or to the left of them */
  function place({ seed, wood, hills }, k = 0) {
    const N = POINTS,
      d = new Float32Array(N * 4),
      r = seeded(seed),
      ph = [...Array(24)].map(() => r(TAU)),
      four = (x) => hills(x, (n, f) => Math.sin(x * f + ph[n]), (n, f) => 1 - Math.abs(Math.sin(x * f + ph[n]))).map((v, n) => Math.min(0.205, Math.max(0.002, n < 3 ? v * lower(x, n) : v)));
    for (let i = 0; i < N; i++) d.set(four(i / N + k), i * 4);
    /* trees stand on the nearest hill, and are lower where it is low */
    const land = d.filter((v, i) => i % 4 === 3);
    /* x: where in its own box. far: how many points further that box is */
    const tree = (r, x, far, land) => {
      const c = Math.min(N - 1, Math.round(x * N)),
        foot = land(c),
        X = x + k - far / N,
        h = r(wood[0], wood[1]) * Math.min(1, 0.3 + foot * 40) * (0.62 + 0.38 * Math.sin(X * 31 + ph[20]) * Math.sin(X * 12 + ph[21])),
        t = r(0.0022, 0.0046) * N,
        m = c - far;
      for (let i = Math.max(0, Math.ceil(m - t)); i < Math.min(N, m + t); i++) d[i * 4 + 3] = Math.max(d[i * 4 + 3], foot + h * (1 - Math.abs(i - m) / t));
    };
    /* the trees at the edge of the middle reach into the box beside it. A box further out has none in common with it */
    const middle = k ? (c) => Math.fround(four(c / N)[3]) : (c) => land[c];
    if (Math.abs(k) < 2) for (let x = 0; x < 1; x += r(wood[2], wood[3])) tree(r, x, k * N, middle);
    if (k) {
      const o = seeded(seed + 100 * (k + 5));
      for (let x = CLEAR; x < 1 - CLEAR; x += o(wood[2], wood[3])) tree(o, x, 0, (c) => land[c]);
    }
    return d;
  }
  /* the first shore: four ridges, and the nearest carries a line of trees */
  function open(k = 0) {
    const N = POINTS,
      d = new Float32Array(N * 4),
      r = seeded(21),
      ph = [...Array(24)].map(() => r(TAU));
    const trees = [];
    if (Math.abs(k) < 2) for (let x = 0; x < 1; x += r(0.004, 0.011)) trees.push([x, r(0.004, 0.014), r(0.0022, 0.0046)]);
    if (k) {
      const o = seeded(21 + 100 * (k + 5));
      for (let x = CLEAR; x < 1 - CLEAR; x += o(0.004, 0.011)) trees.push([x + k, o(0.004, 0.014), o(0.0022, 0.0046)]);
    }
    for (let i = 0; i < N; i++) {
      const x = i / N + k,
        w = (k, f) => Math.sin(x * f + ph[k]),
        rg = (k, f) => 1 - Math.abs(Math.sin(x * f + ph[k]));
      d[i * 4] = (0.125 + 0.036 * w(0, 3.1) + 0.026 * rg(1, 5.3) + 0.012 * rg(2, 13) + 0.005 * w(3, 37)) * lower(x, 0);
      d[i * 4 + 1] = (0.083 + 0.026 * w(4, 4.2) + 0.015 * rg(5, 8.1) + 0.006 * w(6, 23) + 0.002 * w(7, 71)) * lower(x, 1);
      d[i * 4 + 2] = (0.046 + 0.018 * w(8, 5.6) + 0.007 * w(9, 13.7) + 0.0022 * w(10, 47) + 0.001 * w(11, 160)) * lower(x, 2);
      const land = Math.max(0, w(12, 4.4));
      let near = 0.01 + 0.017 * land + 0.004 * w(13, 17);
      for (const [tx, th, tw] of trees) {
        const q = Math.abs(x - tx) / tw;
        if (q < 1) near = Math.max(near, 0.006 + 0.017 * land + th * (1 - q) * Math.min(1, 0.25 + 1.6 * land));
      }
      d[i * 4 + 3] = near;
    }
    return d;
  }
  /* the hills of all five shores, worked out once, before anything is played */
  let made = null;
  const ridges = () => (made ||= [open(), ...PLACES.slice(1).map((p) => place(p))]);
  /* the hills beside the board, k boxes to the right or to the left. Only a wide window asks for them */
  const more = new Map(),
    beside = (k) => more.get(k) || more.set(k, [open(k), ...PLACES.slice(1).map((p) => place(p, k))]).get(k);
  class Lake {
    constructor(cv) {
      this.cv = cv;
      this.lost = false;
      this.scale = 2;
      this.sides = 0;
      const gl = (this.gl = cv.getContext('webgl2', { alpha: false, antialias: false, depth: false, stencil: false, powerPreference: 'high-performance' }));
      if (!gl) throw new Error('no webgl2');
      cv.addEventListener('webglcontextlost', (e) => {
        e.preventDefault();
        this.lost = true;
      });
      cv.addEventListener('webglcontextrestored', () => {
        try {
          this.build();
          this.lost = false;
        } catch (x) {
          /* the flat version carries on */
        }
      });
      this.obj = new Float32Array(16 * 160);
      this.mk = new Float32Array(12 * 260);
      ridges();
      this.build();
    }
    prog(vs, fs) {
      const gl = this.gl,
        p = gl.createProgram();
      for (const [t, s] of [
        [gl.VERTEX_SHADER, vs],
        [gl.FRAGMENT_SHADER, fs],
      ]) {
        const h = gl.createShader(t);
        gl.shaderSource(h, s);
        gl.compileShader(h);
        gl.attachShader(p, h);
        (p.sh = p.sh || []).push(h);
      }
      gl.linkProgram(p);
      return p;
    }
    check(p) {
      const gl = this.gl;
      if (!gl.getProgramParameter(p, gl.LINK_STATUS))
        throw new Error('shader: ' + p.sh.map((h) => gl.getShaderInfoLog(h)).join('\n') + gl.getProgramInfoLog(p));
      p.u = {};
      for (let i = 0, n = gl.getProgramParameter(p, gl.ACTIVE_UNIFORMS); i < n; i++) {
        const a = gl.getActiveUniform(p, i),
          k = a.name.replace('[0]', '');
        p.u[k] = gl.getUniformLocation(p, a.name);
      }
      return p;
    }
    tex(unit, wrap, filter) {
      const gl = this.gl,
        t = gl.createTexture();
      gl.activeTexture(gl.TEXTURE0 + unit);
      gl.bindTexture(gl.TEXTURE_2D, t);
      gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_S, wrap);
      gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_WRAP_T, wrap);
      gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MIN_FILTER, filter);
      gl.texParameteri(gl.TEXTURE_2D, gl.TEXTURE_MAG_FILTER, gl.LINEAR);
      return t;
    }
    build() {
      const gl = this.gl;
      /* all programs are started before any is checked, so the driver can compile them side by side */
      const np = this.prog(VS_FULL, FS_NOISE),
        ps = [this.prog(VS_FULL, FS_SCENE), this.prog(VS_OBJ, FS_OBJ), this.prog(VS_MARK, FS_MARK)];
      this.check(np);
      [this.pScene, this.pObj, this.pMark] = ps.map((p) => this.check(p));
      this.tNoise = this.tex(0, gl.REPEAT, gl.LINEAR_MIPMAP_LINEAR);
      gl.texStorage2D(gl.TEXTURE_2D, 10, gl.RGBA8, 512, 512);
      const fb = gl.createFramebuffer();
      gl.bindFramebuffer(gl.FRAMEBUFFER, fb);
      gl.framebufferTexture2D(gl.FRAMEBUFFER, gl.COLOR_ATTACHMENT0, gl.TEXTURE_2D, this.tNoise, 0);
      gl.viewport(0, 0, 512, 512);
      this.vaoFull = gl.createVertexArray();
      gl.bindVertexArray(this.vaoFull);
      gl.disable(gl.BLEND);
      gl.useProgram(np);
      gl.drawArrays(gl.TRIANGLES, 0, 3);
      gl.bindFramebuffer(gl.FRAMEBUFFER, null);
      gl.deleteFramebuffer(fb);
      gl.deleteProgram(np);
      gl.generateMipmap(gl.TEXTURE_2D);
      this.tRidge = this.tex(1, gl.CLAMP_TO_EDGE, gl.LINEAR);
      /* a row for each box, the board's own in the middle */
      gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGBA16F, POINTS, SIDES * 2 + 1, 0, gl.RGBA, gl.FLOAT, null);
      this.shoreIs = null;
      this.tWave = this.tex(2, gl.CLAMP_TO_EDGE, gl.LINEAR);
      gl.texImage2D(gl.TEXTURE_2D, 0, gl.RG16F, 1, 1, 0, gl.RG, gl.FLOAT, new Float32Array(2));
      this.waveOn = '';
      this.tGlyph = this.tex(3, gl.CLAMP_TO_EDGE, gl.LINEAR);
      this.face = null;
      const inst = (n) => {
        const v = gl.createVertexArray(),
          b = gl.createBuffer();
        gl.bindVertexArray(v);
        gl.bindBuffer(gl.ARRAY_BUFFER, b);
        for (let i = 0; i < n; i++) {
          gl.enableVertexAttribArray(i);
          gl.vertexAttribPointer(i, 4, gl.FLOAT, false, n * 16, i * 16);
          gl.vertexAttribDivisor(i, 1);
        }
        return { v, b };
      };
      this.iObj = inst(4);
      this.iMark = inst(3);
      gl.blendFunc(gl.ONE, gl.ONE_MINUS_SRC_ALPHA);
      this.px = null;
    }
    /* the hills for the chip. On the way from one shore to another they are between the two, and nothing new is made */
    shore(parts) {
      if (this.shoreIs && parts.every((v, i) => v === this.shoreIs[i])) return;
      this.shoreIs = [...parts];
      const gl = this.gl,
        one = parts.indexOf(1);
      gl.activeTexture(gl.TEXTURE1);
      for (let k = -this.sides; k <= this.sides; k++) {
        const all = k ? beside(k) : ridges();
        let d = all[one];
        if (!d) {
          d = this.blend ||= new Float32Array(POINTS * 4);
          d.fill(0);
          parts.forEach((v, n) => {
            if (v > 0) for (let i = 0; i < d.length; i++) d[i] += v * all[n][i];
          });
        }
        gl.texSubImage2D(gl.TEXTURE_2D, 0, 0, SIDES + k, POINTS, 1, gl.RGBA, gl.FLOAT, d);
      }
    }
    glyphs() {
      const ok = !document.fonts || !document.fonts.check || document.fonts.check('20px ' + FONT),
        key = FONT + ok;
      if (this.face === key) return;
      this.face = key;
      const S = 72,
        c = document.createElement('canvas');
      c.width = S * 8;
      c.height = S * 4;
      const g = c.getContext('2d');
      g.fillStyle = '#fff';
      g.textAlign = 'center';
      g.textBaseline = 'middle';
      g.font = font(S * 0.66, 400);
      for (let n = 0; n < 32; n++) g.fillText(n, S * ((n % 8) + 0.5), S * ((n >> 3) + 0.53));
      const gl = this.gl;
      gl.activeTexture(gl.TEXTURE3);
      gl.texImage2D(gl.TEXTURE_2D, 0, gl.RGBA, gl.RGBA, gl.UNSIGNED_BYTE, c);
    }
    /* box: how wide the board's box is. It stands in the middle, and without one it is the whole picture */
    size(W, H, scale, box = W) {
      const w = Math.round(W * scale),
        h = Math.round(H * scale);
      this.W = W;
      this.H = H;
      this.box = box;
      this.left = (W - box) / 2;
      const sides = Math.min(SIDES, Math.ceil(this.left / box));
      if (sides !== this.sides) {
        this.sides = sides;
        this.shoreIs = null;
        for (let k = 1; k <= sides; k++) beside(k), beside(-k);
      }
      this.scale = scale;
      if (this.cv.width !== w) this.cv.width = w;
      if (this.cv.height !== h) this.cv.height = h;
    }
    uniforms(p, s) {
      const gl = this.gl,
        u = p.u,
        L = s.L,
        f = (k, v) => u[k] && gl.uniform1f(u[k], v);
      gl.useProgram(p);
      gl.uniform2f(u.uR, this.W, this.H);
      if (u.uBox) gl.uniform3f(u.uBox, this.left, this.box, this.sides);
      if (u.uSun) gl.uniform2f(u.uSun, s.sx, L.sunY);
      if (u.uCam) gl.uniform2f(u.uCam, Math.cos(s.phi), Math.sin(s.phi));
      f('uHy', s.hy);
      f('uT', s.time);
      f('uE', s.e);
      f('uPx', 1 / this.scale);
      f('uGlow', L.glow);
      f('uDisc', L.disc);
      f('uStar', L.star);
      f('uPaint', s.paint || 0);
      for (const k of U3) if (u['c' + k]) gl.uniform3fv(u['c' + k], L['c' + k]);
      if (u.cHill) gl.uniform3fv(u.cHill, L.cHill);
      if (u.uN) gl.uniform1i(u.uN, 0);
      if (u.uRidge) gl.uniform1i(u.uRidge, 1);
      if (u.uWave) gl.uniform1i(u.uWave, 2);
      if (u.uGlyph) gl.uniform1i(u.uGlyph, 3);
    }
    /* s: {L, hy, e, phi, sx, time, wave:{w,h,data}|null, items, under, over, parts: how much of each of the five shores} */
    render(s) {
      const gl = this.gl;
      this.shore(s.parts || FIRST);
      this.glyphs();
      gl.activeTexture(gl.TEXTURE2);
      if (s.wave) {
        const k = s.wave.w + 'x' + s.wave.h;
        if (this.waveOn !== k) gl.texImage2D(gl.TEXTURE_2D, 0, gl.RG16F, s.wave.w, s.wave.h, 0, gl.RG, gl.FLOAT, s.wave.data);
        else if (s.wave.fresh) gl.texSubImage2D(gl.TEXTURE_2D, 0, 0, 0, s.wave.w, s.wave.h, gl.RG, gl.FLOAT, s.wave.data);
        this.waveOn = k;
      } else if (this.waveOn) {
        gl.texImage2D(gl.TEXTURE_2D, 0, gl.RG16F, 1, 1, 0, gl.RG, gl.FLOAT, new Float32Array(2));
        this.waveOn = '';
      }
      gl.viewport(0, 0, this.cv.width, this.cv.height);
      gl.disable(gl.BLEND);
      this.uniforms(this.pScene, s);
      gl.bindVertexArray(this.vaoFull);
      gl.drawArrays(gl.TRIANGLES, 0, 3);
      gl.enable(gl.BLEND);
      this.uniforms(this.pMark, s);
      this.marks(s.shade || []);
      const I = s.items;
      if (I.length) {
        const o = this.obj,
          n = Math.min(I.length, 80);
        let k = 0;
        const add = (t, m) => {
          o[k] = t.x;
          o[k + 1] = t.y;
          o[k + 2] = t.up;
          o[k + 3] = t.a;
          o[k + 4] = t.b;
          o[k + 5] = t.kind;
          o[k + 6] = t.seed;
          o[k + 7] = t.rot;
          o[k + 8] = t.c[0];
          o[k + 9] = t.c[1];
          o[k + 10] = t.c[2];
          o[k + 11] = t.touch;
          o[k + 12] = m;
          o[k + 13] = t.alpha;
          o[k + 14] = t.glow;
          o[k + 15] = 0;
          k += 16;
        };
        /* reflections first, tops before feet, so the stone nearest the water lies over the rest */
        for (let i = n - 1; i >= 0; i--) add(I[i], 1);
        for (let i = 0; i < n; i++) add(I[i], 0);
        gl.bindBuffer(gl.ARRAY_BUFFER, this.iObj.b);
        gl.bufferData(gl.ARRAY_BUFFER, o.subarray(0, k), gl.STREAM_DRAW);
        const draw = (from, count) => {
          this.uniforms(this.pObj, s);
          gl.bindVertexArray(this.iObj.v);
          gl.bindBuffer(gl.ARRAY_BUFFER, this.iObj.b);
          for (let i = 0; i < 4; i++) gl.vertexAttribPointer(i, 4, gl.FLOAT, false, 64, from * 64 + i * 16);
          gl.drawArraysInstanced(gl.TRIANGLE_STRIP, 0, 4, count);
        };
        draw(0, n);
        this.uniforms(this.pMark, s);
        this.marks(s.under);
        draw(n, n);
        this.uniforms(this.pMark, s);
      } else this.marks(s.under);
      this.marks(s.over);
    }
    /* m: [x, y, radius, squash, width, type, value, alpha, colour, bend]. type 0 ring, 1 disc, 2 soft disc, 3 number */
    marks(list) {
      const gl = this.gl,
        o = this.mk,
        n = Math.min(list.length, 260);
      if (!n) return;
      for (let i = 0; i < n; i++) {
        const m = list[i],
          k = i * 12;
        for (let j = 0; j < 8; j++) o[k + j] = m[j];
        o[k + 8] = m[8][0];
        o[k + 9] = m[8][1];
        o[k + 10] = m[8][2];
        o[k + 11] = m[9] || 0;
      }
      gl.bindVertexArray(this.iMark.v);
      gl.bindBuffer(gl.ARRAY_BUFFER, this.iMark.b);
      gl.bufferData(gl.ARRAY_BUFFER, o.subarray(0, n * 12), gl.STREAM_DRAW);
      gl.drawArraysInstanced(gl.TRIANGLE_STRIP, 0, 4, n);
    }
  }
  Lake.rgb = rgb;
  Lake.ridges = ridges;
  Lake.beside = beside;
  /* a lake on this canvas, or null if the device cannot draw one */
  Lake.on = (cv) => {
    if (Lake.off) return null;
    try {
      return new Lake(cv);
    } catch (e) {
      if (APP.dev) console.warn('Tarn: drawing the flat version.', e.message);
      return null;
    }
  };
  /* a second, hidden lake for the picture and the album. Made the first time it is needed */
  let dark = null,
    tried = false;
  Lake.still = () => {
    if (!tried) {
      tried = true;
      dark = Lake.on(document.createElement('canvas'));
    }
    return dark && !dark.lost ? dark : null;
  };
  return Lake;
})();
