package io.renren.modules.app.form;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

@Data
public class ViewRecordFrom implements Serializable {

    /**
     * 窝次
     */
    private Integer epoch;
    /**
     * 产蛋时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy MMdd", timezone = "GMT+8")
    private Date layEggTime;
    /**
     * 产蛋间隔
     */
    private Integer interval;
    /**
     * 留窝情况 0:抽蛋、1:孵蛋
     */
    private Integer takeOrHatch;
    /**
     * 照蛋情况  0：正常，1：单蛋，2：光蛋1，3：光蛋2，4：踩蛋1，5：踩蛋2，6：弃孵
     */
    private Integer checkEgg;
    /**
     * 加仔情况  0：加仔3，1：加仔4
     */
    private Integer addChild;
    /**
     * 异常信息，表还未建
     */
    private String abnormal;

}
