package com.prosperincode.tarn.ui

/* Made from game/js/lake.js by tools/make_shaders.js. Change it there, then run that. */
internal object Shaders {
    const val WHOLE_SCREEN = """#version 300 es
void main(){vec2 p=vec2(float((gl_VertexID<<1)&2),float(gl_VertexID&2));gl_Position=vec4(p*2.-1.,0.,1.);}"""

    const val NOISE = """#version 300 es
precision highp float;out vec4 o;
vec2 h2(vec2 p,float P,float s){p=mod(p,P)+s*17.3;vec3 q=fract(vec3(p.xyx)*vec3(.1031,.1030,.0973));q+=dot(q,q.yzx+33.33);return fract((q.xx+q.yz)*q.zy);}
float pn(vec2 p,float P,float s){vec2 i=floor(p),f=p-i,u=f*f*f*(f*(f*6.-15.)+10.);
#define G(a) dot(h2(i+a,P,s)*2.-1.,f-a)
return mix(mix(G(vec2(0)),G(vec2(1,0)),u.x),mix(G(vec2(0,1)),G(vec2(1)),u.x),u.y);}
float fbm(vec2 u,float P,float s){float v=0.,a=1.;for(int i=0;i<5;i++){v+=a*pn(u*P,P,s+float(i));P*=2.;a*=.5;}return v;}
void main(){vec2 u=gl_FragCoord.xy/512.;vec2 c=u*48.,i=floor(c);float d=9.;
for(int y=-1;y<2;y++)for(int x=-1;x<2;x++){vec2 g=vec2(x,y);d=min(d,length(g+h2(i+g,48.,9.)-(c-i)));}
o=vec4(.5+.62*fbm(u,4.,1.),.5+.62*fbm(u,8.,7.),.5+.8*fbm(u,64.,3.),d);}"""

    const val SCENE = """#version 300 es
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
out vec4 o;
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
  o=vec4(dith(c),1.);}"""

    const val SOLID_CORNERS = """#version 300 es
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
layout(location=0) in vec4 a0;layout(location=1) in vec4 a1;layout(location=2) in vec4 a2;layout(location=3) in vec4 a3;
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
  vP=p;v0=a0;v1=a1;v2=a2;v3=a3;gl_Position=vec4(p.x/uR.x*2.-1.,1.-p.y/uR.y*2.,0.,1.);}"""

    const val SOLID = """#version 300 es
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
in vec2 vP;flat in vec4 v0,v1,v2,v3,vF[10];out vec4 o;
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
  o=vec4(dith(k)*al,al);}"""

    const val MARK_CORNERS = """#version 300 es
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
layout(location=0) in vec4 a0;layout(location=1) in vec4 a1;layout(location=2) in vec4 a2;out vec2 vP;flat out vec4 v0,v1,v2;
void main(){vec2 k=vec2(float(gl_VertexID&1),float((gl_VertexID>>1)&1))*2.-1.;vec2 e=vec2(a0.z,a0.z*a0.w)+a1.x*2.+5.;
  vec2 p=a0.xy+k*e;vP=p;v0=a0;v1=a1;v2=a2;gl_Position=vec4(p.x/uR.x*2.-1.,1.-p.y/uR.y*2.,0.,1.);}"""

    const val MARK = """#version 300 es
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
uniform sampler2D uGlyph;in vec2 vP;flat in vec4 v0,v1,v2;out vec4 o;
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
  al*=v1.w;if(al<=0.002)discard;o=vec4(c*al,al);}"""
}
