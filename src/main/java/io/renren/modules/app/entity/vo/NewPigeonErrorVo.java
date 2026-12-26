package io.renren.modules.app.entity.vo;

import io.renren.modules.app.entity.AppLayEggRecordEntity;
import io.renren.modules.app.entity.Do.LayEggRecordDo;
import io.renren.modules.app.entity.LayEggRecord;
import io.renren.modules.app.form.NewLayEggRecordFrom;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class NewPigeonErrorVo implements Serializable {

    /**
     * 鸽笼ID
     */
    private Long cageId;

    /**
     * 编号
     */
    private Integer number;

    private Integer leftRight;
    /**
     * 位置
     */
    private Integer position;

    /**
     * 近三窝异常数据
     */
    private List<LayEggRecordDo> newLayEggRecordFrom;

}
