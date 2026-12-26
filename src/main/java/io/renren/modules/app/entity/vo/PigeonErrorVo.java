package io.renren.modules.app.entity.vo;

import io.renren.modules.app.entity.AppLayEggRecordEntity;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class PigeonErrorVo implements Serializable {

    /**
     * 鸽笼ID
     */
    private Long cageId;

    /**
     * 鸽笼编号
     */
    private String cageCode;

    /**
     * 近三窝异常数据
     */
    private List<AppLayEggRecordEntity> AppLayEggRecordList;

}
