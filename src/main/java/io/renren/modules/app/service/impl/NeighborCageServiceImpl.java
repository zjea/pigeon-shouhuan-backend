package io.renren.modules.app.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.renren.modules.app.entity.NeighborCage;
import io.renren.modules.app.service.NeighborCageService;
import io.renren.modules.app.dao.NeighborCageDao;
import org.springframework.stereotype.Service;

/**
* @author lyj
* @description 针对表【neighbor_cage】的数据库操作Service实现
* @createDate 2025-06-03 17:40:06
*/
@Service("neighborCageService")
public class NeighborCageServiceImpl extends ServiceImpl<NeighborCageDao, NeighborCage>
    implements NeighborCageService{

}




