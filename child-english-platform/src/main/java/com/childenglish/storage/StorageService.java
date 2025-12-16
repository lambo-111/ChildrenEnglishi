package com.childenglish.storage;

import java.io.IOException;
import java.io.InputStream;

public interface StorageService {
    StorageType getType();

    void put(String fileName, byte[] data, String contentType) throws IOException;

    void put(String fileName, InputStream inputStream, long size, String contentType) throws IOException;

    byte[] get(String fileName) throws IOException;

    byte[] getRange(String fileName, long start, long end) throws IOException;

    boolean exists(String fileName) throws IOException;

    boolean delete(String fileName) throws IOException;

    StoredObjectStat stat(String fileName) throws IOException;

    String toPath(String fileName);
}
