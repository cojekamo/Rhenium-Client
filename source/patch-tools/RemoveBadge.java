import java.nio.file.*;import java.util.zip.*;import jdk.internal.org.objectweb.asm.*;import jdk.internal.org.objectweb.asm.tree.*;
public class RemoveBadge implements Opcodes {
 public static void main(String[] args)throws Exception {
  String name="dev/rhenium/client/gui/RheniumScreen";
  try(ZipFile z=new ZipFile(args[0])){
   ClassNode c=new ClassNode();new ClassReader(z.getInputStream(z.getEntry(name+".class")).readAllBytes()).accept(c,0);int n=0;
   for(var m:c.methods){if(!m.name.equals("drawFrame"))continue;
    for(var a:m.instructions.toArray()){
     if(!(a instanceof MethodInsnNode call)||!call.owner.equals("dev/rhenium/client/gui/UiPaint")||!call.name.equals("round")||!call.desc.equals("(Lnet/minecraft/class_332;IIIIII)V"))continue;
     // Exact sequence for the old lime background badge: (g,20,21,32,32,16,alpha(0xffcbdc56,.12)).
     var alpha=a.getPrevious();var opacity=alpha.getPrevious();var color=opacity.getPrevious();var radius=color.getPrevious();var height=radius.getPrevious();var width=height.getPrevious();var y=width.getPrevious();var x=y.getPrevious();var g=x.getPrevious();
     if(!(alpha instanceof MethodInsnNode al)||!al.name.equals("alpha")||!(opacity instanceof LdcInsnNode op)||!Double.valueOf(.12).equals(op.cst)||!(color instanceof LdcInsnNode col)||!Integer.valueOf(0xffcbdc56).equals(col.cst)||!num(radius,16)||!num(height,32)||!num(width,32)||!num(y,21)||!num(x,20)||!(g instanceof VarInsnNode v)||v.getOpcode()!=ALOAD||v.var!=1)continue;
     for(var node:new AbstractInsnNode[]{g,x,y,width,height,radius,color,opacity,alpha,a})m.instructions.remove(node);n++;
    }
   }
   if(n!=1)throw new IllegalStateException("Badge matches: "+n);
   ClassWriter w=new ClassWriter(0);c.accept(w);Files.write(Path.of(args[1],name+".class"),w.toByteArray());System.out.println("Removed legacy badge draw: "+n);
  }
 }
 static boolean num(AbstractInsnNode n,int i){return n instanceof IntInsnNode v&&v.operand==i;}
}
