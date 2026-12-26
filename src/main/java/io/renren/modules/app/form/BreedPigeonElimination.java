package io.renren.modules.app.form;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serializable;

@Data
public class BreedPigeonElimination implements Serializable{
    private static final long serialVersionUID = 1L;
    /**
     * 主键
     */
    @TableId
    private Long id;
    /**
     * 鸽笼编号
     */
    private String cageCode;
    /**
     * 状态（0：空笼，1：有鸽子）
     */
    private Integer status;
    /**
     * 2月内出现4次以上光2次数
     */
    private Integer conditionOne;
    /**
     * 2月内出现5次以上光1
     */
    private Integer conditionTwo;
    /**
     * 产蛋总窝数大于30
     */
    private Integer conditionThree;
}
