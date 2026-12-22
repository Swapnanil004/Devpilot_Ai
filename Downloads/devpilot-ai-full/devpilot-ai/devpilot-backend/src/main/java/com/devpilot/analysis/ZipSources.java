package com.devpilot.analysis;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.zip.*;

/** Reads .java files from a GitHub zipball in memory, with limits. Nothing is written to disk or executed. */
public final class ZipSources {
    static final int MAX_FILE = 200_000, MAX_FILES = 2_000;
    static final long MAX_TOTAL = 100_000_000L;

    public record Result(String commit, List<SourceFile> files, int skipped) { }

    public static Result read(InputStream in) throws IOException {
        List<SourceFile> files = new ArrayList<>();
        String commit = null;
        int skipped = 0;
        long total = 0;
        byte[] buffer = new byte[8192];
        try (ZipInputStream zip = new ZipInputStream(in)) {
            for (ZipEntry e; (e = zip.getNextEntry()) != null; ) {
                String name = e.getName();
                int slash = name.indexOf('/');
                if (slash < 0) continue;
                if (commit == null) commit = name.substring(name.lastIndexOf('-', slash) + 1, slash);
                boolean wanted = !e.isDirectory() && name.endsWith(".java");
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                long size = 0;
                // Every entry is read and counted, so a zip bomb cannot hide in skipped files.
                for (int n; (n = zip.read(buffer)) > 0; ) {
                    size += n;
                    total += n;
                    if (total > MAX_TOTAL) throw new IOException("Repository is too large to index");
                    if (wanted && size <= MAX_FILE) out.write(buffer, 0, n);
                }
                if (!wanted) continue;
                String content = out.toString(StandardCharsets.UTF_8);
                if (size > MAX_FILE || content.indexOf('\0') >= 0 || files.size() >= MAX_FILES) skipped++;
                else files.add(new SourceFile(name.substring(slash + 1), content));
            }
        }
        return new Result(commit, files, skipped);
    }
}
