package com.track.adapter.web.controller;

import com.track.application.support.PermissionChecker;
import com.track.adapter.web.response.Result;
import com.track.adapter.web.request.RequirementCreateRequest;
import com.track.adapter.web.request.RequirementResubmitRequest;
import com.track.adapter.web.request.RequirementStatusChangeRequest;
import com.track.infrastructure.dao.po.TrackRequirement;
import com.track.application.service.RequirementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
/**
 * RequirementController 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@RestController
@RequestMapping("/api/requirement")
public class RequirementController {

    @Autowired
    private RequirementService requirementService;

    @Autowired
    private PermissionChecker permissionChecker;
    /**
     * list 方法。
     *
     * @param title 参数。
     * @param statusList 参数。
     * @param priority 参数。
     * @param proposerName 参数。
     * @param businessLineCode 参数。
     * @param department 参数。
     * @param sortField 参数。
     * @param sortOrder 参数。
     * @param pageNum 参数。
     * @param pageSize 参数。
     * @return 返回结果。
     */

    @GetMapping("/list")
    public Result<Page<TrackRequirement>> list(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String statusList,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String proposerName,
            @RequestParam(required = false) String businessLineCode,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String sortField,
            @RequestParam(required = false) String sortOrder,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        permissionChecker.checkPermission("requirement-manage:view");
        return requirementService.list(title, statusList, priority, proposerName, businessLineCode, department,
                sortField, sortOrder, pageNum, pageSize);
    }
    /**
     * dashboardStatistics 方法。
     *
     * @return 返回结果。
     */

    @GetMapping("/dashboard-statistics")
    public Result<Map<String, Object>> dashboardStatistics() {
        permissionChecker.checkPermission("requirement-manage:view");
        return requirementService.dashboardStatistics();
    }
    /**
     * dashboardTrend 方法。
     *
     * @param days 参数。
     * @return 返回结果。
     */

    @GetMapping("/dashboard-trend")
    public Result<List<Map<String, Object>>> dashboardTrend(@RequestParam(defaultValue = "7") Integer days) {
        permissionChecker.checkPermission("requirement-manage:view");
        return requirementService.dashboardTrend(days);
    }
    /**
     * detail 方法。
     *
     * @param requirementId 参数。
     * @return 返回结果。
     */

    @GetMapping("/detail")
    public Result<TrackRequirement> detail(@RequestParam String requirementId) {
        permissionChecker.checkPermission("requirement-manage:view");
        return requirementService.detail(requirementId);
    }
    /**
     * add 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */

    @PostMapping("/add")
    public Result<TrackRequirement> add(@RequestBody RequirementCreateRequest request) {
        permissionChecker.checkPermission("requirement-manage:add");
        return requirementService.add(request);
    }
    /**
     * changeStatus 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */

    @PostMapping("/status-change")
    public Result<TrackRequirement> changeStatus(@RequestBody RequirementStatusChangeRequest request) {
        permissionChecker.checkPermission("requirement-manage:status");
        return requirementService.changeStatus(request);
    }
    /**
     * resubmit 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */

    @PostMapping("/resubmit")
    public Result<TrackRequirement> resubmit(@RequestBody RequirementResubmitRequest request) {
        permissionChecker.checkPermission("requirement-manage:resubmit");
        return requirementService.resubmit(request);
    }
}

