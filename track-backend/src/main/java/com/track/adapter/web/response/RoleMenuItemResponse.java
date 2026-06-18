package com.track.adapter.web.response;
/**
 * RoleMenuItemResponse 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

public class RoleMenuItemResponse {
    private Long id;
    private String menuCode;
    /**
     * RoleMenuItemResponse 方法。
     *
     */

    public RoleMenuItemResponse() {
    }
    /**
     * RoleMenuItemResponse 方法。
     *
     * @param id 参数。
     * @param menuCode 参数。
     */

    public RoleMenuItemResponse(Long id, String menuCode) {
        this.id = id;
        this.menuCode = menuCode;
    }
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
     * getMenuCode 方法。
     *
     * @return 返回结果。
     */

    public String getMenuCode() {
        return menuCode;
    }
    /**
     * setMenuCode 方法。
     *
     * @param menuCode 参数。
     * @return 返回结果。
     */

    public void setMenuCode(String menuCode) {
        this.menuCode = menuCode;
    }
}

