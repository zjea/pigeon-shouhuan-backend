package io.renren.modules.app.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 
 * @TableName neighbor_cage
 */
@TableName(value ="neighbor_cage")
@Data
public class NeighborCage implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 所属鸽棚
     */
    private Long shedId;

    /**
     * 鸽笼编号
     */
    private Integer number;

    /**
     * 用于计算下一个鸽笼编号，可以为负数（number+next_need_add）
     */
    private Integer nextNeedAdd;

    /**
     * 创建时间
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

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}