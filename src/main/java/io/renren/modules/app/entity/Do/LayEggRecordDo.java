package io.renren.modules.app.entity.Do;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * 
 * @TableName lay_egg_record
 */
@TableName(value ="lay_egg_record")
@Data
public class LayEggRecordDo implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)  //雪花算法
    private Long id;

    /**
     * 第几个轮回的下蛋
     */
    private Integer epoch;

    /**
     * 鸽子id
     */
    private Long pigeonId;

    /**
     * 鸽笼id
     */
    private Long cageId;

    /**
     * 下蛋时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date layEggTime;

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
     * 是否是回蛋（0：正常下蛋，1：回蛋）
     */
    private Integer isReEgg;

    /**
     * 异常信息
     */
    private String abnormal;

    /**
     * 编号
     */
    private Integer number;

    private Integer leftRight;

    /**
     * 位置
     */
    private Integer position;

    private static final long serialVersionUID = 1L;
}