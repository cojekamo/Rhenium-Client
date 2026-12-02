package dev.rhenium.client.gui;
import net.minecraft.*;
final class RheniumLogo {
 private static final long EPOCH=System.nanoTime();
 private static final class_2960 ICON=class_2960.method_60655("rhenium","textures/gui/rhenium_icon.png"), LOGO=class_2960.method_60655("rhenium","textures/gui/rhenium_logo.png");
 private RheniumLogo(){}
 static void draw(class_332 g,float x,float y,float size,double speed){
  if(size<=0)return; boolean small=size<45; int w=small?149:343,h=small?149:334;
  double angle=(speed==0?0:(System.nanoTime()-EPOCH)/1e9*speed)*.7-.38;
  float scaleX=small||speed==0?1f:(float)Math.max(.035,Math.abs(Math.cos(angle))), height=size*h/w;
  g.method_51448().pushMatrix();
  try {g.method_51448().translate(x+(size-size*scaleX)/2,y+(size-height)/2);g.method_51448().scale(size*scaleX/w,height/h);g.method_25290(class_10799.field_56883,small?ICON:LOGO,0,0,0f,0f,w,h,w,h);}finally{g.method_51448().popMatrix();}
 }
}
