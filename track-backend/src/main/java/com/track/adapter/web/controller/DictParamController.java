package com.track.adapter.web.controller;

import com.track.application.support.PermissionChecker;
import com.track.adapter.web.response.Result;
import com.track.infrastructure.dao.po.DictParam;
import com.track.infrastructure.dao.po.DictParamItem;
import com.track.application.service.DictParamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
/**
 * DictParamController 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@RestController
@RequestMapping("/api/dict-param")
public class DictParamController {

    @Autowired
    private DictParamService dictParamService;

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
    public Result<Page<DictParam>> list(@RequestParam(required = false) String keyword,
                                        @RequestParam(defaultValue = "1") Integer pageNum,
                                        @RequestParam(defaultValue = "10") Integer pageSize) {
        permissionChecker.checkAnyRole("developer");
        return dictParamService.list(keyword, pageNum, pageSize);
    }
    /**
     * detail 方法。
     *
     * @param id 参数。
     * @return 返回结果。
     */

    @GetMapping("/detail")
    public Result<DictParam> detail(@RequestParam Long id) {
        permissionChecker.checkAnyRole("developer");
        return dictParamService.detail(id);
    }
    /**
     * add 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */

    @PostMapping("/add")
    public Result<DictParam> add(@RequestBody DictParam request) {
        permissionChecker.checkAnyRole("developer");
        return dictParamService.add(request);
    }
    /**
     * update 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */

    @PostMapping("/update")
    public Result<DictParam> update(@RequestBody DictParam request) {
        permissionChecker.checkAnyRole("developer");
        return dictParamService.update(request);
    }
    /**
     * delete 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */

    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody Map<String, Long> request) {
        permissionChecker.checkAnyRole("developer");
        return dictParamService.delete(request.get("id"));
    }
    /**
     * idsList 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */

    @PostMapping("/ids-list")
    public Result<List<DictParam>> idsList(@RequestBody Map<String, List<String>> request) {
        List<String> paramIds = request == null ? new ArrayList<>() : request.get("paramIds");
        return dictParamService.idsList(paramIds);
    }
    /**
     * deptOptions 方法。
     *
     * @return 返回结果。
     */

    @GetMapping("/dept-options")
    public Result<List<DictParamItem>> deptOptions() {
        permissionChecker.checkPermission("system-user:view");
        return dictParamService.deptOptions();
    }
}

