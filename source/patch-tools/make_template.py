from pathlib import Path
p=Path('/mnt/data/work/donut-client-4.0-Source/dev/donut/client/gui/DonutScreen.java')
s=p.read_text(); start=s.index('    private void drawCategories('); end=s.index('    private String categoryTitle()',start)
part=s[start:end]
# ensure rail category rows don't overlap footer even at minimum window heights, use original planned dynamic arrangement
out=Path('/tmp/rhenbuild/template/dev/donut/client/gui'); out.mkdir(parents=True,exist_ok=True)
(out/'DonutScreen.java').write_text('''package dev.donut.client.gui;
import net.minecraft.*;
import dev.donut.client.config.*;
public final class DonutScreen extends class_437 {
private int H, railW, tab; private boolean enabledOnly; private double contentProgress,scrollTarget,scroll;
private ClientConfig config; private Runnable save;
private DonutScreen(){super(null);}
private void surface(class_332 g,float x,float y,float w,float h,float corner,int color,float opacity){}
private float corner(float f){return f;} private void hit(String s,int x,int y,int w,int h,Runnable r){}
private boolean inside(int x,int y,int w,int h){return false;} private double animate(String s,double d){return d;}
private void switchTab(int t){} private void crystalIcon(class_332 g,int x,int y,int c){} private void flush(){}
'''+part+'\n}')
(out/'WorkspacePaint.java').write_text('''package dev.donut.client.gui; import net.minecraft.*;
final class WorkspacePaint {private static float fontScale; static void text(class_332 g,class_327 font,String value,int x,int y,int color){} static void smallText(class_332 g,class_327 font,String value,float x,float y,int color){} static int smallWidth(class_327 f,String s){return 0;} static int centerY(int y,int height){return y+Math.round((height-16.0f*fontScale)/2.0f);} static void rowText(class_332 g,class_327 font,String value,int x,int y,int height,int color){text(g,font,value,x,centerY(y,height),color);}}
''')
