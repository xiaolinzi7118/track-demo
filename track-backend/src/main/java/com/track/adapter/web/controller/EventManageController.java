package com.track.adapter.web.controller;

import com.track.application.support.PermissionChecker;
import com.track.adapter.web.response.Result;
import com.track.infrastructure.dao.po.TrackConfig;
import com.track.application.service.TrackConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
/**
 * EventManageController 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@RestController
@RequestMapping("/api/event-manage")
public class EventManageController {

    @Autowired
    private TrackConfigService trackConfigService;

    @Autowired
    private PermissionChecker permissionChecker;
    /**
     * list 方法。
     *
     * @param eventType 参数。
     * @param keyword 参数。
     * @param pageNum 参数。
     * @param pageSize 参数。
     * @return 返回结果。
     */

    @GetMapping("/list")
    public Result<Page<TrackConfig>> list(
            @RequestParam(required = false) String eventType,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        permissionChecker.checkPermission("event-manage:view");
        return trackConfigService.list(eventType, keyword, pageNum, pageSize);
    }
    /**
     * all 方法。
     *
     * @return 返回结果。
     */

    @GetMapping("/all")
    public Result<List<TrackConfig>> all() {
        return trackConfigService.all();
    }
    /**
     * detail 方法。
     *
     * @param id 参数。
     * @return 返回结果。
     */

    @GetMapping("/detail")
    public Result<TrackConfig> detail(@RequestParam Long id) {
        permissionChecker.checkPermission("event-manage:view");
        return trackConfigService.detail(id);
    }
    /**
     * requirementOptions 方法。
     *
     * @param keyword 参数。
     * @return 返回结果。
     */

    @GetMapping("/requirement-options")
    public Result<List<Map<String, Object>>> requirementOptions(@RequestParam(required = false) String keyword) {
        permissionChecker.checkPermission("event-manage:view");
        return trackConfigService.requirementOptions(keyword);
    }
    /**
     * add 方法。
     *
     * @param config 参数。
     * @return 返回结果。
     */

    @PostMapping("/add")
    public Result<TrackConfig> add(@RequestBody TrackConfig config) {
        permissionChecker.checkPermission("event-manage:add");
        return trackConfigService.add(config);
    }
    /**
     * update 方法。
     *
     * @param config 参数。
     * @return 返回结果。
     */

    @PostMapping("/update")
    public Result<TrackConfig> update(@RequestBody TrackConfig config) {
        permissionChecker.checkPermission("event-manage:edit");
        return trackConfigService.update(config);
    }
    /**
     * delete 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */

    @PostMapping("/delete")
    public Result<Void> delete(@RequestBody Map<String, Long> request) {
        permissionChecker.checkPermission("event-manage:delete");
        return trackConfigService.delete(request.get("id"));
    }
    /**
     * statistics 方法。
     *
     * @return 返回结果。
     */

    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics() {
        permissionChecker.checkPermission("event-manage:view");
        return trackConfigService.statistics();
    }
}

