import java.nio.file.*;import java.util.*;import java.util.zip.*;
import jdk.internal.org.objectweb.asm.*;import jdk.internal.org.objectweb.asm.tree.*;
public class Patch implements Opcodes {
 static final String P="dev/donut/client/", G=P+"gui/", S=G+"DonutScreen", W=G+"WorkspacePaint", C=P+"config/ClientConfig", F=P+"config/CrystalAuraSettings", N="net/minecraft/";
 static final Path root=Path.of("/tmp/rhenbuild/classes"), t=Path.of("/tmp/rhenbuild/templateclasses");
 static ZipFile jar;static ClassNode read(byte[] b){ClassNode c=new ClassNode();new ClassReader(b).accept(c,0);return c;}
 static ClassNode original(String n)throws Exception{return read(jar.getInputStream(jar.getEntry(n+".class")).readAllBytes());}
 static ClassNode template(String n)throws Exception{return read(Files.readAllBytes(t.resolve(n+".class")));}
 static void save(ClassNode c)throws Exception{ClassWriter w=new ClassWriter(ClassWriter.COMPUTE_MAXS);c.accept(w);Path p=root.resolve(c.name+".class");Files.createDirectories(p.getParent());Files.write(p,w.toByteArray());}
 static MethodNode method(ClassNode c,String n){return c.methods.stream().filter(m->m.name.equals(n)).findFirst().orElseThrow(()->new RuntimeException(c.name+" "+n));}
 static AbstractInsnNode prev(AbstractInsnNode a){do{a=a.getPrevious();}while(a!=null&&a.getOpcode()<0);return a;}
 static AbstractInsnNode next(AbstractInsnNode a){do{a=a.getNext();}while(a!=null&&a.getOpcode()<0);return a;}
 static void cut(MethodNode m,AbstractInsnNode first,AbstractInsnNode last){for(AbstractInsnNode x=first;;){AbstractInsnNode n=x.getNext();m.instructions.remove(x);if(x==last)break;x=n;}}
 static MethodInsnNode call(int op,String o,String n,String d){return new MethodInsnNode(op,o,n,d,false);}
 static VarInsnNode a(int i){return new VarInsnNode(ALOAD,i);}static VarInsnNode il(int i){return new VarInsnNode(ILOAD,i);}static IntInsnNode num(int i){return new IntInsnNode(BIPUSH,i);}
 static FieldInsnNode field(String o,String n,String d){return new FieldInsnNode(GETFIELD,o,n,d);}
 static InsnList list(AbstractInsnNode... ns){InsnList i=new InsnList();for(var n:ns)i.add(n);return i;}
 static InsnList friend(String own,int slot,String player,LabelNode dest){return list(a(0),field(own,"config","L"+C+";"),field(C,"crystalAura","L"+F+";"),a(slot),call(INVOKEVIRTUAL,player,"method_7334","()Lcom/mojang/authlib/GameProfile;"),call(INVOKEVIRTUAL,"com/mojang/authlib/GameProfile","name","()Ljava/lang/String;"),call(INVOKEVIRTUAL,F,"isFriend","(Ljava/lang/String;)Z"),new JumpInsnNode(IFNE,dest));}
 static InsnList nearby(String own,LabelNode dest){return list(a(0),field(own,"config","L"+C+";"),field(C,"crystalAura","L"+F+";"),a(1),call(INVOKEVIRTUAL,F,"friendNearby","(L"+N+"class_310;)Z"),new JumpInsnNode(IFNE,dest));}
 static void branding(ClassNode c){for(var m:c.methods)for(var x:m.instructions.toArray())if(x instanceof LdcInsnNode l&&l.cst instanceof String s){String z=s.replace("DONUT   /   YOUR WORKSPACE","RHENIUM   /   YOUR WORKSPACE").replace("DONUT / DISCOVERIES","RHENIUM / DISCOVERIES").replace("Donut Client","Rhenium Client").replace("Open Donut GUI","Open Rhenium GUI");if(z.equals("Donut"))z="Rhenium";if(z.equals("DONUT"))z="RHENIUM";if(c.name.equals(S)&&z.equals("MODULE CONTROL"))z="MODULE CONTROL / v1.0.2";l.cst=z;}}
 static void screen()throws Exception{ClassNode c=original(S), q=template(S);c.methods.removeIf(m->m.name.equals("drawCategories")||m.name.equals("category"));for(var m:q.methods)if(m.name.equals("drawCategories")||m.name.equals("category")||m.name.equals("railTools")||m.name.startsWith("lambda$"))c.methods.add(m);branding(c);
  MethodNode f=method(c,"drawFrame"); for(var x:f.instructions.toArray())if(x instanceof IntInsnNode k){if(k.operand==30&&next(k) instanceof VarInsnNode v&&v.var==4){f.instructions.insertBefore(k,list(num(17),num(42),call(INVOKESTATIC,W,"centerY","(II)I")));f.instructions.remove(k);}else if(k.operand==29&&next(k) instanceof LdcInsnNode){f.instructions.insertBefore(k,list(num(24),num(26),call(INVOKESTATIC,W,"centerY","(II)I")));f.instructions.remove(k);}}
  MethodNode footer=method(c,"drawFooter"); for(var x:footer.instructions.toArray())if(x instanceof IntInsnNode k&&k.operand==25&&next(k).getOpcode()==ISUB&&prev(k) instanceof FieldInsnNode fi&&fi.name.equals("H")){k.operand=38;footer.instructions.insert(next(k),list(num(38),call(INVOKESTATIC,W,"centerY","(II)I")));}
  MethodNode b=method(c,"button");for(var x:b.instructions.toArray())if(x instanceof LdcInsnNode l&&Float.valueOf(16f).equals(l.cst)&&next(l) instanceof MethodInsnNode mm&&mm.name.equals("s")){AbstractInsnNode first=prev(l), last=next(next(next(next(next(l))))); // call s, isub, iconst2, idiv, iadd
    b.instructions.insertBefore(first,call(INVOKESTATIC,W,"centerY","(II)I"));cut(b,first,last);break;}
  for(String name:new String[]{"settingToggle","colorRow"}){MethodNode m=method(c,name);for(var x:m.instructions.toArray())if(x instanceof LdcInsnNode l&&Float.valueOf(15f).equals(l.cst)&&next(l) instanceof MethodInsnNode mm&&mm.name.equals("s")&&next(next(l)).getOpcode()==IADD){l.cst=46f;m.instructions.set(next(next(l)),call(INVOKESTATIC,W,"centerY","(II)I"));break;}}
  // Add explanatory hints before the existing Freecam help line.
  for(var m:c.methods)if(m.name.equals("drawFreecamSettings")){for(var x:m.instructions.toArray())if(x instanceof LdcInsnNode l&&l.cst.equals("Close this menu to fly. Disable to return.")){l.cst="Hold left click to mine; hold sneak when enabling to latch it.";}}
  save(c);ClassNode w=original(W);for(var m:template(W).methods)if(m.name.equals("centerY")||m.name.equals("rowText"))w.methods.add(m);save(w);
 }
 public static void main(String[] args)throws Exception{jar=new ZipFile("/mnt/data/donut-client-4.0.jar");screen();
  for(String n:new String[]{P+"DonutClient",G+"BaseFinderPanel",G+"CrystalAuraFriendsScreen"}){ClassNode c=original(n);branding(c);if(n.endsWith("DonutClient"))c.fields.add(new FieldNode(ACC_PUBLIC|ACC_STATIC|ACC_FINAL,"RELEASE_VERSION","Ljava/lang/String;",null,"1.0.2"));save(c);}
  ClassNode c=original(P+"combat/AimAssistController");MethodNode m=method(c,"eligible");for(var x:m.instructions.toArray())if(x instanceof JumpInsnNode j&&j.getOpcode()==IF_ACMPEQ){m.instructions.insert(j,friend(c.name,1,N+"class_1657",j.label));break;}save(c);
  c=original(P+"combat/TriggerbotController");outer:for(var mm:c.methods)for(var x:mm.instructions.toArray())if(x instanceof FieldInsnNode fi&&fi.name.equals("skipFriends")){AbstractInsnNode start=prev(fi);JumpInsnNode fail=(JumpInsnNode)prev(start);mm.instructions.insertBefore(start,friend(c.name,4,N+"class_1657",fail.label));break outer;}save(c);
  c=original(P+"combat/AnchorMacroController");for(String name:new String[]{"request","tick"}){m=method(c,name);for(var x:m.instructions.toArray())if(x instanceof FieldInsnNode fi&&fi.owner.equals(P+"config/AnchorMacroSettings")&&fi.name.equals("enabled")){JumpInsnNode j=(JumpInsnNode)next(fi);m.instructions.insert(j,nearby(c.name,j.label));break;}}save(c);
  c=original(P+"render/HighlightRenderer");m=method(c,"addPlayerOutlines");for(var x:m.instructions.toArray())if(x instanceof MethodInsnNode mi&&mi.name.equals("method_5805")){JumpInsnNode j=(JumpInsnNode)prev(prev(mi));m.instructions.insert(j,friend(c.name,12,N+"class_1657",j.label));break;}save(c);
  c=original(P+"mixin/EntityRenderDispatcherMixin");for(var mm:c.methods)for(var x:mm.instructions.toArray())if(x instanceof LdcInsnNode l&&l.cst instanceof Double d&&(d==0.1||d==0.42250000000000004))l.cst=0.0;save(c);
 }
}
