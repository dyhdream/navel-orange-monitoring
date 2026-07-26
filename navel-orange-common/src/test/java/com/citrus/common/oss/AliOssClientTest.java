package com.citrus.common.oss;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

@Slf4j
@SpringBootTest(
    classes = AliOssClientTest.TestConfig.class,
    properties = {
        "aliyun.oss.endpoint=oss-cn-beijing.aliyuncs.com",
        "aliyun.oss.access-key-id=${ALI_ACCESS_KEY_ID}",
        "aliyun.oss.access-key-secret=${ALI_ACCESS_KEY_SECRET}",
        "aliyun.oss.bucket-name=navel-orange-monitoring",
        "aliyun.oss.url-prefix=https://navel-orange-monitoring.oss-cn-beijing.aliyuncs.com"
    }
)
public class AliOssClientTest {

    @SpringBootApplication
    static class TestConfig {
    }

    @Autowired
    private AliOssClient aliOssClient;

    private static final String IMAGE_DIR = "C:\\Users\\xingyu\\Pictures\\Camera Roll";

    @Test
    public void testUploadLocalImages() throws IOException {
        log.info("===== 测试上传本地图片 =====");

        File dir = new File(IMAGE_DIR);
        if (!dir.exists()) {
            log.error("目录不存在: {}", IMAGE_DIR);
            return;
        }

        File[] files = dir.listFiles((d, name) -> 
            name.toLowerCase().endsWith(".jpg") || 
            name.toLowerCase().endsWith(".jpeg") || 
            name.toLowerCase().endsWith(".png"));

        if (files == null || files.length == 0) {
            log.error("目录中没有图片文件");
            return;
        }

        // 上传前2张图片
        int count = 0;
        for (File file : files) {
            if (count >= 2) break;

            String contentType = Files.probeContentType(file.toPath());
            if (contentType == null) {
                contentType = file.getName().endsWith(".png") ? "image/png" : "image/jpeg";
            }

            MultipartFile multipartFile = new MockMultipartFile(
                    "file",
                    file.getName(),
                    contentType,
                    Files.readAllBytes(file.toPath())
            );

            log.info("开始上传: {} ({}KB)", file.getName(), file.length() / 1024);
            String url = aliOssClient.upload(multipartFile, "images/upload");
            log.info("上传成功: {}", url);

            count++;
        }

        log.info("===== 上传完成，共{}张图片 =====", count);
    }

    @Test
    public void testUploadSingleImage() throws IOException {
        log.info("===== 测试上传单张图片 =====");

        File dir = new File(IMAGE_DIR);
        File[] files = dir.listFiles((d, name) -> name.toLowerCase().endsWith(".jpg"));

        if (files == null || files.length == 0) {
            log.error("没有找到JPG图片");
            return;
        }

        File file = files[0];
        MultipartFile multipartFile = new MockMultipartFile(
                "file",
                file.getName(),
                "image/jpeg",
                Files.readAllBytes(file.toPath())
        );

        log.info("上传文件: {} ({}KB)", file.getName(), file.length() / 1024);
        String url = aliOssClient.upload(multipartFile, "images/single");
        log.info("访问URL: {}", url);
    }
}
