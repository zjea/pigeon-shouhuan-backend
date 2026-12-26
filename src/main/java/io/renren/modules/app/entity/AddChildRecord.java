package io.renren.modules.app.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 
 * @TableName add_child_record
 */
@TableName(value ="add_child_record")
@Data
public class AddChildRecord implements Serializable {
    /**
     * 加仔操作
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 鸽子id
     */
    private Long pigeonId;

    /**
     * 加仔个数，1：加仔3，2：加仔4
     */
    private Integer addChildNum;

    /**
     * 创建时间/加仔时间
     */
    private Date gmtCreate;

    /**
     * 修改时间
     */
    private Date gmtModified;

    /**
     * 逻辑删除
     */
    @TableLogic
    private Integer isDeleted;

    /**
     * 版本号(乐观锁)
     */
    private Integer version;

    /**
     * 
     */
    private Integer epoch;

    private Long cageId;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}