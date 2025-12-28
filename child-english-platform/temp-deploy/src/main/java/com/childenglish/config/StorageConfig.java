package com.childenglish.config;

import com.childenglish.storage.LocalStorageService;
import com.childenglish.storage.MinioStorageService;
import com.childenglish.storage.StorageRouterService;
import com.childenglish.storage.StorageService;
import com.childenglish.storage.StorageType;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
@EnableConfigurationProperties(StorageProperties.class)
public class StorageConfig {

    @Bean
    @ConditionalOnProperty(value = "storage.type", havingValue = "minio")
    public MinioClient minioClient(StorageProperties props) {
        StorageProperties.Minio m = props.getMinio();
        return MinioClient.builder()
                .endpoint(m.getEndpoint())
                .credentials(m.getAccessKey(), m.getSecretKey())
                .build();
    }

    @Bean
    @ConditionalOnProperty(value = "storage.type", havingValue = "minio")
    public MinioStorageService minioStorageService(StorageProperties props, MinioClient minioClient) throws Exception {
        StorageProperties.Minio m = props.getMinio();
        if (m.isAutoCreateBucket()) {
            boolean exists = minioClient.bucketExists(BucketExistsArgs.builder().bucket(m.getBucket()).build());
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(m.getBucket()).build());
            }
        }
        return new MinioStorageService(minioClient, m.getBucket(), m.getPrefix());
    }

    @Bean
    @Primary
    public StorageService storageService(StorageProperties props, LocalStorageService localStorageService,
                                         org.springframework.beans.factory.ObjectProvider<MinioStorageService> minioProvider) {
        StorageType active;
        if ("minio".equalsIgnoreCase(props.getType())) {
            active = StorageType.MINIO;
        } else {
            active = StorageType.LOCAL;
        }
        return new StorageRouterService(active, localStorageService, minioProvider.getIfAvailable());
    }
}
