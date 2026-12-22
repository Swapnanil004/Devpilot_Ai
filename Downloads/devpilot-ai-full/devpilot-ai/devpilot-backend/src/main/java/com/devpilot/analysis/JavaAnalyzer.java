package com.devpilot.analysis;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.*;
import com.github.javaparser.ast.expr.AnnotationExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import java.util.*;

/** Type-level static analysis. Method-call resolution would need JavaParser's symbol solver. */
public final class JavaAnalyzer {
    public record Symbol(String path, String name, String kind, String qualifiedName, int start, int end,
            String signature) { }
    public record Chunk(String path, int index, int start, int end, String content) { }
    public record Edge(String source, String target, String type) { }
    public record Analysis(List<Symbol> symbols, List<Chunk> chunks, List<Edge> edges, int unparsed) { }

    static final int CHUNK_LINES = 80;

    public static Analysis analyze(List<SourceFile> files) {
        JavaParser parser = new JavaParser(new ParserConfiguration()
                .setLanguageLevel(ParserConfiguration.LanguageLevel.BLEEDING_EDGE));
        List<Symbol> symbols = new ArrayList<>();
        List<Chunk> chunks = new ArrayList<>();
        Map<String, TypeDeclaration<?>> types = new LinkedHashMap<>();
        Map<String, CompilationUnit> units = new HashMap<>();
        Set<String> seen = new HashSet<>();
        int unparsed = 0;
        for (SourceFile file : files) {
            chunk(file, chunks);
            var result = parser.parse(file.content());
            if (!result.isSuccessful() || result.getResult().isEmpty()) {
                unparsed++; // still searchable through its chunks
                continue;
            }
            CompilationUnit unit = result.getResult().get();
            for (TypeDeclaration<?> type : unit.findAll(TypeDeclaration.class)) {
                String fqn = (String) type.getFullyQualifiedName().map(Object::toString).orElse(null);
                if (fqn == null || types.containsKey(fqn)) continue;
                types.put(fqn, type);
                units.put(fqn, unit);
                add(symbols, seen, file, type, type.getNameAsString(), kind(type), fqn, type.getNameAsString());
                for (BodyDeclaration<?> member : type.getMembers()) {
                    if (member instanceof MethodDeclaration m) {
                        add(symbols, seen, file, m, m.getNameAsString(), "METHOD", fqn + "#" + m.getNameAsString(),
                                m.getDeclarationAsString(true, false, true));
                    } else if (member instanceof ConstructorDeclaration c) {
                        add(symbols, seen, file, c, c.getNameAsString(), "CONSTRUCTOR", fqn + "#<init>",
                                c.getDeclarationAsString(true, false, true));
                    }
                }
            }
        }
        Set<Edge> edges = new LinkedHashSet<>();
        types.forEach((fqn, type) -> edges(fqn, type, units.get(fqn), types.keySet(), edges));
        return new Analysis(symbols, chunks, new ArrayList<>(edges), unparsed);
    }

    private static String kind(TypeDeclaration<?> type) {
        if (type instanceof ClassOrInterfaceDeclaration c) return c.isInterface() ? "INTERFACE" : "CLASS";
        if (type instanceof EnumDeclaration) return "ENUM";
        if (type instanceof AnnotationDeclaration) return "ANNOTATION";
        return "RECORD";
    }

    private static void add(List<Symbol> out, Set<String> seen, SourceFile file, Node node, String name,
            String kind, String qualified, String signature) {
        if (node.getRange().isEmpty() || name.length() > 500 || qualified.length() > 1500) return;
        int start = node.getRange().get().begin.line;
        if (seen.add(file.path() + '|' + kind + '|' + qualified + '|' + start)) {
            out.add(new Symbol(file.path(), name, kind, qualified, start, node.getRange().get().end.line, signature));
        }
    }

    /** Fixed line windows with overlap: every line is searchable and line numbers are exact. */
    private static void chunk(SourceFile file, List<Chunk> out) {
        String[] lines = file.content().split("\n", -1);
        for (int start = 0, index = 0; start < lines.length; start += CHUNK_LINES - 10, index++) {
            int end = Math.min(start + CHUNK_LINES, lines.length);
            out.add(new Chunk(file.path(), index, start + 1, end,
                    String.join("\n", Arrays.copyOfRange(lines, start, end))));
            if (end == lines.length) break;
        }
    }

    private static void edges(String source, TypeDeclaration<?> type, CompilationUnit unit, Set<String> known,
            Set<Edge> out) {
        Set<String> extended = new HashSet<>(), implemented = new HashSet<>(), injected = new HashSet<>();
        if (type instanceof ClassOrInterfaceDeclaration c) {
            c.getExtendedTypes().forEach(t -> extended.add(t.getNameWithScope()));
            c.getImplementedTypes().forEach(t -> implemented.add(t.getNameWithScope()));
        }
        for (BodyDeclaration<?> member : type.getMembers()) {
            if (member instanceof FieldDeclaration f) {
                f.getVariables().forEach(v -> v.getType().findAll(ClassOrInterfaceType.class)
                        .forEach(t -> injected.add(t.getNameWithScope())));
            }
        }
        Set<String> names = new LinkedHashSet<>(extended);
        names.addAll(implemented);
        names.addAll(injected);
        type.findAll(ClassOrInterfaceType.class).forEach(t -> names.add(t.getNameWithScope()));
        type.findAll(AnnotationExpr.class).forEach(a -> names.add(a.getNameAsString()));
        type.findAll(NameExpr.class).forEach(n -> { // static calls such as Foo.bar()
            if (Character.isUpperCase(n.getNameAsString().charAt(0))) names.add(n.getNameAsString());
        });
        for (String name : names) {
            String target = resolve(name, source, unit, known);
            if (target == null || target.equals(source)) continue;
            String kind = extended.contains(name) ? "EXTENDS" : implemented.contains(name) ? "IMPLEMENTS"
                    : injected.contains(name) ? "INJECTS" : "REFERENCES";
            out.add(new Edge(source, target, kind));
        }
    }

    private static String resolve(String name, String source, CompilationUnit unit, Set<String> known) {
        if (known.contains(name)) return name;
        for (var i : unit.getImports()) {
            if (i.isStatic() || i.isAsterisk()) continue;
            String imported = i.getNameAsString();
            if (imported.endsWith("." + name)) return known.contains(imported) ? imported : null;
        }
        // nested in this type or an enclosing one, then the same package
        for (String scope = source; !scope.isEmpty(); scope = parent(scope)) {
            if (known.contains(scope + "." + name)) return scope + "." + name;
        }
        if (unit.getPackageDeclaration().isEmpty() && known.contains(name)) return name;
        for (var i : unit.getImports()) {
            String candidate = i.getNameAsString() + "." + name;
            if (!i.isStatic() && i.isAsterisk() && known.contains(candidate)) return candidate;
        }
        return null;
    }

    private static String parent(String name) {
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(0, dot);
    }
}
