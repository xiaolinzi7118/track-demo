package com.track.infrastructure.dao.po;

import javax.persistence.*;
import java.time.LocalDateTime;
/**
 * TrackFileAsset 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Entity
@Table(name = "track_file_asset")
public class TrackFileAsset {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 36)
    private String fileId;

    @Column(nullable = false, length = 255)
    private String originalName;

    @Column(nullable = false, length = 16)
    private String fileExt;

    @Column(nullable = false, length = 64)
    private String contentType;

    @Column(nullable = false)
    private Long fileSize;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(nullable = false, columnDefinition = "LONGBLOB")
    private byte[] fileData;

    private Long createBy;

    private LocalDateTime createTime;
    /**
     * getId 方法。
     *
     * @return 返回结果。
     */

    public Long getId() {
        return id;
    }
    /**
     * setId 方法。
     *
     * @param id 参数。
     * @return 返回结果。
     */

    public void setId(Long id) {
        this.id = id;
    }
    /**
     * getFileId 方法。
     *
     * @return 返回结果。
     */

    public String getFileId() {
        return fileId;
    }
    /**
     * setFileId 方法。
     *
     * @param fileId 参数。
     * @return 返回结果。
     */

    public void setFileId(String fileId) {
        this.fileId = fileId;
    }
    /**
     * getOriginalName 方法。
     *
     * @return 返回结果。
     */

    public String getOriginalName() {
        return originalName;
    }
    /**
     * setOriginalName 方法。
     *
     * @param originalName 参数。
     * @return 返回结果。
     */

    public void setOriginalName(String originalName) {
        this.originalName = originalName;
    }
    /**
     * getFileExt 方法。
     *
     * @return 返回结果。
     */

    public String getFileExt() {
        return fileExt;
    }
    /**
     * setFileExt 方法。
     *
     * @param fileExt 参数。
     * @return 返回结果。
     */

    public void setFileExt(String fileExt) {
        this.fileExt = fileExt;
    }
    /**
     * getContentType 方法。
     *
     * @return 返回结果。
     */

    public String getContentType() {
        return contentType;
    }
    /**
     * setContentType 方法。
     *
     * @param contentType 参数。
     * @return 返回结果。
     */

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }
    /**
     * getFileSize 方法。
     *
     * @return 返回结果。
     */

    public Long getFileSize() {
        return fileSize;
    }
    /**
     * setFileSize 方法。
     *
     * @param fileSize 参数。
     * @return 返回结果。
     */

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }
    /**
     * getFileData 方法。
     *
     * @return 返回结果。
     */

    public byte[] getFileData() {
        return fileData;
    }
    /**
     * setFileData 方法。
     *
     * @param fileData 参数。
     * @return 返回结果。
     */

    public void setFileData(byte[] fileData) {
        this.fileData = fileData;
    }
    /**
     * getCreateBy 方法。
     *
     * @return 返回结果。
     */

    public Long getCreateBy() {
        return createBy;
    }
    /**
     * setCreateBy 方法。
     *
     * @param createBy 参数。
     * @return 返回结果。
     */

    public void setCreateBy(Long createBy) {
        this.createBy = createBy;
    }
    /**
     * getCreateTime 方法。
     *
     * @return 返回结果。
     */

    public LocalDateTime getCreateTime() {
        return createTime;
    }
    /**
     * setCreateTime 方法。
     *
     * @param createTime 参数。
     * @return 返回结果。
     */

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}

