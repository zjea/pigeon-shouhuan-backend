package io.renren.modules.app.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.renren.modules.app.entity.LayEggRecord;
import io.renren.modules.app.entity.vo.NewPigeonErrorVo;
import io.renren.modules.app.entity.vo.PigeonErrorVo;

import java.util.List;

/**
* @author lyj
* @description 针对表【lay_egg_record】的数据库操作Service
* @createDate 2025-03-27 21:19:22
*/
public interface LayEggRecordService extends IService<LayEggRecord> {

    List<NewPigeonErrorVo> get3EpochPigeonErrorDatas(Long shedId, Integer cageNumMode);
}
