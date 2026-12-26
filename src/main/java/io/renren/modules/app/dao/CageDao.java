package io.renren.modules.app.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.renren.modules.app.entity.Cage;
import io.renren.modules.app.form.NewBreedPigeonElimination;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface CageDao extends BaseMapper<Cage> {
    List<NewBreedPigeonElimination> getBreedPigeonEliminationList(Long shedId, Integer cageNumModeF);

    /**
     * 获取产蛋数
     * @param shedId
     * @param date
     * @return
     */
    Integer getLayEggNum(Long shedId, String date);

    /**
     * 获取抽蛋数
     * @param shedId
     * @param date
     * @return
     */
    Integer getTakeEggNum(Long shedId, String date);

    /**
     * 获取照蛋数
     * @param shedId
     * @param date
     * @return
     */
    Integer getLightEggNum(Long shedId, String date);

    /**
     * 获取加仔3或加仔4的记录总数
     * @param shedId
     * @param date
     * @return
     */
    Integer getAdd3Or4CubNum(Long shedId, String date, Integer type);

    /**
     * 异常数量
     * @return
     */
    Integer getErrorNum(Long shedId, String date);

    /**
     * 空笼数量
     * @param shedId
     * @return
     */
    Integer getIsEmptyCageNum(Long shedId, Integer type);

    /**
     * 获取数据报表中图表中的异常信息
     * @param shedId
     * @param date
     * @param errorType
     * @return
     */
    List<Map<String, Object>> getDataReportErrorDatas(Long shedId, String date, String errorType);
}
