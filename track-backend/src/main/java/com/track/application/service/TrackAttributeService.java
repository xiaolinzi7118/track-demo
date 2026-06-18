package com.track.application.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.track.application.support.PermissionChecker;
import com.track.adapter.web.response.Result;
import com.track.infrastructure.dao.po.ApiInterface;
import com.track.infrastructure.dao.po.DictIdSequence;
import com.track.infrastructure.dao.po.TrackAttribute;
import com.track.infrastructure.dao.po.TrackConfig;
import com.track.infrastructure.dao.po.User;
import com.track.infrastructure.dao.repository.ApiInterfaceRepository;
import com.track.infrastructure.dao.repository.DictIdSequenceRepository;
import com.track.infrastructure.dao.repository.TrackAttributeRepository;
import com.track.infrastructure.dao.repository.TrackConfigRepository;
import com.track.infrastructure.dao.repository.UserRepository;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.persistence.criteria.Predicate;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
/**
 * TrackAttributeService 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Service
public class TrackAttributeService {

    private static final String TYPE_USER = "user";
    private static final String TYPE_SYSTEM = "system";
    private static final String TYPE_CUSTOM = "custom";
    private static final String SOURCE_NODE_CONTENT = "node_content";
    private static final String SOURCE_API_DATA = "api_data";
    private static final Set<String> VALID_TYPES = new HashSet<String>(Arrays.asList(TYPE_USER, TYPE_SYSTEM, TYPE_CUSTOM));
    private static final Set<String> VALID_SOURCE_TYPES = new HashSet<String>(
            Arrays.asList(SOURCE_NODE_CONTENT, SOURCE_API_DATA, "global_object", "local_cache", "static_value")
    );
    private static final Set<String> IMPORT_TYPES = new HashSet<String>(Arrays.asList(TYPE_USER, TYPE_SYSTEM));
    private static final String IMPORT_HEADER_NAME = "属性名称";
    private static final String IMPORT_HEADER_FIELD = "属性字段";
    private static final String IMPORT_HEADER_TYPE = "属性类型";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Autowired
    private TrackAttributeRepository trackAttributeRepository;

    @Autowired
    private ApiInterfaceRepository apiInterfaceRepository;

    @Autowired
    private TrackConfigRepository trackConfigRepository;

    @Autowired
    private DictIdSequenceRepository dictIdSequenceRepository;

    @Autowired
    private PermissionChecker permissionChecker;

    @Autowired
    private UserRepository userRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();
    /**
     * list 方法。
     *
     * @param keyword 参数。
     * @param attributeType 参数。
     * @param pageNum 参数。
     * @param pageSize 参数。
     * @return 返回结果。
     */

    public Result<Page<TrackAttribute>> list(String keyword, String attributeType, Integer pageNum, Integer pageSize) {
        final String finalKeyword = trim(keyword);
        final String finalAttributeType = trim(attributeType);
        Pageable pageable = PageRequest.of(safePageNum(pageNum) - 1, safePageSize(pageSize), Sort.by(Sort.Direction.DESC, "createTime"));

        Page<TrackAttribute> page = trackAttributeRepository.findAll((root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<Predicate>();
            predicates.add(cb.equal(root.get("status"), 0));
            if (finalKeyword != null) {
                predicates.add(cb.or(
                        cb.like(root.get("attributeName"), "%" + finalKeyword + "%"),
                        cb.like(root.get("attributeField"), "%" + finalKeyword + "%")
                ));
            }
            if (finalAttributeType != null) {
                predicates.add(cb.equal(root.get("attributeType"), finalAttributeType));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        }, pageable);

        return Result.success(page);
    }
    /**
     * detail 方法。
     *
     * @param id 参数。
     * @return 返回结果。
     */

    public Result<TrackAttribute> detail(Long id) {
        TrackAttribute entity = trackAttributeRepository.findById(id).orElse(null);
        if (entity == null || entity.getStatus() == null || entity.getStatus() != 0) {
            return Result.error("属性不存在");
        }
        return Result.success(entity);
    }
    /**
     * all 方法。
     *
     * @return 返回结果。
     */

    public Result<List<TrackAttribute>> all() {
        return Result.success(trackAttributeRepository.findByStatusOrderByCreateTimeDesc(0));
    }
    /**
     * importExcel 方法。
     *
     * @param file 参数。
     * @return 返回结果。
     */

    @Transactional
    public Result<Map<String, Object>> importExcel(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Result.error("请选择导入文件");
        }

        String fileName = trim(file.getOriginalFilename());
        if (fileName == null || !fileName.toLowerCase(Locale.ROOT).endsWith(".xlsx")) {
            return Result.error("仅支持导入xlsx文件");
        }

        int totalCount = 0;
        int successCount = 0;
        List<Map<String, Object>> failList = new ArrayList<Map<String, Object>>();
        String username = currentUsername();
        DataFormatter formatter = new DataFormatter();

        try (InputStream inputStream = file.getInputStream(); XSSFWorkbook workbook = new XSSFWorkbook(inputStream)) {
            Sheet sheet = workbook.getNumberOfSheets() > 0 ? workbook.getSheetAt(0) : null;
            if (sheet == null) {
                return Result.error("模板内容为空");
            }

            Row headerRow = sheet.getRow(0);
            if (!isValidImportHeader(headerRow, formatter)) {
                return Result.error("模板表头不正确，请使用最新模板");
            }

            int lastRowNum = sheet.getLastRowNum();
            for (int i = 1; i <= lastRowNum; i++) {
                Row row = sheet.getRow(i);
                String attributeName = trim(readCell(row, 0, formatter));
                String attributeField = trim(readCell(row, 1, formatter));
                String attributeTypeRaw = trim(readCell(row, 2, formatter));

                if (attributeName == null && attributeField == null && attributeTypeRaw == null) {
                    continue;
                }

                totalCount++;
                int rowNum = i + 1;

                String normalizedType = normalizeImportType(attributeTypeRaw);
                if (!IMPORT_TYPES.contains(normalizedType)) {
                    failList.add(buildImportFail(rowNum, "属性类型仅支持user/system（或用户属性/系统属性）"));
                    continue;
                }

                TrackAttribute request = new TrackAttribute();
                request.setAttributeName(attributeName);
                request.setAttributeField(attributeField);
                request.setAttributeType(normalizedType);

                String validationError = validateRequest(request, null);
                if (validationError != null) {
                    failList.add(buildImportFail(rowNum, validationError));
                    continue;
                }

                LocalDateTime now = LocalDateTime.now();
                TrackAttribute entity = new TrackAttribute();
                entity.setAttributeId(generateAttributeId(now));
                fillBaseFields(entity, request);
                entity.setStatus(0);
                entity.setCreateBy(username);
                entity.setUpdateBy(username);
                entity.setCreateTime(now);
                entity.setUpdateTime(now);
                trackAttributeRepository.save(entity);
                successCount++;
            }
        } catch (Exception e) {
            throw new RuntimeException("解析Excel失败: " + e.getMessage(), e);
        }

        Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("totalCount", totalCount);
        result.put("successCount", successCount);
        result.put("failCount", failList.size());
        result.put("failList", failList);
        return Result.success(result);
    }
    /**
     * add 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */

    @Transactional
    public Result<TrackAttribute> add(TrackAttribute request) {
        if (request == null) {
            return Result.error("请求体不能为空");
        }
        String validationError = validateRequest(request, null);
        if (validationError != null) {
            return Result.error(validationError);
        }

        LocalDateTime now = LocalDateTime.now();
        String username = currentUsername();

        TrackAttribute entity = new TrackAttribute();
        entity.setAttributeId(generateAttributeId(now));
        fillBaseFields(entity, request);
        entity.setStatus(0);
        entity.setCreateBy(username);
        entity.setUpdateBy(username);
        entity.setCreateTime(now);
        entity.setUpdateTime(now);

        TrackAttribute saved = trackAttributeRepository.save(entity);
        return Result.success(saved);
    }
    /**
     * update 方法。
     *
     * @param request 参数。
     * @return 返回结果。
     */

    @Transactional
    public Result<TrackAttribute> update(TrackAttribute request) {
        if (request == null || request.getId() == null) {
            return Result.error("属性ID不能为空");
        }
        TrackAttribute existing = trackAttributeRepository.findById(request.getId()).orElse(null);
        if (existing == null || existing.getStatus() == null || existing.getStatus() != 0) {
            return Result.error("属性不存在");
        }

        String validationError = validateRequest(request, existing.getId());
        if (validationError != null) {
            return Result.error(validationError);
        }

        fillBaseFields(existing, request);
        existing.setUpdateBy(currentUsername());
        existing.setUpdateTime(LocalDateTime.now());

        TrackAttribute saved = trackAttributeRepository.save(existing);
        return Result.success(saved);
    }
    /**
     * delete 方法。
     *
     * @param id 参数。
     * @return 返回结果。
     */

    @Transactional
    public Result<Void> delete(Long id) {
        TrackAttribute existing = trackAttributeRepository.findById(id).orElse(null);
        if (existing == null || existing.getStatus() == null || existing.getStatus() != 0) {
            return Result.error("属性不存在");
        }
        if (isAttributeReferenced(existing.getAttributeId())) {
            return Result.error("该属性已被事件引用，无法删除");
        }

        existing.setStatus(1);
        existing.setUpdateBy(currentUsername());
        existing.setUpdateTime(LocalDateTime.now());
        trackAttributeRepository.save(existing);
        return Result.success();
    }
    /**
     * existsActiveByInterfaceId 方法。
     *
     * @param interfaceId 参数。
     * @return 返回结果。
     */

    public boolean existsActiveByInterfaceId(Long interfaceId) {
        if (interfaceId == null) {
            return false;
        }
        return trackAttributeRepository.existsByInterfaceIdAndStatus(interfaceId, 0);
    }

    private void fillBaseFields(TrackAttribute target, TrackAttribute request) {
        String attributeType = trim(request.getAttributeType());
        target.setAttributeName(trim(request.getAttributeName()));
        target.setAttributeField(trim(request.getAttributeField()));
        target.setAttributeType(attributeType);

        if (!TYPE_CUSTOM.equals(attributeType)) {
            target.setSourceType(null);
            target.setSourceValue(null);
            target.setInterfaceId(null);
            target.setInterfacePath(null);
            target.setDefaultValue(null);
            return;
        }

        String sourceType = trim(request.getSourceType());
        String sourceValue = trimNullable(request.getSourceValue());
        Long interfaceId = request.getInterfaceId();
        String defaultValue = trimNullable(request.getDefaultValue());

        String interfacePath = null;
        if (SOURCE_NODE_CONTENT.equals(sourceType)) {
            sourceValue = null;
            interfaceId = null;
        } else if (SOURCE_API_DATA.equals(sourceType)) {
            ApiInterface api = apiInterfaceRepository.findById(interfaceId).orElse(null);
            interfacePath = api == null ? null : api.getPath();
        } else {
            interfaceId = null;
        }

        target.setSourceType(sourceType);
        target.setSourceValue(sourceValue);
        target.setInterfaceId(interfaceId);
        target.setInterfacePath(interfacePath);
        target.setDefaultValue(defaultValue);
    }

    private String validateRequest(TrackAttribute request, Long excludeId) {
        String attributeName = trim(request.getAttributeName());
        if (attributeName == null) {
            return "属性名称不能为空";
        }
        if (attributeName.length() > 100) {
            return "属性名称长度不能超过100";
        }

        String attributeField = trim(request.getAttributeField());
        if (attributeField == null) {
            return "属性字段不能为空";
        }
        if (attributeField.length() > 100) {
            return "属性字段长度不能超过100";
        }

        String attributeType = trim(request.getAttributeType());
        if (attributeType == null || !VALID_TYPES.contains(attributeType)) {
            return "属性类型不正确";
        }

        boolean nameExists = excludeId == null
                ? trackAttributeRepository.existsByAttributeTypeAndAttributeNameAndStatus(attributeType, attributeName, 0)
                : trackAttributeRepository.existsByAttributeTypeAndAttributeNameAndStatusAndIdNot(attributeType, attributeName, 0, excludeId);
        if (nameExists) {
            return "同类型下属性名称已存在";
        }

        if (!TYPE_CUSTOM.equals(attributeType)) {
            return null;
        }

        String sourceType = trim(request.getSourceType());
        if (sourceType == null || !VALID_SOURCE_TYPES.contains(sourceType)) {
            return "来源类型不正确";
        }

        if (!SOURCE_NODE_CONTENT.equals(sourceType) && trim(request.getSourceValue()) == null) {
            return "变量路径/值不能为空";
        }

        if (SOURCE_API_DATA.equals(sourceType)) {
            if (request.getInterfaceId() == null) {
                return "接口数据来源必须选择接口";
            }
            ApiInterface api = apiInterfaceRepository.findById(request.getInterfaceId()).orElse(null);
            if (api == null) {
                return "接口不存在";
            }
        }
        return null;
    }

    private boolean isAttributeReferenced(String attributeId) {
        if (attributeId == null) {
            return false;
        }
        List<TrackConfig> configs = trackConfigRepository.findAll();
        for (TrackConfig config : configs) {
            String params = trim(config.getParams());
            if (params == null) {
                continue;
            }
            try {
                List<Map<String, Object>> rows = objectMapper.readValue(params, new TypeReference<List<Map<String, Object>>>() {
                });
                for (Map<String, Object> row : rows) {
                    String current = trim(asString(row.get("attributeId")));
                    if (attributeId.equals(current)) {
                        return true;
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return false;
    }

    private boolean isValidImportHeader(Row headerRow, DataFormatter formatter) {
        if (headerRow == null) {
            return false;
        }
        String headerA = trim(readCell(headerRow, 0, formatter));
        String headerB = trim(readCell(headerRow, 1, formatter));
        String headerC = trim(readCell(headerRow, 2, formatter));
        return IMPORT_HEADER_NAME.equals(headerA)
                && IMPORT_HEADER_FIELD.equals(headerB)
                && IMPORT_HEADER_TYPE.equals(headerC);
    }

    private String readCell(Row row, int cellIndex, DataFormatter formatter) {
        if (row == null || formatter == null) {
            return null;
        }
        if (row.getCell(cellIndex) == null) {
            return null;
        }
        return formatter.formatCellValue(row.getCell(cellIndex));
    }

    private String normalizeImportType(String rawType) {
        String value = trim(rawType);
        if (value == null) {
            return null;
        }
        if ("用户属性".equals(value)) {
            return TYPE_USER;
        }
        if ("系统属性".equals(value)) {
            return TYPE_SYSTEM;
        }
        String lower = value.toLowerCase(Locale.ROOT);
        if (TYPE_USER.equals(lower) || TYPE_SYSTEM.equals(lower)) {
            return lower;
        }
        return null;
    }

    private Map<String, Object> buildImportFail(Integer rowNum, String message) {
        Map<String, Object> fail = new LinkedHashMap<String, Object>();
        fail.put("rowNum", rowNum);
        fail.put("message", message);
        return fail;
    }

    private String generateAttributeId(LocalDateTime now) {
        String bizDate = now.format(DATE_FORMATTER);
        String sequenceKey = "ATTR" + bizDate;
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
        return "ATTR" + bizDate + String.format("%08d", sequence.getSeq());
    }

    private String currentUsername() {
        Long userId = permissionChecker.getCurrentUserId();
        if (userId == null) {
            return "system";
        }
        User user = userRepository.findById(userId).orElse(null);
        if (user == null || trim(user.getUsername()) == null) {
            return "system";
        }
        return user.getUsername();
    }

    private String asString(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private int safePageNum(Integer pageNum) {
        return pageNum == null || pageNum < 1 ? 1 : pageNum;
    }

    private int safePageSize(Integer pageSize) {
        return pageSize == null || pageSize < 1 ? 10 : pageSize;
    }

    private String trim(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String trimNullable(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}

