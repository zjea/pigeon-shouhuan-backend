package io.renren.modules.app.entity.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class DataReportNumVo implements Serializable {

    // 产蛋数量
    private Integer layEggNum;
    // 抽蛋数量
    private Integer takeEggNum;
    // 照蛋数量
    private Integer lightEggNum;
    // 加仔数量
    private Integer addCubNum;
    // 异常数量
    private Integer errorNum;
    // 空笼数量
    private Integer emptyCageNum;
    // 存栏数量
    private Integer notEmptyCageNum;



}
