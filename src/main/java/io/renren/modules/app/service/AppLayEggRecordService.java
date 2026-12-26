package io.renren.modules.app.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.renren.modules.app.entity.AppLayEggRecordEntity;
import io.renren.modules.app.entity.vo.PigeonErrorVo;
import io.renren.modules.app.form.LayEggRecordFrom;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface AppLayEggRecordService extends IService<AppLayEggRecordEntity> {

    // 根据用户id、鸽棚id、日期查询产蛋列表
    List<LayEggRecordFrom> getLayEggRecordByDateAndUserId(Long userId, Long shedId, Date date);

    // 添加产蛋记录
    String addLayEggRecord(Long userId, Long shedId, Date date, String label);

    // 根据用户id、鸽棚id、日期查询抽蛋列表
    List<LayEggRecordFrom> getTakeEggRecordByDateAndUserId(Long userId, Long shedId, Date date);

    // 添加抽蛋记录
    String addTakeEggRecord(Long userId, Long shedId, Date date, String label);

    // 根据用户id、鸽棚id、日期查询照蛋列表
    List<LayEggRecordFrom> getIrradiatedEggRecordByDateAndUserId(Long userId, Long shedId, Date date);

    // 添加照蛋记录
    String addLightEggRecord(Long userId, Long shedId, Date date, String label, String lightEggType);

    // 根据用户id、鸽棚id、日期查询加仔列表
    List<LayEggRecordFrom> getAddCubRecordByDateAndUserId(Long userId, Long shedId, Date date);

    // 添加加仔记录
    String addAddCubRecord(Long userId, Long shedId, Date date, String label, String addCubType);

    // 查看记录
    List<LayEggRecordFrom> getViewRecordList(String cageCode, Long shedId, Long userId);

    // 查看产蛋数量的报表信息
    Map<String, Object> getDataReportNum(Long userId, Long shedId, String date);

    // 获取异常的数据总数
    List<Map<String, Object>> getErrorDataNum(Long userId, Long shedId, String date, String errorType);


    /**
     * 列出全部笼子近3窝连续的种鸽异常的数据
     * @param userId
     * @param shedId
     * @return
     */
    List<PigeonErrorVo> get3EpochPigeonErrorDatas(Long userId, Long shedId);

    /**
     * 插入抽蛋列表
     * @param recordList
     * @return
     */
    boolean addTakeEggRecordList(List<AppLayEggRecordEntity> recordList);

}
