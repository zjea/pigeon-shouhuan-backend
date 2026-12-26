package io.renren.modules.app.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 
 * @TableName user
 */
@TableName(value ="user")
@Data
public class User implements Serializable {
    /**
     * 
     */
    @TableId
    private Long id;

    /**
     * 名字（登录账号）
     */
    private String name;

    /**
     * 0：女，1：男
     */
    private Integer sex;

    /**
     * 手机号码
     */
    private String phone;

    /**
     * 出生日期
     */
    private Date birth;

    /**
     * 家乡地址
     */
    private String address;

    /**
     * 用户头像
     */
    private String avatar;

    /**
     * 角色id
     */
    private Long roleId;

    /**
     * 密码
     */
    private String passwd;

    /**
     * 用户是否被禁用，0否，1是
     */
    private Integer isDisable;

    /**
     * 个人介绍
     */
    private String introduce;

    /**
     * 创建时间
     */
    private Date gmtCreate;

    /**
     * 修改时间
     */
    private Date gmtModified;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 逻辑删除
     */
    @TableLogic
    private Integer isDeleted;

    /**
     * 部门id
     */
    private Long departmentId;

    /**
     * 基地id
     */
    private Long baseId;

    /**
     * 鸽棚id
     */
    private Long shedId;

    /**
     * 基地名称
     */
    @TableField(exist = false)
    private String baseName;

    /**
     * 用户鸽棚列表
     */
    @TableField(exist = false)
    private List<Shed> userShedList;


    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}