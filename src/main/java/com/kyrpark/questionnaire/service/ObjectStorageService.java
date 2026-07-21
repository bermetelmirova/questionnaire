package com.kyrpark.questionnaire.service;

import com.kyrpark.questionnaire.config.StorageProperties;
import io.minio.BucketExistsArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.http.Method;
import java.io.InputStream;
import java.util.concurrent.TimeUnit;
import org.springframework.stereotype.Service;

/** Thin infrastructure wrapper over the MinIO/S3 client. */
@Service
public class ObjectStorageService {

    private final MinioClient minioClient;
    private final StorageProperties props;
    private volatile boolean bucketReady = false;

    public ObjectStorageService(MinioClient minioClient, StorageProperties props) {
        this.minioClient = minioClient;
        this.props = props;
    }

    public String bucket() {
        return props.bucket();
    }

    public int presignExpiryMinutes() {
        return props.presignExpiryMinutes();
    }

    public synchronized void ensureBucket() {
        if (bucketReady) {
            return;
        }
        try {
            boolean exists = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(props.bucket()).build());
            if (!exists) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(props.bucket()).build());
            }
            bucketReady = true;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to ensure MinIO bucket '" + props.bucket() + "'", e);
        }
    }

    public String presignPut(String objectKey) {
        try {
            return minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .method(Method.PUT)
                    .bucket(props.bucket())
                    .object(objectKey)
                    .expiry(props.presignExpiryMinutes(), TimeUnit.MINUTES)
                    .build());
        } catch (Exception e) {
            throw new IllegalStateException("Failed to presign upload URL", e);
        }
    }

    public void putObject(String objectKey, InputStream stream, long size, String contentType) {
        try {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(props.bucket())
                    .object(objectKey)
                    .stream(stream, size, -1)
                    .contentType(contentType != null ? contentType : "application/octet-stream")
                    .build());
        } catch (Exception e) {
            throw new IllegalStateException("Failed to upload to MinIO", e);
        }
    }

    public String publicUrl(String objectKey) {
        String base = props.publicEndpoint().replaceAll("/+$", "");
        return base + "/" + props.bucket() + "/" + objectKey;
    }
}
