package com.childenglish.storage;

import java.time.Instant;

public class StoredObjectStat {
    private final long size;
    private final Instant lastModified;
    private final String contentType;

    public StoredObjectStat(long size, Instant lastModified, String contentType) {
        this.size = size;
        this.lastModified = lastModified;
        this.contentType = contentType;
    }

    public long getSize() {
        return size;
    }

    public Instant getLastModified() {
        return lastModified;
    }

    public String getContentType() {
        return contentType;
    }
}
