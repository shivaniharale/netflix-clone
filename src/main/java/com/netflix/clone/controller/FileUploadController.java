package com.netflix.clone.controller;

import com.netflix.clone.service.FileUploadService;
import jakarta.mail.Multipart;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
public class FileUploadController {

    @Autowired
    private FileUploadService fileUploadService;

    @PostMapping("/upload/video")
    public ResponseEntity<Map<String,String>> uploadVideo(@RequestParam("file")MultipartFile multipartFile){
        String uuid =fileUploadService.storeVideoFile(multipartFile);
        return ResponseEntity.ok(buildUploadResponse(uuid,multipartFile));
    }

    @PostMapping("/upload/image")
    public ResponseEntity<Map<String,String>> uploadImage(@RequestParam("file")MultipartFile multipartFile){
        String uuid =fileUploadService.storeImageFile(multipartFile);
        return ResponseEntity.ok(buildUploadResponse(uuid,multipartFile));
    }

    private Map<String, String> buildUploadResponse(String uuid, MultipartFile multipartFile) {
        Map<String,String> respones = new HashMap<>();
        respones.put("uuid",uuid);
        respones.put("size", multipartFile.getOriginalFilename());
        respones.put("size",String.valueOf(multipartFile.getSize()));
        return respones;
    }

    @GetMapping("/video/{uuid}")
    public ResponseEntity<Resource> serveVideo(@PathVariable String uuid,
                                               @RequestHeader(value = "Range",required = false) String rangeHeader,
                                               @RequestHeader(value = "token",required = false) String tokenHeader){
        return fileUploadService.serveVideo(uuid,rangeHeader);

    }
    @GetMapping("/image/{uuid}")
    public ResponseEntity<Resource> serveVideo(@PathVariable String uuid){
        return fileUploadService.serveImage(uuid);

    }

}
