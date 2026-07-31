package com.track.application.service;

import com.track.application.support.PermissionChecker;
import com.track.adapter.web.response.Result;
import com.track.adapter.web.request.RequirementCreateRequest;
import com.track.adapter.web.request.RequirementResubmitRequest;
import com.track.adapter.web.request.RequirementStatusChangeRequest;
import com.track.domain.service.DataPermissionService;
import com.track.infrastructure.dao.po.DictParamItem;
import com.track.infrastructure.dao.po.DictIdSequence;
import com.track.infrastructure.dao.po.TrackLog;
import com.track.infrastructure.dao.po.TrackRequirement;
import com.track.infrastructure.dao.po.TrackRequirementAction;
import com.track.infrastructure.dao.po.User;
import com.track.infrastructure.dao.repository.DictIdSequenceRepository;
import com.track.infrastructure.dao.repository.DictParamItemRepository;
import com.track.infrastructure.dao.repository.TrackLogRepository;
import com.track.infrastructure.dao.repository.TrackFileAssetRepository;
import com.track.infrastructure.dao.repository.TrackRequirementRepository;
import com.track.infrastructure.dao.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.criteria.Expression;
import javax.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
/**
 * RequirementService 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Service
public class RequirementService {
    private static final String STATUS_PENDING_REVIEW = "PENDING_REVIEW";
    private static final String STATUS_SCHEDULING = "SCHEDULING";
    private static final String STATUS_DEVELOPING = "DEVELOPING";
    private static final String STATUS_TESTING = "TESTING";
    private static final String STATUS_ONLINE = "ONLINE";
    private static final String STATUS_OFFLINE = "OFFLINE";
    private static final String STATUS_REJECTED = "REJECTED";

    private static final String LOG_TYPE_REQUIREMENT_MANAGE = "requirement_manage";
    private static final String LOG_ACTION_CREATE = "CREATE";
    private static final String LOG_ACTION_STATUS_CHANGE = "STATUS_CHANGE";
    private static final String LOG_ACTION_EDIT_RESUBMIT = "EDIT_RESUBMIT";

    private static final String ACTION_TYPE_CHANGE_STATUS = "CHANGE_STATUS";
    private static final String ACTION_TYPE_EDIT = "EDIT";
    private static final String REQUIREMENT_ID_SEQUENCE_PREFIX = "REQ";
    private static final DateTimeFormatter REQUIREMENT_ID_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    private static final String BUSINESS_LINE_PARAM_ID = "DICT2026042200000001";
    private static final String DEV_DEPT_EXTRA_ATTR = "\u5f00\u53d1";

    private static final Set<String> VALID_PRIORITIES = new HashSet<>(Arrays.asList("P0", "P1", "P2"));
    private static final Set<String> VALID_SORT_FIELDS = new HashSet<>(Arrays.asList("priority", "createTime", "updateTime"));
    private static final Set<String> WAIT_DEVELOP_STATUSES = new HashSet<>(Arrays.asList(
            STATUS_PENDING_REVIEW, STATUS_SCHEDULING
    ));
    private static final Set<String> ALERT_EXCLUDED_STATUSES = new HashSet<>(Arrays.asList(
            STATUS_REJECTED, STATUS_OFFLINE
    ));

    private static final Map<String, String> STATUS_NAME_MAP = new LinkedHashMap<>();

    static {
        STATUS_NAME_MAP.put(STATUS_PENDING_REVIEW, "\u5f85\u5ba1\u6838");
        STATUS_NAME_MAP.put(STATUS_SCHEDULING, "\u6392\u671f\u4e2d");
        STATUS_NAME_MAP.put(STATUS_DEVELOPING, "\u5f00\u53d1\u4e2d");
        STATUS_NAME_MAP.put(STATUS_TESTING, "\u6d4b\u8bd5\u4e2d");
        STATUS_NAME_MAP.put(STATUS_ONLINE, "\u5df2\u4e0a\u7ebf");
        STATUS_NAME_MAP.put(STATUS_OFFLINE, "\u5df2\u4e0b\u7ebf");
        STATUS_NAME_MAP.put(STATUS_REJECTED, "\u5ba1\u6838\u4e0d\u901a\u8fc7");
    }

    @Autowired
    private TrackRequirementRepository trackRequirementRepository;

    @Autowired
    private DictIdSequenceRepository dictIdSequenceRepository;

    @Autowired
    private TrackLogRepository trackLogRepository;

    @Autowired
    private DictParamItemRepository dictParamItemRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TrackFileAssetRepository trackFileAssetRepository;

    @Autowired
    private PermissionChecker permissionChecker;

    @Autowired
    private DataPermissionService dataPermissionService;
    /**
     * list 方法。
     *
     * @param title 参数。
     * @param statusListText 参数。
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

    public Result<Page<TrackRequirement>> list(String title,
                                               String statusListText,
                                               String priority,
                                               String proposerName,
                                               String businessLineCode,
                                               String department,
                                               String sortField,
                                               String sortOrder,
                                               Integer pageNum,
                                               Integer pageSize) {
        int safePageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int safePageSize = pageSize == null || pageSize < 1 ? 10 : pageSize;

        String normalizedPriority = normalize(priority);
        if (normalizedPriority != null) {
            normalizedPriority = normalizedPriority.toUpperCase();
            if (!VALID_PRIORITIES.contains(normalizedPriority)) {
                return Result.error("Priority is invalid");
            }
        }

        final String finalPriority = normalizedPriority;
        final String finalTitle = normalize(title);
        final String finalProposerName = normalize(proposerName);
        final String finalBusinessLineCode = normalize(businessLineCode);
        final String finalDepartment = normalize(department);
        final String finalSortField = normalizeSortField(sortField);
        final boolean asc = "asc".equalsIgnoreCase(normalize(sortOrder));
        final List<String> statusList = parseStatusList(statusListText);
        Pageable pageable = PageRequest.of(safePageNum - 1, safePageSize);

        User currentUser = getCurrentUser();
        Long currentUserId = currentUser == null ? permissionChecker.getCurrentUserId() : currentUser.getId();
        Long currentUserPrimaryDeptId = currentUser == null ? null : currentUser.getPrimaryDeptId();
        DataPermissionService.DataScope scope = currentScope();
        boolean admin = isAdmin();
        boolean developer = !scope.isAllData() && !admin && isDeveloper();
        Set<Long> visibleProposerIds = resolveVisibleProposerIds(scope);

        Page<TrackRequirement> page = trackRequirementRepository.findAll((root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (!appendVisibilityPredicates(predicates, root, cb, scope, visibleProposerIds, developer, currentUserPrimaryDeptId)) {
                return cb.disjunction();
            }
            if (finalTitle != null) {
                predicates.add(cb.like(root.get("title"), "%" + finalTitle + "%"));
            }
            if (!statusList.isEmpty()) {
                predicates.add(root.get("status").in(statusList));
            }
            if (finalPriority != null) {
                predicates.add(cb.equal(root.get("priority"), finalPriority));
            }
            if (finalProposerName != null) {
                predicates.add(cb.like(root.get("proposerName"), "%" + finalProposerName + "%"));
            }
            if (finalBusinessLineCode != null) {
                predicates.add(cb.equal(root.get("businessLineCode"), finalBusinessLineCode));
            }
            if (finalDepartment != null) {
                predicates.add(cb.like(root.get("department"), "%" + finalDepartment + "%"));
            }

            if (!Long.class.equals(query.getResultType()) && !long.class.equals(query.getResultType())) {
                applySort(root, query, cb, finalSortField, asc);
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        }, pageable);

        for (TrackRequirement requirement : page.getContent()) {
            requirement.setAvailableActions(buildAvailableActions(
                    requirement, currentUserId, currentUserPrimaryDeptId, admin, developer
            ));
        }
        return Result.success(page);
    }
    /**
     * detail 方法。
     *
     * @param requirementId 参数。
     * @return 返回结果。
     */

    public Result<TrackRequirement> detail(String requirementId) {
        String rid = normalize(requirementId);
        if (rid == null) {
            return Result.error("Requirement id is required");
        }

        TrackRequirement requirement = trackRequirementRepository.findByRequirementId(rid);
        if (requirement == null) {
            return Result.error("Requirement does not exist");
        }

        User currentUser = getCurrentUser();
        Long currentUserId = currentUser == null ? permissionChecker.getCurrentUserId() : currentUser.getId();
        Long currentUserPrimaryDeptId = currentUser == null ? null : currentUser.getPrimaryDeptId();
        DataPermissionService.DataScope scope = currentScope();
        boolean admin = isAdmin();
        boolean developer = !scope.isAllData() && !admin && isDeveloper();
        Set<Long> visibleProposerIds = resolveVisibleProposerIds(scope);
        if (!canViewRequirement(requirement, scope, visibleProposerIds, developer, currentUserPrimaryDeptId)) {
            return Result.error("No permission to access this requirement");
        }
        requirement.setAvailableActions(buildAvailableActions(
                requirement, currentUserId, currentUserPrimaryDeptId, admin, developer
        ));
        requirement.setLogs(trackLogRepository.findByLogTypeAndRequirementIdOrderByOperateTimeDesc(
                LOG_TYPE_REQUIREMENT_MANAGE, requirement.getRequirementId()));
        return Result.success(requirement);
    }
    /**
     * add 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */

    @Transactional
    public Result<TrackRequirement> add(RequirementCreateRequest request) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return Result.error(401, "User not found");
        }

        ValidationContext validation = validateAndResolveRequest(
                request.getTitle(),
                request.getBusinessLineCode(),
                request.getPriority(),
                request.getExpectedOnlineDate() == null ? null : request.getExpectedOnlineDate().toString(),
                request.getDevTeamCode(),
                request.getDescription(),
                request.getScreenshotFileId()
        );
        if (validation.getErrorMessage() != null) {
            return Result.error(validation.getErrorMessage());
        }

        LocalDateTime now = LocalDateTime.now();
        TrackRequirement requirement = new TrackRequirement();
        requirement.setRequirementId(generateRequirementId(now));
        requirement.setTitle(validation.getTitle());
        requirement.setStatus(STATUS_PENDING_REVIEW);
        requirement.setPriority(validation.getPriority());
        requirement.setBusinessLineCode(validation.getBusinessLineCode());
        requirement.setBusinessLineName(validation.getBusinessLineName());
        requirement.setDevTeamCode(validation.getDevTeamCode());
        requirement.setDevTeamName(validation.getDevTeamName());
        requirement.setDevTeamDeptId(validation.getDevTeamDeptId());
        requirement.setExpectedOnlineDate(validation.getExpectedOnlineDate());
        requirement.setDescription(validation.getDescription());
        requirement.setScreenshotFileId(validation.getScreenshotFileId());
        requirement.setProposerId(currentUser.getId());
        requirement.setProposerName(resolveUserDisplayName(currentUser));
        requirement.setDepartment(resolveDepartmentName(currentUser));
        requirement.setCreateTime(now);
        requirement.setUpdateTime(now);

        trackRequirementRepository.save(requirement);
        writeLog(requirement.getRequirementId(), LOG_ACTION_CREATE, null, STATUS_PENDING_REVIEW, "Create requirement", currentUser, now);
        return Result.success(requirement);
    }
    /**
     * changeStatus 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */

    public Result<TrackRequirement> changeStatus(RequirementStatusChangeRequest request) {
        String requirementId = normalize(request.getRequirementId());
        String targetStatus = normalize(request.getTargetStatus());
        String opinion = normalize(request.getOpinion());

        if (requirementId == null || targetStatus == null) {
            return Result.error("Requirement id and targetStatus are required");
        }
        if (!STATUS_NAME_MAP.containsKey(targetStatus)) {
            return Result.error("Target status is invalid");
        }

        TrackRequirement requirement = trackRequirementRepository.findByRequirementId(requirementId);
        if (requirement == null) {
            return Result.error("Requirement does not exist");
        }

        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return Result.error(401, "User not found");
        }

        Long currentUserId = currentUser.getId();
        Long currentUserPrimaryDeptId = currentUser.getPrimaryDeptId();
        boolean admin = isAdmin();
        boolean developer = !admin && isDeveloper();
        DataPermissionService.DataScope scope = currentScope();
        boolean scopedDeveloper = !scope.isAllData() && developer;
        Set<Long> visibleProposerIds = resolveVisibleProposerIds(scope);
        if (!canViewRequirement(requirement, scope, visibleProposerIds, scopedDeveloper, currentUserPrimaryDeptId)) {
            return Result.error("No permission to access this requirement");
        }

        List<TrackRequirementAction> availableActions = buildAvailableActions(
                requirement, currentUserId, currentUserPrimaryDeptId, admin, developer
        );
        boolean allowed = availableActions.stream()
                .filter(action -> ACTION_TYPE_CHANGE_STATUS.equals(action.getActionType()))
                .anyMatch(action -> targetStatus.equals(action.getTargetStatus()));
        if (!allowed) {
            return Result.error("No permission for this status transition");
        }

        if (STATUS_REJECTED.equals(targetStatus) && opinion == null) {
            return Result.error("Reject reason is required");
        }

        String fromStatus = requirement.getStatus();
        LocalDateTime now = LocalDateTime.now();
        requirement.setStatus(targetStatus);
        requirement.setUpdateTime(now);
        trackRequirementRepository.save(requirement);

        writeLog(requirement.getRequirementId(), LOG_ACTION_STATUS_CHANGE, fromStatus, targetStatus, opinion, currentUser, now);

        requirement.setAvailableActions(buildAvailableActions(
                requirement, currentUserId, currentUserPrimaryDeptId, admin, developer
        ));
        return Result.success(requirement);
    }
    /**
     * resubmit 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */

    public Result<TrackRequirement> resubmit(RequirementResubmitRequest request) {
        String requirementId = normalize(request.getRequirementId());
        if (requirementId == null) {
            return Result.error("Requirement id is required");
        }

        TrackRequirement requirement = trackRequirementRepository.findByRequirementId(requirementId);
        if (requirement == null) {
            return Result.error("Requirement does not exist");
        }
        if (!STATUS_REJECTED.equals(requirement.getStatus())) {
            return Result.error("Only rejected requirement can be resubmitted");
        }

        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return Result.error(401, "User not found");
        }
        DataPermissionService.DataScope scope = currentScope();
        boolean admin = isAdmin();
        boolean developer = !scope.isAllData() && !admin && isDeveloper();
        Set<Long> visibleProposerIds = resolveVisibleProposerIds(scope);
        if (!canViewRequirement(requirement, scope, visibleProposerIds, developer, currentUser.getPrimaryDeptId())) {
            return Result.error("No permission to access this requirement");
        }
        if (!admin && !Objects.equals(requirement.getProposerId(), currentUser.getId())) {
            return Result.error("Only admin or proposer can resubmit");
        }

        ValidationContext validation = validateAndResolveRequest(
                request.getTitle(),
                request.getBusinessLineCode(),
                request.getPriority(),
                request.getExpectedOnlineDate() == null ? null : request.getExpectedOnlineDate().toString(),
                request.getDevTeamCode(),
                request.getDescription(),
                request.getScreenshotFileId()
        );
        if (validation.getErrorMessage() != null) {
            return Result.error(validation.getErrorMessage());
        }

        boolean changed = isResubmitChanged(requirement, validation);
        if (!changed) {
            return Result.error("At least one field must be changed");
        }

        LocalDateTime now = LocalDateTime.now();
        requirement.setTitle(validation.getTitle());
        requirement.setPriority(validation.getPriority());
        requirement.setBusinessLineCode(validation.getBusinessLineCode());
        requirement.setBusinessLineName(validation.getBusinessLineName());
        requirement.setDevTeamCode(validation.getDevTeamCode());
        requirement.setDevTeamName(validation.getDevTeamName());
        requirement.setDevTeamDeptId(validation.getDevTeamDeptId());
        requirement.setExpectedOnlineDate(validation.getExpectedOnlineDate());
        requirement.setDescription(validation.getDescription());
        requirement.setScreenshotFileId(validation.getScreenshotFileId());
        requirement.setStatus(STATUS_PENDING_REVIEW);
        requirement.setUpdateTime(now);
        trackRequirementRepository.save(requirement);

        writeLog(requirement.getRequirementId(), LOG_ACTION_EDIT_RESUBMIT, STATUS_REJECTED, STATUS_PENDING_REVIEW, "Edit and resubmit", currentUser, now);

        developer = !scope.isAllData() && !admin && isDeveloper();
        requirement.setAvailableActions(buildAvailableActions(
                requirement, currentUser.getId(), currentUser.getPrimaryDeptId(), admin, developer
        ));
        return Result.success(requirement);
    }
    /**
     * dashboardStatistics 方法。
     *
     * @return 返回结果。
     */

    public Result<Map<String, Object>> dashboardStatistics() {
        User currentUser = getCurrentUser();
        Long currentUserPrimaryDeptId = currentUser == null ? null : currentUser.getPrimaryDeptId();
        DataPermissionService.DataScope scope = currentScope();
        boolean admin = isAdmin();
        boolean developer = !scope.isAllData() && !admin && isDeveloper();
        Set<Long> visibleProposerIds = resolveVisibleProposerIds(scope);
        List<TrackRequirement> visibleRequirements = findVisibleRequirements(
                scope, visibleProposerIds, developer, currentUserPrimaryDeptId
        );
        Set<String> visibleRequirementIds = visibleRequirements.stream()
                .map(TrackRequirement::getRequirementId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        LocalDate today = LocalDate.now();

        LocalDate weekStart = today.minusDays(today.getDayOfWeek().getValue() - 1L);
        LocalDateTime weekStartTime = weekStart.atStartOfDay();
        LocalDateTime weekEndTime = weekStart.plusDays(7).atStartOfDay();
        long weekSubmitCount = visibleRequirements.stream()
                .filter(item -> item.getCreateTime() != null)
                .filter(item -> !item.getCreateTime().isBefore(weekStartTime))
                .filter(item -> item.getCreateTime().isBefore(weekEndTime))
                .count();

        long waitDevelopCount = visibleRequirements.stream()
                .filter(item -> WAIT_DEVELOP_STATUSES.contains(item.getStatus()))
                .count();

        LocalDate monthStart = today.withDayOfMonth(1);
        LocalDateTime monthStartTime = monthStart.atStartOfDay();
        LocalDateTime nextMonthStartTime = monthStart.plusMonths(1).atStartOfDay();
        List<TrackLog> monthOnlineLogs = trackLogRepository
                .findByLogTypeAndToStatusAndOperateTimeGreaterThanEqualAndOperateTimeLessThan(
                        LOG_TYPE_REQUIREMENT_MANAGE, STATUS_ONLINE, monthStartTime, nextMonthStartTime
                );
        long monthOnlineCount = monthOnlineLogs.stream()
                .map(TrackLog::getRequirementId)
                .filter(visibleRequirementIds::contains)
                .filter(Objects::nonNull)
                .distinct()
                .count();

        LocalDate alertDeadline = today.plusDays(3);
        long alertCount = visibleRequirements.stream()
                .filter(item -> !ALERT_EXCLUDED_STATUSES.contains(item.getStatus()))
                .filter(item -> !STATUS_ONLINE.equals(item.getStatus()))
                .filter(item -> item.getExpectedOnlineDate() != null)
                .filter(item -> !item.getExpectedOnlineDate().isAfter(alertDeadline))
                .count();

        Map<String, Object> result = new HashMap<>();
        result.put("weekSubmitCount", weekSubmitCount);
        result.put("waitDevelopCount", waitDevelopCount);
        result.put("monthOnlineCount", monthOnlineCount);
        result.put("alertCount", alertCount);
        return Result.success(result);
    }
    /**
     * dashboardTrend 方法。
     *
     * @param days 参数。
     * @return 返回结果。
     */

    public Result<List<Map<String, Object>>> dashboardTrend(Integer days) {
        User currentUser = getCurrentUser();
        Long currentUserPrimaryDeptId = currentUser == null ? null : currentUser.getPrimaryDeptId();
        DataPermissionService.DataScope scope = currentScope();
        boolean admin = isAdmin();
        boolean developer = !scope.isAllData() && !admin && isDeveloper();
        Set<Long> visibleProposerIds = resolveVisibleProposerIds(scope);
        List<TrackRequirement> visibleRequirements = findVisibleRequirements(
                scope, visibleProposerIds, developer, currentUserPrimaryDeptId
        );
        Set<String> visibleRequirementIds = visibleRequirements.stream()
                .map(TrackRequirement::getRequirementId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        int rangeDays = (days != null && days == 30) ? 30 : 7;
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(rangeDays - 1L);

        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime = endDate.plusDays(1).atStartOfDay();

        Map<String, Map<String, Object>> trendMap = new LinkedHashMap<>();
        for (int i = 0; i < rangeDays; i++) {
            LocalDate date = startDate.plusDays(i);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("date", date.toString());
            item.put("newCount", 0L);
            item.put("onlineCount", 0L);
            trendMap.put(date.toString(), item);
        }

        List<TrackRequirement> newRequirements = visibleRequirements.stream()
                .filter(item -> item.getCreateTime() != null)
                .filter(item -> !item.getCreateTime().isBefore(startTime))
                .filter(item -> item.getCreateTime().isBefore(endTime))
                .collect(Collectors.toList());
        for (TrackRequirement requirement : newRequirements) {
            if (requirement.getCreateTime() == null) {
                continue;
            }
            String dateKey = requirement.getCreateTime().toLocalDate().toString();
            Map<String, Object> item = trendMap.get(dateKey);
            if (item != null) {
                long count = ((Number) item.get("newCount")).longValue() + 1L;
                item.put("newCount", count);
            }
        }

        List<TrackLog> onlineLogs = trackLogRepository.findByLogTypeAndToStatusAndOperateTimeGreaterThanEqualAndOperateTimeLessThan(
                LOG_TYPE_REQUIREMENT_MANAGE, STATUS_ONLINE, startTime, endTime
        );
        for (TrackLog log : onlineLogs) {
            if (log.getOperateTime() == null) {
                continue;
            }
            if (!visibleRequirementIds.contains(log.getRequirementId())) {
                continue;
            }
            String dateKey = log.getOperateTime().toLocalDate().toString();
            Map<String, Object> item = trendMap.get(dateKey);
            if (item != null) {
                long count = ((Number) item.get("onlineCount")).longValue() + 1L;
                item.put("onlineCount", count);
            }
        }

        return Result.success(new ArrayList<>(trendMap.values()));
    }

    private void applySort(javax.persistence.criteria.Root<TrackRequirement> root,
                           javax.persistence.criteria.CriteriaQuery<?> query,
                           javax.persistence.criteria.CriteriaBuilder cb,
                           String sortField,
                           boolean asc) {
        if ("priority".equals(sortField)) {
            Expression<Integer> priorityOrder = cb.<Integer>selectCase()
                    .when(cb.equal(root.get("priority"), "P0"), 0)
                    .when(cb.equal(root.get("priority"), "P1"), 1)
                    .when(cb.equal(root.get("priority"), "P2"), 2)
                    .otherwise(9);
            if (asc) {
                query.orderBy(cb.asc(priorityOrder), cb.desc(root.get("createTime")));
            } else {
                query.orderBy(cb.desc(priorityOrder), cb.desc(root.get("createTime")));
            }
            return;
        }

        String dbField = "createTime";
        if ("updateTime".equals(sortField)) {
            dbField = "updateTime";
        }

        if (asc) {
            query.orderBy(cb.asc(root.get(dbField)));
        } else {
            query.orderBy(cb.desc(root.get(dbField)));
        }
    }

    private List<String> parseStatusList(String statusListText) {
        String value = normalize(statusListText);
        if (value == null) {
            return new ArrayList<>();
        }
        return Arrays.stream(value.split(","))
                .map(this::normalize)
                .filter(Objects::nonNull)
                .filter(STATUS_NAME_MAP::containsKey)
                .distinct()
                .collect(Collectors.toList());
    }

    private String normalizeSortField(String sortField) {
        String value = normalize(sortField);
        if (value == null || !VALID_SORT_FIELDS.contains(value)) {
            return "createTime";
        }
        return value;
    }

    private List<TrackRequirementAction> buildAvailableActions(TrackRequirement requirement,
                                                               Long currentUserId,
                                                               Long currentUserPrimaryDeptId,
                                                               boolean admin,
                                                               boolean developer) {
        List<TrackRequirementAction> actions = new ArrayList<>();
        String status = requirement.getStatus();

        if (STATUS_REJECTED.equals(status) && (admin || Objects.equals(requirement.getProposerId(), currentUserId))) {
            TrackRequirementAction action = new TrackRequirementAction();
            action.setActionType(ACTION_TYPE_EDIT);
            action.setNeedOpinion(false);
            actions.add(action);
            return actions;
        }

        if (admin) {
            appendAdminStatusActions(status, actions);
            return actions;
        }
        if (developer && Objects.equals(currentUserPrimaryDeptId, requirement.getDevTeamDeptId())) {
            appendDeveloperStatusActions(status, actions);
        }
        return actions;
    }

    private void appendAdminStatusActions(String status, List<TrackRequirementAction> actions) {
        if (STATUS_PENDING_REVIEW.equals(status)) {
            addStatusAction(actions, STATUS_SCHEDULING, false);
            addStatusAction(actions, STATUS_REJECTED, true);
            return;
        }
        if (STATUS_SCHEDULING.equals(status)) {
            addStatusAction(actions, STATUS_PENDING_REVIEW, false);
            addStatusAction(actions, STATUS_DEVELOPING, false);
            return;
        }
        if (STATUS_DEVELOPING.equals(status)) {
            addStatusAction(actions, STATUS_TESTING, false);
            addStatusAction(actions, STATUS_SCHEDULING, false);
            return;
        }
        if (STATUS_TESTING.equals(status)) {
            addStatusAction(actions, STATUS_ONLINE, false);
            addStatusAction(actions, STATUS_DEVELOPING, false);
            return;
        }
        if (STATUS_ONLINE.equals(status)) {
            addStatusAction(actions, STATUS_OFFLINE, false);
            addStatusAction(actions, STATUS_TESTING, false);
            return;
        }
        if (STATUS_OFFLINE.equals(status)) {
            addStatusAction(actions, STATUS_ONLINE, false);
        }
    }

    private void appendDeveloperStatusActions(String status, List<TrackRequirementAction> actions) {
        if (STATUS_SCHEDULING.equals(status)) {
            addStatusAction(actions, STATUS_DEVELOPING, false);
            return;
        }
        if (STATUS_DEVELOPING.equals(status)) {
            addStatusAction(actions, STATUS_TESTING, false);
            addStatusAction(actions, STATUS_SCHEDULING, false);
            return;
        }
        if (STATUS_TESTING.equals(status)) {
            addStatusAction(actions, STATUS_ONLINE, false);
            addStatusAction(actions, STATUS_DEVELOPING, false);
            return;
        }
        if (STATUS_ONLINE.equals(status)) {
            addStatusAction(actions, STATUS_TESTING, false);
        }
    }

    private void addStatusAction(List<TrackRequirementAction> actions, String targetStatus, boolean needOpinion) {
        TrackRequirementAction action = new TrackRequirementAction();
        action.setActionType(ACTION_TYPE_CHANGE_STATUS);
        action.setTargetStatus(targetStatus);
        action.setNeedOpinion(needOpinion);
        actions.add(action);
    }

    private ValidationContext validateAndResolveRequest(String title,
                                                        String businessLineCode,
                                                        String priority,
                                                        String expectedOnlineDateText,
                                                        String devTeamCode,
                                                        String description,
                                                        String screenshotFileId) {
        ValidationContext context = new ValidationContext();
        context.setTitle(normalize(title));
        context.setBusinessLineCode(normalize(businessLineCode));
        context.setPriority(normalize(priority));
        context.setDevTeamCode(normalize(devTeamCode));
        context.setDescription(normalizeNullable(description));
        context.setScreenshotFileId(normalizeNullable(screenshotFileId));

        if (context.getTitle() == null) {
            context.setErrorMessage("Title is required");
            return context;
        }
        if (context.getTitle().length() > 200) {
            context.setErrorMessage("Title length cannot exceed 200");
            return context;
        }
        if (context.getBusinessLineCode() == null) {
            context.setErrorMessage("Business line is required");
            return context;
        }
        if (context.getPriority() == null) {
            context.setErrorMessage("Priority is required");
            return context;
        }
        context.setPriority(context.getPriority().toUpperCase());
        if (!VALID_PRIORITIES.contains(context.getPriority())) {
            context.setErrorMessage("Priority is invalid");
            return context;
        }
        if (context.getDevTeamCode() == null) {
            context.setErrorMessage("Dev team is required");
            return context;
        }
        if (expectedOnlineDateText == null) {
            context.setErrorMessage("Expected online date is required");
            return context;
        }
        try {
            context.setExpectedOnlineDate(java.time.LocalDate.parse(expectedOnlineDateText));
        } catch (Exception e) {
            context.setErrorMessage("Expected online date is invalid");
            return context;
        }

        Map<String, DictParamItem> businessMap = loadActiveDictItemMap(BUSINESS_LINE_PARAM_ID);
        DictParamItem businessItem = businessMap.get(context.getBusinessLineCode());
        if (businessItem == null) {
            context.setErrorMessage("Business line is invalid");
            return context;
        }
        context.setBusinessLineName(businessItem.getItemName());

        Map<String, DictParamItem> devTeamMap = loadActiveDevTeamDeptMap();
        DictParamItem devTeamItem = devTeamMap.get(context.getDevTeamCode());
        if (devTeamItem == null) {
            context.setErrorMessage("Dev team is invalid");
            return context;
        }
        context.setDevTeamName(devTeamItem.getItemName());
        context.setDevTeamDeptId(devTeamItem.getId());

        if (context.getScreenshotFileId() != null
                && !trackFileAssetRepository.existsByFileId(context.getScreenshotFileId())) {
            context.setErrorMessage("Screenshot file does not exist");
            return context;
        }
        return context;
    }

    private Map<String, DictParamItem> loadActiveDictItemMap(String paramId) {
        List<DictParamItem> items = dictParamItemRepository.findByParamIdAndStatusOrderByIdAsc(paramId, 0);
        Map<String, DictParamItem> map = new LinkedHashMap<>();
        for (DictParamItem item : items) {
            if (item.getItemCode() != null) {
                map.put(item.getItemCode(), item);
            }
        }
        return map;
    }

    private Map<String, DictParamItem> loadActiveDevTeamDeptMap() {
        List<DictParamItem> items = dictParamItemRepository.findByParamIdAndStatusAndExtraAttrOrderByIdAsc(
                DataPermissionService.DEPT_PARAM_ID, 0, DEV_DEPT_EXTRA_ATTR
        );
        Map<String, DictParamItem> map = new LinkedHashMap<>();
        for (DictParamItem item : items) {
            if (item.getItemCode() != null) {
                map.put(item.getItemCode(), item);
            }
        }
        return map;
    }

    private boolean isResubmitChanged(TrackRequirement requirement, ValidationContext validation) {
        return !Objects.equals(requirement.getTitle(), validation.getTitle())
                || !Objects.equals(requirement.getBusinessLineCode(), validation.getBusinessLineCode())
                || !Objects.equals(requirement.getPriority(), validation.getPriority())
                || !Objects.equals(requirement.getExpectedOnlineDate(), validation.getExpectedOnlineDate())
                || !Objects.equals(requirement.getDevTeamCode(), validation.getDevTeamCode())
                || !Objects.equals(requirement.getDevTeamDeptId(), validation.getDevTeamDeptId())
                || !Objects.equals(normalizeNullable(requirement.getDescription()), validation.getDescription())
                || !Objects.equals(normalizeNullable(requirement.getScreenshotFileId()), validation.getScreenshotFileId());
    }

    private void writeLog(String requirementId,
                          String actionType,
                          String fromStatus,
                          String toStatus,
                          String opinion,
                          User operator,
                          LocalDateTime operateTime) {
        TrackLog log = new TrackLog();
        log.setLogType(LOG_TYPE_REQUIREMENT_MANAGE);
        log.setRequirementId(requirementId);
        log.setActionType(actionType);
        log.setFromStatus(fromStatus);
        log.setToStatus(toStatus);
        log.setOpinion(normalizeNullable(opinion));
        log.setOperatorId(operator.getId());
        log.setOperatorName(resolveUserDisplayName(operator));
        log.setOperateTime(operateTime == null ? LocalDateTime.now() : operateTime);
        trackLogRepository.save(log);
    }

    private User getCurrentUser() {
        Long userId = permissionChecker.getCurrentUserId();
        if (userId == null) {
            return null;
        }
        return userRepository.findById(userId).orElse(null);
    }

    private String resolveUserDisplayName(User user) {
        if (user == null) {
            return "unknown";
        }
        String nickname = normalize(user.getNickname());
        if (nickname != null) {
            return nickname;
        }
        String username = normalize(user.getUsername());
        return username == null ? "unknown" : username;
    }

    private String resolveDepartmentName(User user) {
        if (user == null || user.getPrimaryDeptId() == null) {
            return "";
        }
        DictParamItem dept = dictParamItemRepository.findById(user.getPrimaryDeptId()).orElse(null);
        return dept == null || dept.getItemName() == null ? "" : dept.getItemName();
    }

    private DataPermissionService.DataScope currentScope() {
        Long userId = permissionChecker.getCurrentUserId();
        return dataPermissionService.getDataScope(userId);
    }

    private Set<Long> resolveVisibleProposerIds(DataPermissionService.DataScope scope) {
        if (scope.isAllData()) {
            return new LinkedHashSet<>();
        }
        if (scope.getDeptIds().isEmpty()) {
            return new LinkedHashSet<>();
        }
        return userRepository.findIdsByPrimaryDeptIdIn(scope.getDeptIds()).stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private boolean appendVisibilityPredicates(List<Predicate> predicates,
                                               javax.persistence.criteria.Root<TrackRequirement> root,
                                               javax.persistence.criteria.CriteriaBuilder cb,
                                               DataPermissionService.DataScope scope,
                                               Set<Long> visibleProposerIds,
                                               boolean developer,
                                               Long currentUserPrimaryDeptId) {
        if (developer) {
            if (currentUserPrimaryDeptId == null) {
                return false;
            }
            predicates.add(cb.equal(root.get("devTeamDeptId"), currentUserPrimaryDeptId));
            return true;
        }

        if (!scope.isAllData()) {
            if (visibleProposerIds.isEmpty()) {
                return false;
            }
            predicates.add(root.get("proposerId").in(visibleProposerIds));
        }
        return true;
    }

    private boolean canViewRequirement(TrackRequirement requirement,
                                       DataPermissionService.DataScope scope,
                                       Set<Long> visibleProposerIds,
                                       boolean developer,
                                       Long currentUserPrimaryDeptId) {
        if (requirement == null) {
            return false;
        }
        if (developer) {
            return Objects.equals(requirement.getDevTeamDeptId(), currentUserPrimaryDeptId);
        }
        if (!scope.isAllData() && (requirement.getProposerId() == null || !visibleProposerIds.contains(requirement.getProposerId()))) {
            return false;
        }
        return true;
    }

    private List<TrackRequirement> findVisibleRequirements(DataPermissionService.DataScope scope,
                                                           Set<Long> visibleProposerIds,
                                                           boolean developer,
                                                           Long currentUserPrimaryDeptId) {
        return trackRequirementRepository.findAll((root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (!appendVisibilityPredicates(predicates, root, cb, scope, visibleProposerIds, developer, currentUserPrimaryDeptId)) {
                return cb.disjunction();
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        });
    }

    private boolean isAdmin() {
        return permissionChecker.hasAnyRole("admin");
    }

    private boolean isDeveloper() {
        return permissionChecker.hasAnyRole("developer");
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String normalizeNullable(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String generateRequirementId(LocalDateTime now) {
        String bizDate = now.format(REQUIREMENT_ID_DATE_FORMATTER);
        String sequenceKey = REQUIREMENT_ID_SEQUENCE_PREFIX + bizDate;

        DictIdSequence sequence = dictIdSequenceRepository.findForUpdate(sequenceKey);
        if (sequence == null) {
            sequence = new DictIdSequence();
            sequence.setBizDate(sequenceKey);
            sequence.setSeq(1);
        } else {
            sequence.setSeq(sequence.getSeq() + 1);
        }
        sequence.setUpdateTime(now);
        dictIdSequenceRepository.save(sequence);

        return bizDate + "-" + String.format("%02d", sequence.getSeq());
    }

    private static class ValidationContext {
        private String title;
        private String businessLineCode;
        private String businessLineName;
        private String priority;
        private java.time.LocalDate expectedOnlineDate;
        private String devTeamCode;
        private String devTeamName;
        private Long devTeamDeptId;
        private String description;
        private String screenshotFileId;
        private String errorMessage;
        /**
         * getTitle 方法。
         *
         * @return 返回结果。
         */

        public String getTitle() {
            return title;
        }
        /**
         * setTitle 方法。
         *
         * @param title 参数。
         * @return 返回结果。
         */

        public void setTitle(String title) {
            this.title = title;
        }
        /**
         * getBusinessLineCode 方法。
         *
         * @return 返回结果。
         */

        public String getBusinessLineCode() {
            return businessLineCode;
        }
        /**
         * setBusinessLineCode 方法。
         *
         * @param businessLineCode 参数。
         * @return 返回结果。
         */

        public void setBusinessLineCode(String businessLineCode) {
            this.businessLineCode = businessLineCode;
        }
        /**
         * getBusinessLineName 方法。
         *
         * @return 返回结果。
         */

        public String getBusinessLineName() {
            return businessLineName;
        }
        /**
         * setBusinessLineName 方法。
         *
         * @param businessLineName 参数。
         * @return 返回结果。
         */

        public void setBusinessLineName(String businessLineName) {
            this.businessLineName = businessLineName;
        }
        /**
         * getPriority 方法。
         *
         * @return 返回结果。
         */

        public String getPriority() {
            return priority;
        }
        /**
         * setPriority 方法。
         *
         * @param priority 参数。
         * @return 返回结果。
         */

        public void setPriority(String priority) {
            this.priority = priority;
        }
        /**
         * getExpectedOnlineDate 方法。
         *
         * @return 返回结果。
         */

        public java.time.LocalDate getExpectedOnlineDate() {
            return expectedOnlineDate;
        }
        /**
         * setExpectedOnlineDate 方法。
         *
         * @param expectedOnlineDate 参数。
         * @return 返回结果。
         */

        public void setExpectedOnlineDate(java.time.LocalDate expectedOnlineDate) {
            this.expectedOnlineDate = expectedOnlineDate;
        }
        /**
         * getDevTeamCode 方法。
         *
         * @return 返回结果。
         */

        public String getDevTeamCode() {
            return devTeamCode;
        }
        /**
         * setDevTeamCode 方法。
         *
         * @param devTeamCode 参数。
         * @return 返回结果。
         */

        public void setDevTeamCode(String devTeamCode) {
            this.devTeamCode = devTeamCode;
        }
        /**
         * getDevTeamName 方法。
         *
         * @return 返回结果。
         */

        public String getDevTeamName() {
            return devTeamName;
        }
        /**
         * setDevTeamName 方法。
         *
         * @param devTeamName 参数。
         * @return 返回结果。
         */

        public void setDevTeamName(String devTeamName) {
            this.devTeamName = devTeamName;
        }
        /**
         * getDevTeamDeptId 方法。
         *
         * @return 返回结果。
         */

        public Long getDevTeamDeptId() {
            return devTeamDeptId;
        }
        /**
         * setDevTeamDeptId 方法。
         *
         * @param devTeamDeptId 参数。
         * @return 返回结果。
         */

        public void setDevTeamDeptId(Long devTeamDeptId) {
            this.devTeamDeptId = devTeamDeptId;
        }
        /**
         * getDescription 方法。
         *
         * @return 返回结果。
         */

        public String getDescription() {
            return description;
        }
        /**
         * setDescription 方法。
         *
         * @param description 参数。
         * @return 返回结果。
         */

        public void setDescription(String description) {
            this.description = description;
        }
        /**
         * getScreenshotFileId 方法。
         *
         * @return 返回结果。
         */

        public String getScreenshotFileId() {
            return screenshotFileId;
        }
        /**
         * setScreenshotFileId 方法。
         *
         * @param screenshotFileId 参数。
         * @return 返回结果。
         */

        public void setScreenshotFileId(String screenshotFileId) {
            this.screenshotFileId = screenshotFileId;
        }
        /**
         * getErrorMessage 方法。
         *
         * @return 返回结果。
         */

        public String getErrorMessage() {
            return errorMessage;
        }
        /**
         * setErrorMessage 方法。
         *
         * @param errorMessage 参数。
         * @return 返回结果。
         */

        public void setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}

