import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.IincInsnNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.InvokeDynamicInsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.LineNumberNode;
import org.objectweb.asm.tree.LookupSwitchInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.MultiANewArrayInsnNode;
import org.objectweb.asm.tree.TableSwitchInsnNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;

/** Evidence-only single-class invokedynamic normalizer. Never loads or executes Mod classes. */
public final class NormalizeBullet {
    private static final String HANDLER = "com/gitlab/minecraft_defense_force/asm/CallSite_ASM";
    private static final String BSM_DESC = "(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;ILjava/lang/Class;Ljava/lang/invoke/MethodType;Ljava/lang/String;)Ljava/lang/invoke/CallSite;";
    private static final String BULLET = "com/gitlab/minecraft_defense_force/asm/weapon/ciwsBlock1B/bulletCIWS/EntityBulletCIWS";
    private static final List<ZipFile> JARS = new ArrayList<ZipFile>();
    private static final Map<String,String> MCP_NAMES = new HashMap<String,String>();

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }

    private static byte[] classBytes(String owner) throws Exception {
        String entryName = owner + ".class";
        for (ZipFile zip : JARS) {
            ZipEntry entry = zip.getEntry(entryName);
            if (entry != null) {
                java.io.InputStream in = zip.getInputStream(entry);
                try {
                    java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
                    byte[] buffer = new byte[8192];
                    int n;
                    while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
                    return out.toByteArray();
                } finally { in.close(); }
            }
        }
        throw new IllegalStateException("owner class unavailable: " + owner);
    }

    private static int ownerAccess(String owner) throws Exception {
        return new ClassReader(classBytes(owner)).getAccess();
    }

    private static String methodDeclaration(String owner, String name, String desc, Set<String> visited) throws Exception {
        if (!visited.add(owner)) return null;
        ClassNode node = new ClassNode();
        new ClassReader(classBytes(owner)).accept(node, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        for (MethodNode method : node.methods) {
            if (method.name.equals(name) && method.desc.equals(desc)) return owner + "|" + method.access;
        }
        String mapped = MCP_NAMES.get(owner + "/" + name + " " + desc);
        if (mapped != null) for (MethodNode method : node.methods) {
            if (method.name.equals(mapped) && method.desc.equals(desc)) return owner + "|" + method.access + "|MCP:" + mapped;
        }
        if (node.superName != null) {
            String found = methodDeclaration(node.superName, name, desc, visited);
            if (found != null) return found;
        }
        for (String parent : node.interfaces) {
            String found = methodDeclaration(parent, name, desc, visited);
            if (found != null) return found;
        }
        return null;
    }

    private static String label(Map<LabelNode, Integer> labels, LabelNode node) {
        Integer value = labels.get(node);
        require(value != null, "missing label");
        return value.toString();
    }

    private static String methodShape(MethodNode method) {
        Map<LabelNode, Integer> labels = new HashMap<LabelNode, Integer>();
        int index = 0;
        for (AbstractInsnNode n = method.instructions.getFirst(); n != null; n = n.getNext(), index++) {
            if (n instanceof LabelNode) labels.put((LabelNode)n, index);
        }
        StringBuilder s = new StringBuilder();
        s.append(method.access).append('|').append(method.name).append(method.desc).append('|')
         .append(method.signature).append('|').append(method.maxStack).append('|').append(method.maxLocals)
         .append('|').append(method.exceptions).append('|').append(method.tryCatchBlocks.size())
         .append('|').append(annotations(method.visibleAnnotations))
         .append('|').append(annotations(method.invisibleAnnotations))
         .append('|').append(value(method.visibleParameterAnnotations))
         .append('|').append(value(method.invisibleParameterAnnotations)).append('\n');
        for (Object o : method.tryCatchBlocks) {
            org.objectweb.asm.tree.TryCatchBlockNode t = (org.objectweb.asm.tree.TryCatchBlockNode)o;
            s.append("TRY ").append(label(labels,t.start)).append(' ')
             .append(label(labels,t.end)).append(' ').append(label(labels,t.handler)).append(' ')
             .append(t.type).append('\n');
        }
        for (AbstractInsnNode n = method.instructions.getFirst(); n != null; n = n.getNext()) {
            s.append(n.getOpcode()).append(':');
            if (n instanceof LabelNode) s.append(label(labels,(LabelNode)n));
            else if (n instanceof LineNumberNode) {
                LineNumberNode a=(LineNumberNode)n; s.append(a.line).append('@').append(label(labels,a.start));
            } else if (n instanceof FrameNode) {
                FrameNode a=(FrameNode)n; s.append(a.type).append('/').append(a.local).append('/').append(a.stack);
            } else if (n instanceof MethodInsnNode) {
                MethodInsnNode a=(MethodInsnNode)n; s.append(a.owner).append('.').append(a.name).append(a.desc).append('/').append(a.itf);
            } else if (n instanceof InvokeDynamicInsnNode) {
                InvokeDynamicInsnNode a=(InvokeDynamicInsnNode)n; s.append(a.name).append(a.desc).append('/').append(a.bsm).append('/').append(Arrays.toString(a.bsmArgs));
            } else if (n instanceof FieldInsnNode) {
                FieldInsnNode a=(FieldInsnNode)n; s.append(a.owner).append('.').append(a.name).append(':').append(a.desc);
            } else if (n instanceof JumpInsnNode) s.append(label(labels,((JumpInsnNode)n).label));
            else if (n instanceof VarInsnNode) s.append(((VarInsnNode)n).var);
            else if (n instanceof TypeInsnNode) s.append(((TypeInsnNode)n).desc);
            else if (n instanceof IntInsnNode) s.append(((IntInsnNode)n).operand);
            else if (n instanceof LdcInsnNode) s.append(((LdcInsnNode)n).cst);
            else if (n instanceof IincInsnNode) { IincInsnNode a=(IincInsnNode)n; s.append(a.var).append(',').append(a.incr); }
            else if (n instanceof MultiANewArrayInsnNode) { MultiANewArrayInsnNode a=(MultiANewArrayInsnNode)n; s.append(a.desc).append(',').append(a.dims); }
            else if (n instanceof TableSwitchInsnNode) {
                TableSwitchInsnNode a=(TableSwitchInsnNode)n; s.append(a.min).append(',').append(a.max).append(',').append(label(labels,a.dflt));
                for (LabelNode target:a.labels) s.append(',').append(label(labels,target));
            } else if (n instanceof LookupSwitchInsnNode) {
                LookupSwitchInsnNode a=(LookupSwitchInsnNode)n; s.append(a.keys).append(',').append(label(labels,a.dflt));
                for (LabelNode target:a.labels) s.append(',').append(label(labels,target));
            }
            s.append('\n');
        }
        return s.toString();
    }

    private static String fieldShape(ClassNode node) {
        StringBuilder s=new StringBuilder();
        s.append(node.version).append('|').append(node.access).append('|').append(node.name)
         .append('|').append(node.superName).append('|').append(node.interfaces)
         .append('|').append(node.signature).append('|').append(node.sourceFile)
         .append('|').append(node.sourceDebug).append('|').append(node.outerClass)
         .append('|').append(node.outerMethod).append('|').append(node.outerMethodDesc)
         .append('|').append(node.innerClasses.size())
         .append('|').append(annotations(node.visibleAnnotations)).append('|').append(annotations(node.invisibleAnnotations)).append('\n');
        for (org.objectweb.asm.tree.InnerClassNode inner : node.innerClasses) s.append("INNER|").append(inner.name)
             .append('|').append(inner.outerName).append('|').append(inner.innerName).append('|').append(inner.access).append('\n');
        for (FieldNode f:node.fields) s.append(f.access).append('|').append(f.name).append('|')
             .append(f.desc).append('|').append(f.signature).append('|').append(f.value)
             .append('|').append(annotations(f.visibleAnnotations)).append('|').append(annotations(f.invisibleAnnotations)).append('\n');
        return s.toString();
    }

    private static String value(Object v) {
        if (v == null) return "null";
        if (v instanceof AnnotationNode) { AnnotationNode a=(AnnotationNode)v; return a.desc+value(a.values); }
        if (v instanceof List) {
            StringBuilder s=new StringBuilder("[");
            for (Object item:(List<?>)v) s.append(value(item)).append(';');
            return s.append(']').toString();
        }
        if (v.getClass().isArray()) {
            StringBuilder s=new StringBuilder("[");
            for (int i=0;i<java.lang.reflect.Array.getLength(v);i++) s.append(value(java.lang.reflect.Array.get(v,i))).append(';');
            return s.append(']').toString();
        }
        return v.toString();
    }

    private static String annotations(List<AnnotationNode> a) { return value(a); }

    private static Map<Integer,String> bootstrapInventory(String javapFile) throws Exception {
        Map<Integer,String> result=new HashMap<Integer,String>();
        boolean active=false; int id=-1; List<String> arguments=new ArrayList<String>();
        for (String line:Files.readAllLines(Paths.get(javapFile))) {
            if (line.equals("BootstrapMethods:")) { active=true; continue; }
            if (!active) continue;
            if (line.startsWith("SourceFile:")) break;
            if (line.matches("  [0-9]+: .*")) {
                if (id>=0) { require(arguments.size()==4,"bootstrap arg count #"+id); result.put(id,arguments.get(0)+"|"+arguments.get(1)+"|"+arguments.get(3)+"|"+arguments.get(2)); }
                id=Integer.parseInt(line.trim().split(":")[0]); arguments.clear();
            } else if (line.startsWith("      #")) {
                String text=line.trim(); arguments.add(text.substring(text.indexOf(' ')+1));
            }
        }
        if (id>=0) { require(arguments.size()==4,"bootstrap arg count #"+id); result.put(id,arguments.get(0)+"|"+arguments.get(1)+"|"+arguments.get(3)+"|"+arguments.get(2)); }
        return result;
    }

    public static void main(String[] args) throws Exception {
        require(args.length >= 6, "usage: original.class normalized.class audit.tsv original.javap-v.txt srg-mcp.srg ownerJars...");
        Map<Integer,String> bootstrap=bootstrapInventory(args[3]);
        for (String line : Files.readAllLines(Paths.get(args[4]))) {
            if (!line.startsWith("MD: ")) continue;
            String[] tokens=line.split(" ");
            require(tokens.length==5,"bad MD mapping: " + line);
            String targetPath=tokens[3];
            MCP_NAMES.put(tokens[1]+" "+tokens[2],targetPath.substring(targetPath.lastIndexOf('/')+1));
        }
        for (int i=5;i<args.length;i++) JARS.add(new ZipFile(args[i]));
        byte[] original=Files.readAllBytes(Paths.get(args[0]));
        ClassNode before=new ClassNode(); new ClassReader(original).accept(before,0);
        require(BULLET.equals(before.name), "wrong class: " + before.name);
        require(before.version == Opcodes.V1_6 || before.version == Opcodes.V1_7 || before.version == Opcodes.V1_8, "unexpected class version");
        String originalFields=fieldShape(before);
        List<String> targetShapes=new ArrayList<String>();
        Map<String,Integer> indexedTargets=new LinkedHashMap<String,Integer>();
        List<String> rows=new ArrayList<String>();
        rows.add("bootstrapId\tmethod\tinstructionIndex\tflag\towner\tname\tlookupDesc\tsiteDesc\topcode\tinterface\tdeclarationOwner\tdeclarationAccess\tdeclarationMapping");
        int sites=0;
        for (MethodNode m:before.methods) {
            int index=0;
            for (AbstractInsnNode n=m.instructions.getFirst();n!=null;) {
                AbstractInsnNode next=n.getNext();
                if (n instanceof InvokeDynamicInsnNode) {
                    InvokeDynamicInsnNode d=(InvokeDynamicInsnNode)n;
                    Handle b=d.bsm;
                    require(b.getTag()==Opcodes.H_INVOKESTATIC && HANDLER.equals(b.getOwner()) && "m".equals(b.getName()) && BSM_DESC.equals(b.getDesc()),"unknown invokedynamic " + m.name + " #" + index);
                    require(d.bsmArgs.length==4 && d.bsmArgs[0] instanceof Integer && d.bsmArgs[1] instanceof Type && d.bsmArgs[2] instanceof Type && d.bsmArgs[3] instanceof String,"unknown bootstrap args " + m.name + " #" + index);
                    int flag=((Integer)d.bsmArgs[0]).intValue();
                    require(flag==0 || flag==1,"unsupported flag " + flag);
                    Type ownerType=(Type)d.bsmArgs[1], methodType=(Type)d.bsmArgs[2];
                    require(ownerType.getSort()==Type.OBJECT && methodType.getSort()==Type.METHOD,"bad owner/method type");
                    String owner=ownerType.getInternalName(), name=(String)d.bsmArgs[3];
                    String lookupDesc=methodType.getDescriptor();
                    Type[] argsOfMethod=methodType.getArgumentTypes();
                    Type[] siteArgs=Type.getArgumentTypes(d.desc);
                    Type returnType=methodType.getReturnType();
                    int expected=flag==0 ? argsOfMethod.length+1 : argsOfMethod.length;
                    require(siteArgs.length==expected,"arity mismatch " + m.name + " #" + index);
                    if(flag==0) require(siteArgs[0].equals(ownerType),"receiver mismatch " + m.name + " #" + index + " " + siteArgs[0] + " != " + ownerType);
                    for(int a=0;a<argsOfMethod.length;a++) require(siteArgs[a+(flag==0?1:0)].equals(argsOfMethod[a]),"argument mismatch " + m.name + " #" + index);
                    require(Type.getReturnType(d.desc).equals(returnType),"return mismatch " + m.name + " #" + index);
                    boolean itf=(ownerAccess(owner)&Opcodes.ACC_INTERFACE)!=0;
                    require(!(flag==1 && itf),"unexpected interface static method (Java 8 resolution review required)");
                    String declaration=methodDeclaration(owner,name,lookupDesc,new HashSet<String>());
                    require(declaration!=null,"target declaration absent " + owner + "." + name + lookupDesc);
                    String[] parts=declaration.split("\\|");
                    int declarationAccess=Integer.parseInt(parts[1]);
                    require(((declarationAccess & Opcodes.ACC_STATIC)!=0)==(flag==1),"staticness mismatch " + owner + "." + name + lookupDesc);
                    require((declarationAccess & Opcodes.ACC_PRIVATE)==0,"private target requires separate opcode/lookup proof " + owner + "." + name);
                    int opcode=flag==1?Opcodes.INVOKESTATIC:(itf?Opcodes.INVOKEINTERFACE:Opcodes.INVOKEVIRTUAL);
                    MethodInsnNode replacement=new MethodInsnNode(opcode,owner,name,lookupDesc,itf);
                    m.instructions.set(d,replacement);
                    String key=flag+"|"+owner+"|"+name+"|"+lookupDesc;
                    if (!indexedTargets.containsKey(key)) indexedTargets.put(key,indexedTargets.size());
                    int bootstrapId=indexedTargets.get(key);
                    rows.add(bootstrapId+"\t"+m.name+m.desc+"\t"+index+"\t"+flag+"\t"+owner+"\t"+name+"\t"+lookupDesc+"\t"+d.desc+"\t"+opcode+"\t"+itf+"\t"+parts[0]+"\t"+parts[1]+"\t"+(parts.length>2?parts[2]:"direct"));
                    sites++;
                }
                n=next;index++;
            }
            targetShapes.add(methodShape(m));
        }
        require(indexedTargets.size()==43,"distinct target count " + indexedTargets.size());
        require(bootstrap.size()==43,"javap bootstrap count " + bootstrap.size());
        for (Map.Entry<String,Integer> target:indexedTargets.entrySet()) require(target.getKey().equals(bootstrap.get(target.getValue())),"bootstrap index mismatch #"+target.getValue()+" expected "+target.getKey()+" actual "+bootstrap.get(target.getValue()));
        require(sites>=43,"physical sites unexpectedly fewer than targets");
        ClassWriter writer=new ClassWriter(0); before.accept(writer);
        byte[] normalized=writer.toByteArray();
        ClassNode after=new ClassNode(); new ClassReader(normalized).accept(after,0);
        require(originalFields.equals(fieldShape(after)),"class/field metadata shape changed");
        require(before.methods.size()==after.methods.size(),"method count changed");
        for(int i=0;i<before.methods.size();i++) require(targetShapes.get(i).equals(methodShape(after.methods.get(i))),"roundtrip method/CFG changed: " + before.methods.get(i).name);
        for(MethodNode m:after.methods) for(AbstractInsnNode n=m.instructions.getFirst();n!=null;n=n.getNext()) require(!(n instanceof InvokeDynamicInsnNode),"remaining invokedynamic " + m.name);
        File output=new File(args[1]); require(output.getParentFile().isDirectory(),"output parent unavailable");
        FileOutputStream stream=new FileOutputStream(output);try{stream.write(normalized);}finally{stream.close();}
        Files.write(Paths.get(args[2]),rows);
        System.out.println("PASS class="+before.name+" methods="+before.methods.size()+" fields="+before.fields.size()+" indexedTargets="+indexedTargets.size()+" physicalSites="+sites+" remainingIndy=0 methodShapeRoundtrip=PASS");
        for(ZipFile zip:JARS)zip.close();
    }
}
