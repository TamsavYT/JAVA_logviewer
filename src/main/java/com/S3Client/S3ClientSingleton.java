package com.S3Client;

import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

public class S3ClientSingleton {
    private static final S3Client s3 = S3Client.builder().region(Region.AP_SOUTHEAST_2).build();
    public static S3Client getClient(){
        return s3;
    }
}
