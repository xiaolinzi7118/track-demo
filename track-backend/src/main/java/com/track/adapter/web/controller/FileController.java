package com.track.adapter.web.controller;

import com.track.adapter.web.response.Result;
import com.track.application.service.FileAssetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
/**
 * FileController 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@RestController
@RequestMapping("/api/file")
public class FileController {

    @Autowired
    private FileAssetService fileAssetService;
    /**
     * uploadImage 方法。
     *
     * @param file 参数。
     * @return 返回结果。
     */

    @PostMapping("/upload-image")
    public Result<Map<String, Object>> uploadImage(@RequestParam("file") MultipartFile file) {
        return fileAssetService.uploadImage(file);
    }
    /**
     * preview 方法。
     *
     * @param fileId 参数。
     * @return 返回结果。
     */

    @GetMapping("/preview/{fileId}")
    public ResponseEntity<byte[]> preview(@PathVariable String fileId) {
        return fileAssetService.preview(fileId);
    }
}

