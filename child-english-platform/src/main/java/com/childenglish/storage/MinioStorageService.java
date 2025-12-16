package com.childenglish.storage;

import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.StatObjectResponse;
import io.minio.StatObjectArgs;
import io.minio.errors.ErrorResponseException;
import io.minio.errors.InsufficientDataException;
import io.minio.errors.InternalException;
import io.minio.errors.InvalidResponseException;
import io.minio.errors.ServerException;
import io.minio.errors.XmlParserException;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;

public class MinioStorageService implements StorageService {

    private final MinioClient minioClient;
    private final String bucket;
    private final String prefix;

    public MinioStorageService(MinioClient minioClient, String bucket, String prefix) {
        this.minioClient = minioClient;
        this.bucket = bucket;
        this.prefix = (prefix == null ? "" : prefix);
    }

    @Override
    public StorageType getType() {
        return StorageType.MINIO;
    }

    @Override
    public void put(String fileName, byte[] data, String contentType) throws IOException {
        try (ByteArrayInputStream bais = new ByteArrayInputStream(data)) {
            put(fileName, bais, data.length, contentType);
        }
    }

    @Override
    public void put(String fileName, InputStream inputStream, long size, String contentType) throws IOException {
        String objectName = objectName(fileName);
        String ct = contentType != null ? contentType : "application/octet-stream";

        try {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectName)
                            .stream(inputStream, size, -1)
                            .contentType(ct)
                            .build()
            );
        } catch (ErrorResponseException | InsufficientDataException | InternalException | InvalidKeyException |
                 InvalidResponseException | NoSuchAlgorithmException | ServerException | XmlParserException e) {
            throw new IOException("MinIO上传失败: " + e.getMessage(), e);
        }
    }

    @Override
    public byte[] get(String fileName) throws IOException {
        String objectName = objectName(fileName);
        try (InputStream in = minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(bucket)
                        .object(objectName)
                        .build());
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {

            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) >= 0) {
                bos.write(buf, 0, n);
            }
            return bos.toByteArray();
        } catch (ErrorResponseException | InsufficientDataException | InternalException | InvalidKeyException |
                 InvalidResponseException | NoSuchAlgorithmException | ServerException | XmlParserException e) {
            throw new IOException("MinIO读取失败: " + e.getMessage(), e);
        }
    }

    @Override
    public byte[] getRange(String fileName, long start, long end) throws IOException {
        long safeStart = Math.max(0, start);
        long safeEnd = Math.max(safeStart, end);

        String objectName = objectName(fileName);
        long len = safeEnd - safeStart + 1;

        try (InputStream in = minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(bucket)
                        .object(objectName)
                        .offset(safeStart)
                        .length(len)
                        .build());
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {

            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) >= 0) {
                bos.write(buf, 0, n);
            }
            return bos.toByteArray();
        } catch (ErrorResponseException | InsufficientDataException | InternalException | InvalidKeyException |
                 InvalidResponseException | NoSuchAlgorithmException | ServerException | XmlParserException e) {
            throw new IOException("MinIO读取失败: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean exists(String fileName) throws IOException {
        try {
            stat(fileName);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    @Override
    public boolean delete(String fileName) throws IOException {
        String objectName = objectName(fileName);
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectName)
                            .build()
            );
            return true;
        } catch (ErrorResponseException | InsufficientDataException | InternalException | InvalidKeyException |
                 InvalidResponseException | NoSuchAlgorithmException | ServerException | XmlParserException e) {
            throw new IOException("MinIO删除失败: " + e.getMessage(), e);
        }
    }

    @Override
    public StoredObjectStat stat(String fileName) throws IOException {
        String objectName = objectName(fileName);
        try {
            StatObjectResponse resp = minioClient.statObject(
                    StatObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectName)
                            .build()
            );
            long size = resp.size();
            Instant lastModified = resp.lastModified() != null ? resp.lastModified().toInstant() : Instant.now();
            String contentType = resp.contentType();
            return new StoredObjectStat(size, lastModified, contentType);
        } catch (ErrorResponseException | InsufficientDataException | InternalException | InvalidKeyException |
                 InvalidResponseException | NoSuchAlgorithmException | ServerException | XmlParserException e) {
            throw new IOException("MinIO对象不存在或无法访问: " + e.getMessage(), e);
        }
    }

    @Override
    public String toPath(String fileName) {
        return "minio://" + bucket + "/" + objectName(fileName);
    }

    private String objectName(String fileName) {
        if (prefix.isEmpty()) {
            return fileName;
        }
        if (prefix.endsWith("/")) {
            return prefix + fileName;
        }
        return prefix + "/" + fileName;
    }
}
