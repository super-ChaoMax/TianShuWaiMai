package com.chaao.appserver.util;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Slf4j
@Component
public class UploadFile {

    @Autowired
    private AliyunOssUtil ossUtil;

    public String uploadFileOSS(String qianzhui,MultipartFile file) {
        // 2. 核心优化：将文件上传移到事务之外！
        // 文件上传是网络IO，非常耗时。如果放在事务里，会导致数据库连接被长时间占用。
        String imageUrl = null;



        if (file != null && !file.isEmpty()) {
            try {
                // 调用注入好的工具类进行上传

                // 定义 OSS 存储路径，使用当前时间毫秒值加原始文件名，避免文件名冲突
//                String objectName = "emp/avatars/" + System.currentTimeMillis() + "_" + imageFile.getOriginalFilename();

                //我们再加上当前系统时间作为文件夹，而文件名的话：用UUID + 原始文件名
                String nowTime = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MMdd"));
                String dir=qianzhui + nowTime + "/";

                //3.优化: 我们用UUID（java提供的） 来生成一个唯一的文件名
                String uuid = UUID.randomUUID().toString();
                String uuidFileName = uuid + "_" + file.getOriginalFilename();
                String objectName = dir + uuidFileName;

                imageUrl = ossUtil.uploadFile(file, objectName);
            } catch (Exception e) {
                log.error("图片上传OSS失败", e);
                throw new RuntimeException("上传失败，请重试");
            }
        }
        return imageUrl;
    }


    public String uploadFileBD(MultipartFile file) {

        // 2. 核心优化：将文件上传移到事务之外！
        // 文件上传是网络IO，非常耗时。如果放在事务里，会导致数据库连接被长时间占用。
        String imageUrl = null;


//        本地存储

        if (file != null && !file.isEmpty()) {

            //保存到本地存储
            try {
                //1.定义 OSS 存储路径，
                String nowTime = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MMdd"));
                String dir = "D://tianshuwaimai/images/";

                //3.优化: 我们用UUID（java提供的） 来生成一个唯一的文件名
                String uuid = UUID.randomUUID().toString();
                String uuidFileName = uuid + "_" + file.getOriginalFilename();
                String objectName = dir + uuidFileName;

                imageUrl = objectName;
                file.transferTo(new File(dir + uuidFileName));

            } catch (Exception e) {
                log.error("图片本地存储失败", e);
                throw new RuntimeException("图片本地存储失败，请重试");
            }


        }
        return imageUrl;
    }








}
