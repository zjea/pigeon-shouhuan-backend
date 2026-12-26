package io.renren.modules.app.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.renren.modules.app.entity.Do.LayEggRecordDo;
import io.renren.modules.app.entity.LayEggRecord;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
* @author lyj
* @description 针对表【lay_egg_record】的数据库操作Mapper
* @createDate 2025-03-27 21:19:22
* @Entity generator.domain.LayEggRecord
*/
@Mapper
public interface LayEggRecordDao extends BaseMapper<LayEggRecord> {

    List<LayEggRecordDo> get3EpochPigeonErrorDatas(Long shedId, Integer cageNumMode);
}




