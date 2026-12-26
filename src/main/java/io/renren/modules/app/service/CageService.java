package io.renren.modules.app.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.renren.modules.app.entity.Cage;
import io.renren.modules.app.entity.vo.DataReportNumVo;
import io.renren.modules.app.form.NewBreedPigeonElimination;
import io.renren.modules.app.form.NewLayEggRecordFrom;
import io.renren.modules.app.form.ViewRecordFrom;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
* @author lyj
* @description 针对表【cage】的数据库操作Service
* @createDate 2025-03-24 15:41:59
*/
public interface CageService extends IService<Cage> {

    /**
     * 根据Token、鸽棚id、操作人id获取今日产蛋信息
     * @param shedId
     * @param date
     * @return
     */
    List<NewLayEggRecordFrom> getLayEggFromByDateAndShedId(Long shedId, Date date, String cageNumMode);

    /**
     * 录入产蛋信息
     * @param shedIdF
     * @param dateF
     * @param label
     * @return
     */
    boolean addLayEggRecord(Long shedIdF, Date dateF, String label);

    /**
     *
     * 查看记录
     *
     * @param number
     * @param position
     * @param shedId
     * @return
     */
    List<ViewRecordFrom> getViewRecordList(int number, int leftRight, int position, Long shedId);

    /**
     *  异常登记
     */
    boolean abnormalRegistration(Integer number, Integer leftRight, Integer position, Long shedId, String errorType);

    /**
     * 获取抽蛋信息列表
     * @param shedIdF
     * @param date
     * @return
     */
    List<NewLayEggRecordFrom> getTakeEggRecords(Long shedIdF, String cageNumMode, Date date, Integer type, Integer isOrder);

    /**
     * 录入抽蛋信息
     * @param list
     * @return
     */
    boolean addTakeEggRecordList(List<NewLayEggRecordFrom> list);

    /**
     * 获取需要照蛋的列表
     * @param shedIdF
     * @param dateF
     * @return
     */
    List<NewLayEggRecordFrom> getLightEggRecords(Long shedIdF, String cageNumMode, Date dateF, Integer isOrder);

    /**
     *录入照蛋信息
     * @param list
     * @return
     */
    boolean addLightEggRecordList(List<NewLayEggRecordFrom> list);

    /**
     * 获取加仔列表
     * @param shedIdF
     * @param dateF
     * @return
     */
    List<NewLayEggRecordFrom> getAddCubRecords(Long shedIdF, String cageNumMode, Date dateF, Integer isOrder);

    /**
     * 录入加仔信息
     * @param list
     * @return
     */
    boolean addAddCubRecordList(List<NewLayEggRecordFrom> list);

    /**
     * 获取种鸽淘汰列表
     * @param shedIdF
     * @return
     */
    List<NewBreedPigeonElimination> getBreedPigeonEliminationList(Long shedIdF, Integer cageNumModeF);

    /**
     * 淘汰种鸽
     * @param cageIdF
     * @return
     */
    boolean eliminatCage(Long cageIdF);

    /**
     * 补笼操作
     * @param shedIdF
     * @param cageIdF
     * @return
     */
    boolean breedAddCub(Long shedIdF, Long cageIdF);

    /**
     * 获取数据报表信息
     * @param shedIdF
     * @param date
     * @return
     */
    DataReportNumVo getDataReportNum(Long shedIdF, String date);

    /**
     * 获取数据报表中图表中的异常信息
     * @param shedIdF
     * @param date
     * @return
     */
    List<Map<String, Object>> getDataReportErrorDatas(Long shedIdF, String date, String errorType);

    /**
     * 批量绑定鸽笼
     * @param cageList
     */
    boolean bandingCageList(List<Cage> cageList);
}
