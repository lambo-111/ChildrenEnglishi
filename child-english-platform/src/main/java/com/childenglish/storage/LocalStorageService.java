package com.childenglish.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.Instant;

@Service
public class LocalStorageService implements StorageService {

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    @Override
    public StorageType getType() {
        return StorageType.LOCAL;
    }

    @Override
    public void put(String fileName, byte[] data, String contentType) throws IOException {
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        Path filePath = uploadPath.resolve(fileName);
        Files.write(filePath, data, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    @Override
    public void put(String fileName, InputStream inputStream, long size, String contentType) throws IOException {
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        Path filePath = uploadPath.resolve(fileName);
        Files.copy(inputStream, filePath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
    }

    @Override
    public byte[] get(String fileName) throws IOException {
        Path filePath = Paths.get(uploadDir).resolve(fileName);
        if (!Files.exists(filePath)) {
            throw new IOException("文件不存在: " + fileName);
        }
        return Files.readAllBytes(filePath);
    }

    @Override
    public byte[] getRange(String fileName, long start, long end) throws IOException {
        Path filePath = Paths.get(uploadDir).resolve(fileName);
        if (!Files.exists(filePath)) {
            throw new IOException("文件不存在: " + fileName);
        }

        long fileSize = Files.size(filePath);
        long safeStart = Math.max(0, start);
        long safeEnd = Math.min(end, fileSize - 1);
        if (safeEnd < safeStart) {
            throw new IOException("无效范围: " + safeStart + "-" + safeEnd);
        }

        int len = (int) (safeEnd - safeStart + 1);
        try (java.io.RandomAccessFile raf = new java.io.RandomAccessFile(filePath.toFile(), "r")) {
            raf.seek(safeStart);
            byte[] buffer = new byte[len];
            int read = raf.read(buffer);
            if (read <= 0) {
                return new byte[0];
            }
            if (read < len) {
                byte[] actual = new byte[read];
                System.arraycopy(buffer, 0, actual, 0, read);
                return actual;
            }
            return buffer;
        }
    }

    @Override
    public boolean exists(String fileName) throws IOException {
        Path filePath = Paths.get(uploadDir).resolve(fileName);
        return Files.exists(filePath);
    }

    @Override
    public boolean delete(String fileName) throws IOException {
        Path filePath = Paths.get(uploadDir).resolve(fileName);
        return Files.deleteIfExists(filePath);
    }

    @Override
    public StoredObjectStat stat(String fileName) throws IOException {
        Path filePath = Paths.get(uploadDir).resolve(fileName);
        if (!Files.exists(filePath)) {
            throw new IOException("文件不存在: " + fileName);
        }
        long size = Files.size(filePath);
        Instant lastModified = Files.getLastModifiedTime(filePath).toInstant();
        String contentType = null;
        try {
            contentType = Files.probeContentType(filePath);
        } catch (Exception ignored) {
        }
        return new StoredObjectStat(size, lastModified, contentType);
    }

    @Override
    public String toPath(String fileName) {
        return Paths.get(uploadDir, fileName).toString();
    }
}
