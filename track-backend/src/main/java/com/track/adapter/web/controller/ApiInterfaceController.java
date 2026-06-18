package com.track.adapter.web.controller;

import com.track.adapter.web.response.Result;
import com.track.application.support.PermissionChecker;
import com.track.infrastructure.dao.po.ApiInterface;
import com.track.application.service.ApiInterfaceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
/**
 * ApiInterfaceController 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@RestController
@RequestMapping("/api/api-interface")
public class ApiInterfaceController {

    @Autowired
    private ApiInterfaceService apiInterfaceService;

    @Autowired
    private PermissionChecker permissionChecker;
    /**
     * list 方法。
     *
     * @param keyword 参数。
     * @param pageNum 参数。
     * @param pageSize 参数。
     * @return 返回结果。
     */

    @GetMapping("/list")
    public Result<Page<ApiInterface>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        permissionChecker.checkPermission("api-interface:view");
        return apiInterfaceService.list(keyword, pageNum, pageSize);
    }
    /**
     * all 方法。
     *
     * @return 返回结果。
     */

    @GetMapping("/all")
    public Result<List<ApiInterface>> all() {
        return apiInterfaceService.all();
    }
    /**
     * detail 方法。
     *
     * @param id 参数。
     * @return 返回结果。
     */

    @GetMapping("/detail")
    public Result<ApiInterface> detail(@RequestParam Long id) {
        permissionChecker.checkPermission("api-interface:view");
        return apiInterfaceService.detail(id);
    }
    /**
     * add 方法。
     *
     * @param apiInterface 参数。
     * @return 返回结果。
     */

    @PostMapping("/add")
    public Result<ApiInterface> add(@RequestBody ApiInterface apiInterface) {
        permissionChecker.checkPermission("api-interface:add");
        return apiInterfaceService.add(apiInterface);
    }
    /**
     * update 方法。
     *
     * @param apiInterface 参数。
     * @return 返回结果。
     */

    @PostMapping("/update")
    public Result<ApiInterface> update(@RequestBody ApiInterface apiInterface) {
        permissionChecker.checkPermission("api-interface:edit");
        return apiInterfaceService.update(apiInterface);
    }
    /**
     * delete 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */

    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody Map<String, Long> request) {
        permissionChecker.checkPermission("api-interface:delete");
        return apiInterfaceService.delete(request.get("id"));
    }
    /**
     * importTxt 方法。
     *
     * @param file 参数。
     * @return 返回结果。
     */

    @PostMapping("/import")
    public Result<Map<String, Object>> importTxt(@RequestParam("file") MultipartFile file) {
        permissionChecker.checkPermission("api-interface:add");
        return apiInterfaceService.importTxt(file);
    }
    /**
     * referencedPaths 方法。
     *
     * @return 返回结果。
     */

    @GetMapping("/referenced-paths")
    public Result<List<String>> referencedPaths() {
        return apiInterfaceService.getReferencedInterfacePaths();
    }
}

