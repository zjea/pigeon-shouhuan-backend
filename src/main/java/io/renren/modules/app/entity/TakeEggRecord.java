package io.renren.modules.app.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 
 * @TableName take_egg_record
 */
@TableName(value ="take_egg_record")
@Data
public class TakeEggRecord implements Serializable {
    /**
     * 抽蛋
     */
    @TableId(type = IdType.ASSIGN_ID)  //雪花算法
    private Long id;

    /**
     * 鸽子id
     */
    private Long pigeonId;

    /**
     * 创建时间/抽蛋时间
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

    /**
     * 鸽笼id
     */
    private Long cageId;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}