package io.renren.modules.app.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 
 * @TableName cage
 */
@TableName(value ="cage")
@Data
public class Cage implements Serializable {
    /**
     * 
     */
    @TableId
    private Long id;

    /**
     * 所属鸽棚id
     */
    private Long shedId;

    /**
     * 鸽子id
     */
    private Long pigeonId;

    /**
     * 鸽笼编号
     */
    private String codes;

    /**
     * 板子编号（卡片编号）
     */
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private String panelCode;

    /**
     * 鸽棚总共有736组，每一组的编号，1~736
     */
    private Integer number;

    /**
     * 栏（一排92栏）
     */
    private Integer columnes;

    /**
     * 排（8排）
     */
    private Integer rowes;

    /**
     * 0：上，1：中，2：下
     */
    private Integer position;

    /**
     * 0：左，1：右
     */
    private Integer leftRight;


    /**
     * 阶段（0：未开始，1：下蛋：2：查仔，3：回蛋）
     */
    private Integer state;

    /**
     * 轮回
     */
    private Integer epoch;

    /**
     * 下蛋时间
     */
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Date layEggTime;

    /**
     * 本次是下蛋还是抽蛋（0:抽蛋、1:孵蛋）
     */
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Integer takeOrHatch;

    /**
     * 查蛋时间/抽蛋时间
     */
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Date checkOrTakeEggTime;

    /**
     * 并仔时间 
     */
    private Date mergeTime;

    /**
     * 查仔时间
     */
    private Date checkCubTime;

    /**
     * 回蛋时间
     */
    private Date reLayEggTime;

    /**
     * 仔数量
     */
    private Integer cubNumber;

    /**
     * 死仔时间
     */
    private Date deathTime;

    /**
     * 死仔个数
     */
    private Integer deathNumber;

    /**
     * 上次复位时间
     */
    private Date resetTime;

    /**
     * 是否有成鸽（0为有成鸽、1:为没有成鸽）
     */
    private Integer ifExist;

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

    /**
     * 是否认养
     */
    private Integer isAdopted;

    /**
     * 加仔时间
     */
    @TableField(updateStrategy = FieldStrategy.IGNORED)
    private Date addChildTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}