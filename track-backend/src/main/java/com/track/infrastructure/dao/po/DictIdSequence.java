package com.track.infrastructure.dao.po;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;
/**
 * DictIdSequence 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Entity
@Table(name = "dict_id_sequence")
public class DictIdSequence {
    @Id
    private String bizDate;

    private Integer seq;

    private LocalDateTime updateTime;
    /**
     * getBizDate 方法。
     *
     * @return 返回结果。
     */

    public String getBizDate() {
        return bizDate;
    }
    /**
     * setBizDate 方法。
     *
     * @param bizDate 参数。
     * @return 返回结果。
     */

    public void setBizDate(String bizDate) {
        this.bizDate = bizDate;
    }
    /**
     * getSeq 方法。
     *
     * @return 返回结果。
     */

    public Integer getSeq() {
        return seq;
    }
    /**
     * setSeq 方法。
     *
     * @param seq 参数。
     * @return 返回结果。
     */

    public void setSeq(Integer seq) {
        this.seq = seq;
    }
    /**
     * getUpdateTime 方法。
     *
     * @return 返回结果。
     */

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }
    /**
     * setUpdateTime 方法。
     *
     * @param updateTime 参数。
     * @return 返回结果。
     */

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
}

