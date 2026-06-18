package com.track.adapter.web.controller;

import com.track.application.support.PermissionChecker;
import com.track.adapter.web.response.Result;
import com.track.infrastructure.dao.po.TrackData;
import com.track.application.service.TrackDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
/**
 * TrackDataController 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@RestController
@RequestMapping("/api/track-data")
public class TrackDataController {

    @Autowired
    private TrackDataService trackDataService;

    @Autowired
    private PermissionChecker permissionChecker;
    /**
     * report 方法。
     *
     * @param data 参数。
     * @return 返回结果。
     */

    @PostMapping("/report")
    public Result<Void> report(@RequestBody TrackData data) {
        return trackDataService.report(data);
    }
    /**
     * batchReport 方法。
     *
     * @param dataList 参数。
     * @return 返回结果。
     */

    @PostMapping("/batch-report")
    public Result<Void> batchReport(@RequestBody List<TrackData> dataList) {
        return trackDataService.batchReport(dataList);
    }
    /**
     * list 方法。
     *
     * @param eventCode 参数。
     * @param eventType 参数。
     * @param userId 参数。
     * @param pageNum 参数。
     * @param pageSize 参数。
     * @return 返回结果。
     */

    @GetMapping("/list")
    public Result<Page<TrackData>> list(
            @RequestParam(required = false) String eventCode,
            @RequestParam(required = false) String eventType,
            @RequestParam(required = false) String userId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        permissionChecker.checkPermission("track-data:view");
        return trackDataService.list(eventCode, eventType, userId, pageNum, pageSize);
    }
    /**
     * detail 方法。
     *
     * @param id 参数。
     * @return 返回结果。
     */

    @GetMapping("/detail")
    public Result<TrackData> detail(@RequestParam Long id) {
        permissionChecker.checkPermission("track-data:view");
        return trackDataService.detail(id);
    }
    /**
     * statistics 方法。
     *
     * @return 返回结果。
     */

    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics() {
        permissionChecker.checkPermission("track-data:view");
        return trackDataService.statistics();
    }
    /**
     * getTrendData 方法。
     *
     * @return 返回结果。
     */

    @GetMapping("/trend")
    public Result<List<Map<String, Object>>> getTrendData() {
        permissionChecker.checkPermission("track-data:view");
        return trackDataService.getTrendData();
    }
}

