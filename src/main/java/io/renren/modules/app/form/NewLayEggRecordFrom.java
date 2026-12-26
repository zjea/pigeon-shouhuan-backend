package io.renren.modules.app.form;

import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
@ApiModel(value = "产蛋记录表")
public class NewLayEggRecordFrom {

    /**
     * 鸽笼ID
     */
    private Long Id;

    /**
     * 板子编号（标签信息）
     */
    private String panelCode;

    /**
     * 鸽笼编号，number+position
     */
    // number
    private Integer number;
    // left_right
    private Integer leftRight;
    // position
    private Integer position;

    /**
     * 产蛋间隔,lay_egg_time-reset_time
     */
    private Integer interval;
    /**
     * 该笼子所处阶段0：未开始，1：产蛋：2:抽蛋，3：照蛋， 4：加仔
     * 留窝或抽蛋
     * 0：留窝
     * 1：抽蛋
     * 其中若是在抽单页面，这里可以使用2表示推荐抽蛋，3表示不推荐抽蛋，4表示可抽蛋、可不抽
     */
    private Integer state;

    /**
     * 下蛋阶段   * 0：抽蛋， * 1：留窝， 2：推荐抽蛋， 3：不推荐抽蛋
     *
     */
    private Integer takeOrHatch;

    /**
     * 照蛋，egg_state，
     * 0：正常，
     * 1：单蛋，
     * 2：光蛋1，
     * 3：光蛋2
     * 只有留窝才能进行照蛋
     */
    private Integer lightEgg;
    /**
     * 加仔，1表示加仔3，2表示加仔4 只有留窝才能进行加仔
     */
    private Integer addChild;
    /**
     * 窝次
     */
    private Integer epoch;
    /**
     * 产蛋日期
     * state = 1
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy MMdd", timezone = "GMT+8")
    private Date layEggTime;

    /**
     * 抽蛋时间/照蛋时间，
     * state=2，takeOrHatch=0为抽蛋时间
     * state=3，takeOrHatch=1为照蛋时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy MMdd", timezone = "GMT+8")
    private Date checkOrTakeEggTime;

    /**
     * 加仔时间，
         state = 4
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy MMdd", timezone = "GMT+8")
    private Date addChildTime;


    /**
     * 从产蛋记录获取
     */
    private String abnormal;


}
