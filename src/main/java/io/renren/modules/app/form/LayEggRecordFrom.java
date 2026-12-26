package io.renren.modules.app.form;

import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
@ApiModel(value = "产蛋记录表")
public class LayEggRecordFrom {
    /**
     * 主键下单记录id
     */
    @TableId
    private Long id;
    /**
     * 鸽笼ID
     */
    private Long cageId;
    /**
     * 鸽笼编号，number+position
     */
    private String cageCode;
    /**
     * 产蛋间隔,lay_egg_time-reset_time
     */
    private Integer interval;
    /**
     * 留窝或抽蛋
     * 0：留窝
     * 1：抽蛋
     * 其中若是在抽单页面，这里可以使用2表示推荐抽蛋，3表示不推荐抽蛋，4表示可抽蛋、可不抽
     */
    private Integer pumpingEgg;
    /**
     * 照蛋，1表示照蛋，只有留窝才能进行照蛋
     */
    private Integer lightEgg;
    /**
     * 加仔，1表示加仔，只有留窝才能进行加仔
     */
    private Integer addChild;
    /**
     * 窝次
     */
    private Integer epoch;
    /**
     * 产蛋日期
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy MMdd", timezone = "GMT+8")
    private Date date;
    /**
     * 异常信息
     */
    private String abnormal;
    /**
     * 标签信息
     */
    private String label;

}
