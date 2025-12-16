package com.childenglish.storage;

import java.io.IOException;
import java.io.InputStream;

public class StorageRouterService implements StorageService {

    private final StorageType activeType;
    private final StorageService local;
    private final StorageService minio;

    public StorageRouterService(StorageType activeType, StorageService local, StorageService minio) {
        this.activeType = activeType;
        this.local = local;
        this.minio = minio;
    }

    private StorageService delegate() {
        if (activeType == StorageType.MINIO) {
            if (minio == null) {
                throw new IllegalStateException("MinIO存储未配置");
            }
            return minio;
        }
        return local;
    }

    @Override
    public StorageType getType() {
        return activeType;
    }

    @Override
    public void put(String fileName, byte[] data, String contentType) throws IOException {
        delegate().put(fileName, data, contentType);
    }

    @Override
    public void put(String fileName, InputStream inputStream, long size, String contentType) throws IOException {
        delegate().put(fileName, inputStream, size, contentType);
    }

    @Override
    public byte[] get(String fileName) throws IOException {
        return delegate().get(fileName);
    }

    @Override
    public byte[] getRange(String fileName, long start, long end) throws IOException {
        return delegate().getRange(fileName, start, end);
    }

    @Override
    public boolean exists(String fileName) throws IOException {
        return delegate().exists(fileName);
    }

    @Override
    public boolean delete(String fileName) throws IOException {
        return delegate().delete(fileName);
    }

    @Override
    public StoredObjectStat stat(String fileName) throws IOException {
        return delegate().stat(fileName);
    }

    @Override
    public String toPath(String fileName) {
        return delegate().toPath(fileName);
    }
}
