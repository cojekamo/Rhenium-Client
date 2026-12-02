from pathlib import Path
p=Path('/tmp/rhendrop/src/dev/rhenium/client/gui/ReleaseToolsScreen.java')
s=p.read_text()
s=s.replace('private volatile Release release=new Release("","","","Not checked yet.");\n private record Release(String title,String tag,String body,String message){}', '''private volatile Feed feed=new Feed(List.of(),"Not checked yet.");
 private final Set<String> expanded=new HashSet<>();
 private record Release(String title,String tag,String body,boolean prerelease){}
 private record Feed(List<Release> releases,String message){}''')
s=s.replace('loading=true;scroll=0;CompletableFuture','loading=true;scroll=0;CompletableFuture')
s=s.replace('release=new Release("","","",','feed=new Feed(List.of(),')
a=s.index('  String latestTag=');b=s.index('\n }catch(Exception e)',a)
s=s[:a]+'''  List<Release> releases=new ArrayList<>();int budget=24000;
  for(int i=0;i<Math.min(entries.size(),5);i++){
   JsonObject obj=entries.get(i).getAsJsonObject();if("true".equals(value(obj,"draft")))continue;
   String tag=value(obj,"tag_name"),title=value(obj,"name"),body=value(obj,"body");
   if(tag.isBlank())continue;
   if(body.isBlank())body="No release notes published.";
   int limit=Math.min(8000,budget);
   if(body.length()>limit)body=body.substring(0,limit)+"\\n[Changelog truncated; see GitHub.]";
   budget=Math.max(0,budget-Math.min(limit,body.length()));
   releases.add(new Release(title.isBlank()?tag:title,tag,body,"true".equals(value(obj,"prerelease"))));
  }
  if(releases.isEmpty()){feed=new Feed(List.of(),"No public GitHub releases found.");return;}
  String latestTag=releases.get(0).tag;
  String msg=latestTag.replaceFirst("^[vV]","").equals(VERSION)?"Latest release matches your installed version.":"GitHub latest: "+latestTag+" | Installed: v"+VERSION;
  feed=new Feed(List.copyOf(releases),msg);'''+s[b:]
a=s.index('   if(mode==2){Release r=release;');b=s.index('\n   else{String text=',a)
s=s[:a]+'''   if(mode==2){drawReleases(g,left,top,inner,areaH,mx,my);}'''+s[b:]
a=s.index(' public boolean method_25402')
s=s[:a]+''' private String fit(String s,int width){if(WorkspacePaint.width(field_22793,s)<=width)return s;while(!s.isEmpty()&&WorkspacePaint.width(field_22793,s+"...")>width)s=s.substring(0,s.offsetByCodePoints(s.length(),-1));return s+"...";}
 private void drawReleases(class_332 g,int left,int top,int inner,int areaH,int mx,int my){
  Feed f=feed;int py=top+8-scroll,x=left+9,w=inner-18,clipTop=top+6,clipBottom=top+areaH-6;
  py+=WorkspacePaint.wrapped(g,field_22793,loading?"Checking GitHub releases...":f.message,x,py,w-6,MUTED)+9;
  if(!loading)for(Release r:f.releases){
   final String key=r.tag;boolean open=expanded.contains(key);int h=Math.max(42,Math.round(48*layoutScale));
   int hitTop=Math.max(py,clipTop),hitBottom=Math.min(py+h,clipBottom);
   boolean hover=mx>=x&&mx<x+w&&my>=hitTop&&my<hitBottom;
   if(hitBottom>hitTop){
    UiPaint.round(g,x,py,w,h,7,hover?0xff39332c:CARD);UiPaint.outline(g,x,py,w,h,7,hover||open?ACCENT:BORDER);
    String label=fit(r.title,w-40), sub=r.tag+(r.prerelease?" | Test release":" | Release");
    WorkspacePaint.rowText(g,field_22793,label,x+10,py+1,h/2,TEXT);
    WorkspacePaint.smallText(g,field_22793,sub,x+10,py+h/2f,MUTED);
    float cx=x+w-15,cy=py+h/2f,rr=4f;float d=open?-1f:1f;
    UiPaint.line(g,cx-rr,cy-d*2,cx,cy+d*2,ACCENT);UiPaint.line(g,cx,cy+d*2,cx+rr,cy-d*2,ACCENT);
    hits.add(new Hit(x,hitTop,w,hitBottom-hitTop,()->{if(!expanded.add(key))expanded.remove(key);}));
   }
   py+=h+5;
   if(open){
    // Notes are clipped by the outer scroll viewport and remain left aligned.
    for(String line:r.body.split("\\\\R",-1))py+=Math.max(14,WorkspacePaint.wrapped(g,field_22793,line,x+10,py+2,w-20,TEXT))+3;
    py+=7;
   }
   py+=5;
  }
  maxScroll=Math.max(0,py+scroll-clipBottom);
 }
'''+s[a:]
p.write_text(s)
