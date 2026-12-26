package io.renren.modules.app.service;

import com.baomidou.mybatisplus.extension.service.IService;
import io.renren.modules.app.entity.AppPigeonCageEntity;
import io.renren.modules.app.form.BreedPigeonElimination;

import java.util.List;

public interface AppPigeonCageService extends IService<AppPigeonCageEntity> {

    // 更具创建人id和鸽棚id查询所有鸽笼的种鸽淘汰列表
    List<BreedPigeonElimination> getBreedPigeonEliminationList(Long userId,Long shedId);
}
