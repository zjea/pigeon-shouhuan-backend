package io.renren.modules.app.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 
 * @TableName shed
 */
@TableName(value ="shed")
@Data
public class Shed implements Serializable {
    /**
     * 
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 养殖仓编码
     */
    private String code;

    /**
     * 基地id
     */
    private Long baseId;

    /**
     * 负责人id
     */
    private Long userId;

    /**
     * 行的数量
     */
    private Integer rowNum;

    /**
     * 列数量
     */
    private Integer columnNum;

    /**
     * 鸽笼数
     */
    private Integer cageNum;

    /**
     * 抽孵比例(0-100)
     */
    private Integer takeHatchPerc;

    /**
     * 层数量（一般三层）
0：一层
1：二层
2：三层
3：4层
     */
    private Integer floorNum;

    /**
     * 是否全抽，0为全抽，1为不全抽
     */
    private Integer ifTake;

    /**
     * 创建时间
     */
    private Date gmtCreate;

    /**
     * 修改时间
     */
    private Date gmtModified;

    /**
     * 版本号(乐观锁)
     */
    private Integer version;

    /**
     * 逻辑删除
     */
    @TableLogic
    private Integer isDeleted;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}