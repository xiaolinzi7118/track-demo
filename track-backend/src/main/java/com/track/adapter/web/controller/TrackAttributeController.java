package com.track.adapter.web.controller;

import com.track.application.support.PermissionChecker;
import com.track.adapter.web.response.Result;
import com.track.infrastructure.dao.po.TrackAttribute;
import com.track.application.service.TrackAttributeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
/**
 * TrackAttributeController 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@RestController
@RequestMapping("/api/attribute")
public class TrackAttributeController {

    @Autowired
    private TrackAttributeService trackAttributeService;

    @Autowired
    private PermissionChecker permissionChecker;
    /**
     * list 方法。
     *
     * @param keyword 参数。
     * @param attributeType 参数。
     * @param pageNum 参数。
     * @param pageSize 参数。
     * @return 返回结果。
     */

    @GetMapping("/list")
    public Result<Page<TrackAttribute>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String attributeType,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        permissionChecker.checkPermission("attribute:view");
        return trackAttributeService.list(keyword, attributeType, pageNum, pageSize);
    }
    /**
     * detail 方法。
     *
     * @param id 参数。
     * @return 返回结果。
     */

    @GetMapping("/detail")
    public Result<TrackAttribute> detail(@RequestParam Long id) {
        permissionChecker.checkPermission("attribute:view");
        return trackAttributeService.detail(id);
    }
    /**
     * all 方法。
     *
     * @return 返回结果。
     */

    @GetMapping("/all")
    public Result<List<TrackAttribute>> all() {
        permissionChecker.checkPermission("attribute:view");
        return trackAttributeService.all();
    }
    /**
     * add 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */

    @PostMapping("/add")
    public Result<TrackAttribute> add(@RequestBody TrackAttribute request) {
        permissionChecker.checkPermission("attribute:add");
        return trackAttributeService.add(request);
    }
    /**
     * update 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */

    @PostMapping("/update")
    public Result<TrackAttribute> update(@RequestBody TrackAttribute request) {
        permissionChecker.checkPermission("attribute:edit");
        return trackAttributeService.update(request);
    }
    /**
     * delete 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */

    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody Map<String, Long> request) {
        permissionChecker.checkPermission("attribute:delete");
        return trackAttributeService.delete(request.get("id"));
    }
    /**
     * importExcel 方法。
     *
     * @param file 参数。
     * @return 返回结果。
     */

    @PostMapping("/import")
    public Result<Map<String, Object>> importExcel(@RequestParam("file") MultipartFile file) {
        permissionChecker.checkPermission("attribute:add");
        return trackAttributeService.importExcel(file);
    }
}

