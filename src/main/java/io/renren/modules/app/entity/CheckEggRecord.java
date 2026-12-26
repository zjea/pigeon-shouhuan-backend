package io.renren.modules.app.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 
 * @TableName check_egg_record
 */
@TableName(value ="check_egg_record")
@Data
public class CheckEggRecord implements Serializable {
    /**
     * 也就是照蛋操作
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 鸽子id
     */
    private Long pigeonId;

    /**
     * 蛋状态，0：正常，1：单蛋，2：光蛋1，3：光蛋2，4：踩蛋1，5：踩蛋2，6：弃孵
     */
    private Integer eggState;

    /**
     * 抽蛋还是孵化时候的蛋异常，0：抽，1：孵
     */
    private Integer takeOrHatch;

    /**
     * 创建时间/查蛋时间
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