package com.devpilot.analysis;

import java.io.*;
import java.util.*;
import java.util.zip.*;

/** Dependency-light checks, runnable with plain java (-ea). */
public class AnalysisSmoke {
    public static void main(String[] args) throws IOException {
        var files = List.of(
                new SourceFile("a/Repo.java", "package a;\npublic interface Repo { void save(); }"),
                new SourceFile("a/Service.java", "package a;\npublic class Service {\n private final Repo repo;\n"
                        + " Service(Repo r) { repo = r; }\n void run() { repo.save(); }\n}"),
                new SourceFile("b/Web.java", "package b;\nimport a.Service;\npublic class Web { Service s; }"),
                new SourceFile("b/Broken.java", "class {"));
        var a = JavaAnalyzer.analyze(files);
        assert a.unparsed() == 1 && a.chunks().size() == 4;
        assert a.edges().contains(new JavaAnalyzer.Edge("a.Service", "a.Repo", "INJECTS")) : a.edges();
        assert a.edges().contains(new JavaAnalyzer.Edge("b.Web", "a.Service", "INJECTS"));
        assert Impact.of("a.Repo", a.edges(), 5).equals(List.of(new Impact.Hit("a.Service", 1),
                new Impact.Hit("b.Web", 2)));
        assert a.symbols().stream().anyMatch(s -> s.qualifiedName().equals("a.Service#run") && s.start() == 5);
        assert SearchTerms.toTsQuery("How does UserService work?'); drop").equals("user:* | service:* | drop:*");

        var bytes = new ByteArrayOutputStream();
        try (var zip = new ZipOutputStream(bytes)) {
            for (String name : new String[] {"me-app-abc123/src/A.java", "me-app-abc123/.env"}) {
                zip.putNextEntry(new ZipEntry(name));
                zip.write("class A {}".getBytes());
            }
        }
        var read = ZipSources.read(new ByteArrayInputStream(bytes.toByteArray()));
        assert read.commit().equals("abc123") && read.files().size() == 1
                && read.files().getFirst().path().equals("src/A.java");
        System.out.println("ALL ANALYSIS CHECKS PASSED");
    }
}
