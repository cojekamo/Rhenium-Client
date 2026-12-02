package dev.rhenium.client.gui;
import dev.rhenium.client.config.CrystalAuraSettings;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.*;
import com.google.gson.*;
import java.awt.Desktop;
import java.net.URI;
import java.net.http.*;
import java.time.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/** Workspace-styled modal, using the existing client font and painting helpers. */
class ReleaseToolsScreen extends class_437 {
 static final String VERSION="1.0.0", REPO="https://github.com/cojekamo/Rhenium-Client", API="https://api.github.com/repos/cojekamo/Rhenium-Client/releases?per_page=100";
 private static final int BG=0xff09090b,PANEL=0xff151416,CARD=0xff1d1b1d,BORDER=0xff393432, TEXT=0xffe7e3dc,MUTED=0xffb3aaa1,ACCENT=0xffc7b49b;
 private final class_437 parent; private final int mode; private final CrystalAuraSettings friends; private final Runnable save;
 private String draft="", status=""; private boolean focused=true,replace=false; private int scroll,maxScroll; private float layoutScale=1f; private volatile boolean loading;
 private volatile Feed feed=new Feed(List.of(),"Not checked yet.");
 private final Set<String> expanded=new HashSet<>();
 private record Release(String title,String tag,String body,boolean prerelease){}
 private record Feed(List<Release> releases,String message){}
 private record Hit(int x,int y,int w,int h,Runnable action){boolean contains(double a,double b){return a>=x&&a<x+w&&b>=y&&b<y+h;}}
 private final java.util.List<Hit> hits=new ArrayList<>();
 ReleaseToolsScreen(class_437 parent,boolean updates){this(parent,updates?2:1,null,null);}
 ReleaseToolsScreen(class_437 parent,int mode,CrystalAuraSettings friends,Runnable save){super(class_2561.method_43470(mode==0?"Friends":mode==1?"Debugging":"Updates"));this.parent=parent;this.mode=mode;this.friends=friends;this.save=save;if(friends!=null&&friends.friends!=null)draft=friends.friends;if(mode==2)refresh();}
 private void refresh(){if(loading)return;loading=true;scroll=0;CompletableFuture.runAsync(()->{try{
  HttpClient client=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).followRedirects(HttpClient.Redirect.NEVER).build();
  HttpRequest req=HttpRequest.newBuilder(URI.create(API)).timeout(Duration.ofSeconds(12)).header("Accept","application/vnd.github+json").header("User-Agent","Rhenium-Client/"+VERSION).GET().build();
  HttpResponse<String> res=client.send(req,HttpResponse.BodyHandlers.ofString(java.nio.charset.StandardCharsets.UTF_8));
  if(res.statusCode()==404){feed=new Feed(List.of(),"No official GitHub releases found.");return;}
  if(res.statusCode()!=200){feed=new Feed(List.of(),"GitHub returned HTTP "+res.statusCode()+". Try Refresh.");return;}
  if(res.body().length()>2000000)throw new IllegalArgumentException("Response too large");
  JsonArray entries=JsonParser.parseString(res.body()).getAsJsonArray();
  List<Release> releases=new ArrayList<>();int budget=24000;
  for(int i=0;i<entries.size()&&releases.size()<5;i++){
   JsonObject obj=entries.get(i).getAsJsonObject();if("true".equals(value(obj,"draft"))||"true".equals(value(obj,"prerelease")))continue;
   String tag=value(obj,"tag_name"),title=value(obj,"name"),body=value(obj,"body");
   if(tag.isBlank()||isTestRelease(tag)||isTestRelease(title))continue;
   if(body.isBlank())body="No release notes published.";
   int limit=Math.min(8000,budget);
   if(body.length()>limit)body=body.substring(0,limit)+"\n[Changelog truncated; see GitHub.]";
   budget=Math.max(0,budget-Math.min(limit,body.length()));
   releases.add(new Release(title.isBlank()?tag:title,tag,body,"true".equals(value(obj,"prerelease"))));
  }
  if(releases.isEmpty()){feed=new Feed(List.of(),"No official GitHub releases found.");return;}
  String latestTag=releases.get(0).tag;
  String msg=latestTag.replaceFirst("^[vV]","").equals(VERSION)?"Latest release matches your installed version.":"GitHub latest: "+latestTag+" | Installed: v"+VERSION;
  feed=new Feed(List.copyOf(releases),msg);
 }catch(Exception e){feed=new Feed(List.of(),"Could not reach GitHub. Try Refresh.");}finally{loading=false;}});}
 private static boolean isTestRelease(String name){return java.util.regex.Pattern.compile("(?i)(?:^|[^a-z])(?:test|prerelease|pre-release|alpha|beta|snapshot|nightly|preview|rc)(?:[0-9]*)(?:$|[^a-z])").matcher(name).find();}
 private static String value(JsonObject o,String key){JsonElement e=o.get(key);return e==null||e.isJsonNull()?"":e.getAsString();}
 private void open(String target){try{if(!Desktop.isDesktopSupported())throw new IllegalStateException();Desktop.getDesktop().browse(URI.create(target));}catch(Exception e){status="Open github.com/cojekamo/Rhenium-Client manually.";}}
 private void mods(){try{Path d=FabricLoader.getInstance().getGameDir().resolve("mods");Files.createDirectories(d);Desktop.getDesktop().open(d.toFile());status="Close Minecraft before replacing the old JAR.";}catch(Exception e){status="Open the instance's mods folder manually.";}}
 private void apply(){if(mode==0){friends.setFriends(draft);save.run();status="Friends saved.";focused=false;}else{try{Path dir=FabricLoader.getInstance().getGameDir().resolve("rhenium-reports");Files.createDirectories(dir);Path p=Files.createTempFile(dir,"bug-",".txt");Files.writeString(p,"Rhenium Client "+VERSION+"\nCreated: "+Instant.now()+"\nMinecraft: "+FabricLoader.getInstance().getModContainer("minecraft").map(mod->mod.getMetadata().getVersion().getFriendlyString()).orElse("Unknown")+"\nJava: "+System.getProperty("java.version")+"\n\n"+draft);status="Saved locally: "+p.getFileName();}catch(Exception e){status="Could not save report.";}}}
 private void centered(class_332 g,String s,int x,int y,int w,int h,int color){WorkspacePaint.text(g,field_22793,s,x+Math.round((w-WorkspacePaint.width(field_22793,s))/2f), Math.round(y+h/2f-(s.equals("Save report")?13.5f:12.5f)*layoutScale),color);}
 private void closeButton(class_332 g,int x,int y,int size,int mx,int my){
  boolean hover=mx>=x&&mx<x+size&&my>=y&&my<y+size;
  UiPaint.round(g,x,y,size,size,7,hover?0xff39332c:CARD);UiPaint.outline(g,x,y,size,size,7,hover?ACCENT:BORDER);
  float cx=x+size/2f,cy=y+size/2f,r=4.5f; int color=hover?ACCENT:TEXT;
  UiPaint.line(g,cx-r,cy-r,cx+r,cy+r,color);UiPaint.line(g,cx-r,cy+r,cx+r,cy-r,color);
  hits.add(new Hit(x,y,size,size,this::method_25419));
 }
 private void button(class_332 g,String s,int x,int y,int w,int h,int mx,int my,Runnable run){boolean hover=mx>=x&&mx<x+w&&my>=y&&my<y+h;UiPaint.round(g,x,y,w,h,7,hover?0xff39332c:CARD);UiPaint.outline(g,x,y,w,h,7,hover?ACCENT:BORDER);centered(g,s,x,y,w,h,TEXT);hits.add(new Hit(x,y,w,h,run));}
 public void method_25394(class_332 g,int mx,int my,float delta){
  // Render the actual existing workspace behind the modal, retaining its original style.
  parent.method_25394(g,-10000,-10000,delta);g.method_25294(0,0,field_22789,field_22790,0xa0000000);hits.clear();
  int w=Math.min(560,field_22789-20),h=Math.min(365,field_22790-20),x=(field_22789-w)/2,y=(field_22790-h)/2;
  layoutScale=Math.max(.58f,Math.min(1f,Math.min(w/440f,h/300f)));float old=WorkspacePaint.pushScale(layoutScale);
  try{UiPaint.round(g,x,y,w,h,12,BG);UiPaint.outline(g,x,y,w,h,12,BORDER);UiPaint.round(g,x+1,y+1,w-2,47,11,PANEL);RheniumLogo.draw(g,x+12,y+10,28,0);String title=mode==0?"Friends":mode==1?"Debugging":"Updates";WorkspacePaint.title(g,field_22793,title,x+(w-WorkspacePaint.titleWidth(field_22793,title))/2f,y+24.5f-(mode==0?18.5f:19.8f)*layoutScale,TEXT);closeButton(g,x+w-38,y+11,26,mx,my);
  int left=x+13,top=y+60,inner=w-26,bottom=y+h-61,areaH=Math.max(15,bottom-top-23);
  String intro=mode==0?"Shared friend list - separate names with commas.":mode==1?"Describe the bug. Reports are saved locally.":"GitHub Releases | cojekamo/Rhenium-Client";
  WorkspacePaint.smallText(g,field_22793,intro,left+Math.max(0,(inner-WorkspacePaint.smallWidth(field_22793,intro))/2f),top,MUTED);top+=19;
  UiPaint.round(g,left,top,inner,areaH,8,PANEL);UiPaint.outline(g,left,top,inner,areaH,8,focused&&mode!=2?ACCENT:BORDER);
  g.method_44379(left+7,top+6,left+inner-7,top+areaH-6);
  try{
   if(mode==2){drawReleases(g,left,top,inner,areaH,mx,my);}
   else{String text=draft.isEmpty()&&!focused?(mode==0?"Enter usernames...":"Enter bug details..."):draft+(focused&&System.currentTimeMillis()/500%2==0?"|":"");int py=top+8-scroll;for(String line:text.split("\\R",-1))py+=Math.max(16,WorkspacePaint.wrapped(g,field_22793,line,left+9,py,inner-22,replace?ACCENT:TEXT));maxScroll=Math.max(0,py+scroll-(top+areaH-6));}
  }finally{g.method_44380();}scroll=Math.clamp(scroll,0,maxScroll);
  if(mode!=2)hits.add(new Hit(left,top,inner,areaH,()->focused=true));
  int by=y+h-49, bw=(inner-8)/3;
  if(mode==2){button(g,"Refresh",left,by,bw,28,mx,my,this::refresh);button(g,"GitHub",left+bw+4,by,bw,28,mx,my,()->open(REPO+"/releases"));button(g,"Mods folder",left+2*(bw+4),by,inner-2*(bw+4),28,mx,my,this::mods);}else{button(g,mode==0?"Save friends":"Save report",left,by,(inner-4)/2,28,mx,my,this::apply);button(g,mode==0?"Back":"GitHub issues",left+(inner-4)/2+4,by,inner-(inner-4)/2-4,28,mx,my,mode==0?this::method_25419:()->open(REPO+"/issues"));}
  if(!status.isBlank())WorkspacePaint.smallText(g,field_22793,status,left+Math.max(0,(inner-WorkspacePaint.smallWidth(field_22793,status))/2f),y+h-17,MUTED);
  }finally{WorkspacePaint.popScale(old);}
 }
 private String fit(String s,int width){if(WorkspacePaint.width(field_22793,s)<=width)return s;while(!s.isEmpty()&&WorkspacePaint.width(field_22793,s+"...")>width)s=s.substring(0,s.offsetByCodePoints(s.length(),-1));return s+"...";}
 private void drawReleases(class_332 g,int left,int top,int inner,int areaH,int mx,int my){
  Feed f=feed;int py=top+8-scroll,x=left+9,w=inner-18,clipTop=top+6,clipBottom=top+areaH-6;
  py+=WorkspacePaint.wrapped(g,field_22793,loading?"Checking GitHub releases...":f.message,x,py,w-6,MUTED)+9;
  if(!loading)for(Release r:f.releases){
   final String key=r.tag;boolean open=expanded.contains(key);int h=Math.max(42,Math.round(48*layoutScale));
   int hitTop=Math.max(py,clipTop),hitBottom=Math.min(py+h,clipBottom);
   boolean hover=mx>=x&&mx<x+w&&my>=hitTop&&my<hitBottom;
   if(hitBottom>hitTop){
    UiPaint.round(g,x,py,w,h,7,hover?0xff39332c:CARD);UiPaint.outline(g,x,py,w,h,7,hover||open?ACCENT:BORDER);
    String label=fit(r.title,w-40), sub=r.tag+" | Official release";
    WorkspacePaint.rowText(g,field_22793,label,x+10,py+1,h/2,TEXT);
    WorkspacePaint.smallText(g,field_22793,sub,x+10,py+h/2f,MUTED);
    float cx=x+w-15,cy=py+h/2f,rr=4f;float d=open?-1f:1f;
    UiPaint.line(g,cx-rr,cy-d*2,cx,cy+d*2,ACCENT);UiPaint.line(g,cx,cy+d*2,cx+rr,cy-d*2,ACCENT);
    hits.add(new Hit(x,hitTop,w,hitBottom-hitTop,()->{if(!expanded.add(key))expanded.remove(key);}));
   }
   py+=h+5;
   if(open){
    // Notes are clipped by the outer scroll viewport and remain left aligned.
    for(String line:r.body.split("\\R",-1))py+=Math.max(14,WorkspacePaint.wrapped(g,field_22793,line,x+10,py+2,w-20,TEXT))+3;
    py+=7;
   }
   py+=5;
  }
  maxScroll=Math.max(0,py+scroll-clipBottom);
 }
 public boolean method_25402(class_11909 e,boolean doubled){if(e.method_74245()!=0)return true;for(Hit h:hits)if(h.contains(e.comp_4798(),e.comp_4799())){h.action.run();return true;}focused=false;return true;}
 public boolean method_25401(double x,double y,double horizontal,double vertical){scroll=Math.clamp(scroll-(int)(vertical*25),0,maxScroll);return true;}
 private void append(String s){if(replace){draft="";replace=false;}if(mode==0)s=s.replaceAll("[^A-Za-z0-9_, \\n]","");int limit=mode==0?640:4000;if(s.length()>limit-draft.length())s=s.substring(0,Math.max(0,limit-draft.length()));draft+=s;scroll=maxScroll;}
 public boolean method_25404(class_11908 e){int k=e.comp_4795();if(k==256){method_25419();return true;}if(mode==2||!focused)return true;if(k==65&&e.method_74240()){replace=true;return true;}if(k==86&&e.method_74240()){append(field_22787.field_1774.method_1460());return true;}if(k==67&&e.method_74240()){field_22787.field_1774.method_1455(draft);return true;}if(k==259||k==261){if(replace){draft="";replace=false;}else if(!draft.isEmpty())draft=draft.substring(0,draft.offsetByCodePoints(draft.length(),-1));scroll=0;return true;}if(k==257){if(mode==0)apply();else append("\n");return true;}return true;}
 public boolean method_25400(class_11905 e){if(mode!=2&&focused&&!Character.isISOControl(e.comp_4793()))append(e.method_74226());return true;}
 public void method_25419(){field_22787.method_1507(parent);}public boolean method_25421(){return false;}
}
