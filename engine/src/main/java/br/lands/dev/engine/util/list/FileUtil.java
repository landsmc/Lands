package br.lands.dev.engine.util.list;

import br.lands.dev.engine.Engine;
import lombok.NonNull;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.function.Predicate;

public class FileUtil {

    public static void copy(final File source, final File destination, Predicate<Path> predicate) throws IOException {
        if (source.isDirectory()) {
            if (!destination.exists()) {
                destination.mkdir();
            }

            String[] files = source.list();

            if (files == null) {
                return;
            }

            for (String file : files) {
                File newSource = new File(source, file);

                if (predicate != null && !predicate.test(newSource.toPath())) {
                    continue;
                }

                File newDestination = new File(destination, file);
                copy(newSource, newDestination, predicate);
            }
        } else {
            try (InputStream inputStream = Files.newInputStream(source.toPath());
                 OutputStream outputStream = Files.newOutputStream(destination.toPath())) {

                byte[] buffer = new byte[1024];
                int bytesRead;

                while ((bytesRead = inputStream.read(buffer)) > 0) {
                    outputStream.write(buffer, 0, bytesRead);
                }
            }
        }
    }

    public static boolean delete(final File worldFile) {
        if (worldFile.exists()) {
            File[] files = worldFile.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        delete(file);
                    } else {
                        file.delete();
                    }
                }
            }
        }

        return worldFile.delete();
    }

    public static void deleteIfExists(Path dir) {
        if (Files.notExists(dir)) return;

        try {
            Files.walkFileTree(dir, new SimpleFileVisitor<>() {

                @NonNull
                @Override
                public FileVisitResult visitFile(@NonNull Path file, @NonNull BasicFileAttributes attrs)
                        throws IOException {
                    Files.delete(file);
                    return FileVisitResult.CONTINUE;
                }

                @NonNull
                @Override
                public FileVisitResult postVisitDirectory(@NonNull Path dir, IOException exc)
                        throws IOException {
                    Files.delete(dir);
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (IOException e) {
            Engine.getLogger().warning("Falha ao deletar " + dir + ": " + e.getMessage());
        }
    }
}