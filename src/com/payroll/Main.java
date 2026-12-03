package com.payroll;

import org.apache.catalina.startup.Bootstrap;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.stream.Stream;

public class Main {
    public static void main(String[] args) throws Exception {
        Path projectDir = Paths.get("").toAbsolutePath();
        Path tomcatDir = projectDir.resolve("tomcat");
        Path webContentDir = projectDir.resolve("WebContent");
        Path deployedAppDir = tomcatDir.resolve("webapps").resolve("SmartPayroll");

        if (!Files.isDirectory(tomcatDir)) {
            System.err.println("Tomcat directory not found at: " + tomcatDir);
            return;
        }

        // Sync WebContent (JSP, CSS, compiled classes, WEB-INF) to Tomcat webapps/SmartPayroll
        syncDirectory(webContentDir, deployedAppDir);

        File tempDir = tomcatDir.resolve("temp").toFile();
        if (!tempDir.exists()) {
            tempDir.mkdirs();
        }

        System.setProperty("catalina.home", tomcatDir.toString());
        System.setProperty("catalina.base", tomcatDir.toString());
        System.setProperty("java.io.tmpdir", tempDir.getAbsolutePath());

        System.out.println("============================================================");
        System.out.println("Smart Employee Attendance & Payroll Management System");
        System.out.println("Open in browser: http://localhost:8080/SmartPayroll/");
        System.out.println("============================================================");

        Bootstrap.main(new String[] { "start" });
    }

    private static void syncDirectory(Path source, Path target) throws IOException {
        try (Stream<Path> stream = Files.walk(source)) {
            for (Path srcPath : (Iterable<Path>) stream::iterator) {
                Path destPath = target.resolve(source.relativize(srcPath));
                if (Files.isDirectory(srcPath)) {
                    Files.createDirectories(destPath);
                } else {
                    Files.createDirectories(destPath.getParent());
                    Files.copy(srcPath, destPath, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }
}
