package io.renren.modules.app.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.renren.modules.app.entity.AppLayEggRecordEntity;
import io.renren.modules.app.form.LayEggRecordFrom;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Mapper
public interface AppLayEggRecordDao extends BaseMapper<AppLayEggRecordEntity> {

    // 查询今日产蛋的所有数据
    @Select("SELECT l.id,l.cage_id,l.cage_code,l.pumping_egg,l.light_egg,l.add_child,l.abnormal,l.epoch,p.label " +
            "FROM lay_egg_record l , pigeon_cage p " +
            "WHERE l.cage_id = p.id " +
            "AND p.status = 1 " +
            "AND p.shed_id = #{shedId} " +
            "AND l.create_user_id=#{userId} " +
            "AND l.date = #{date}")
    List<LayEggRecordFrom> selectList(Long userId, Long shedId, Date date);

    // 查询照蛋列表，排除已经被抽蛋抽走了和等急了异常的的记录
    @Select("SELECT l.id,l.cage_id,l.cage_code,l.pumping_egg,l.light_egg,l.add_child,l.abnormal,l.epoch,p.label " +
            "FROM lay_egg_record l , pigeon_cage p " +
            "WHERE l.cage_id = p.id " +
            "AND p.status = 1 " +
            "AND p.shed_id = #{shedId} " +
            "AND l.create_user_id=#{userId} " +
            "AND l.pumping_egg !=1 " +
//            "AND l.abnormal Is null " +
            "AND l.date = #{date}")
    List<LayEggRecordFrom> selectIrradiateList(Long userId, Long shedId, Date date);

    // 查询加仔列表，排除已经被抽蛋抽走了和等急了异常的的记录
    @Select("SELECT l.id,l.cage_id,l.cage_code,l.pumping_egg,l.light_egg,l.add_child,l.abnormal,l.epoch,p.label " +
            "FROM lay_egg_record l , pigeon_cage p " +
            "WHERE l.cage_id = p.id " +
            "AND p.status = 1 " +
            "AND p.shed_id = #{shedId} " +
            "AND l.create_user_id=#{userId} " +
            "AND l.pumping_egg !=1 " +
            "AND l.light_egg IS NOT null " +
//            "AND l.abnormal IS null " +
            "AND l.date = #{date}")
    List<LayEggRecordFrom> selectCubList(Long userId, Long shedId, Date date);

    // 查询鸽笼的所有记录
    @Select("SELECT l.id,l.cage_id,l.cage_code,l.pumping_egg,l.light_egg,l.add_child,l.abnormal,l.epoch,l.date,p.label " +
            "FROM lay_egg_record l , pigeon_cage p " +
            "WHERE l.cage_id = p.id " +
            "AND p.status = 1 " +
            "AND p.shed_id = #{shedId} " +
            "AND l.create_user_id=#{userId} " +
            "AND l.cage_code = #{cageCode} " +
            "ORDER BY l.epoch ASC"
    )
    List<LayEggRecordFrom> selectViewRecordList(Long userId, Long shedId, String cageCode);


    // 产蛋数数量
    Integer getLayEggNum(Long userId, Long shedId,String date);

    // 抽蛋数量
    Integer getTakeEggNum(Long userId, Long shedId,String date);

    // 照蛋数量
    Integer getLightEggNum(Long userId, Long shedId,String date);

    // 加仔数量
    Integer getAddCubNum(Long userId, Long shedId,String date, Integer type);

    // 异常数量
    Integer getErrorNum(Long userId, Long shedId,String date);

    // 空笼数量,不需要时间这歌条件
    @Select("SELECT COUNT(*) FROM pigeon_cage WHERE create_user_id = #{userId} AND shed_id = #{shedId} AND status = 0")
    Integer getEmptyCageNum(Long userId, Long shedId);

    // 非空笼数量,不需要时间这歌条件
    @Select("SELECT COUNT(*) FROM pigeon_cage WHERE create_user_id = #{userId} AND shed_id = #{shedId} AND status = 1")
    Integer getNotEmptyCageNum(Long userId, Long shedId);

    // 各类异常的数量
    List<Map<String,Object>> getErrorDataNum(Long userId, Long shedId,String date, String errorType);

    List<AppLayEggRecordEntity> get3EpochPigeonErrorDatas(Long userId, Long shedId);
}
