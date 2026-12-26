package io.renren.modules.app.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import io.renren.modules.app.entity.AppPigeonCageEntity;
import io.renren.modules.app.form.BreedPigeonElimination;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AppPigeonCageDao extends BaseMapper<AppPigeonCageEntity> {


    @Select(
            "SELECT p.id," +
                    "p.cage_code," +
                    "p.status, " +
                    "(SELECT COUNT(*) FROM lay_egg_record l WHERE l.date >= DATE_SUB(CURDATE(), INTERVAL 2 MONTH) AND l.cage_id = p.id AND l.light_egg = 3) AS conditionOne," +
                    "(SELECT COUNT(*) FROM lay_egg_record l WHERE l.date >= DATE_SUB(CURDATE(), INTERVAL 2 MONTH) AND l.cage_id = p.id AND l.light_egg = 2) AS conditionTwo," +
                    "p.epoch AS conditionThree " +
                    "FROM pigeon_cage p " +
                    "WHERE p.create_user_id = #{userId} " +
                    "AND p.shed_id = #{shedId} "

    )
    List<BreedPigeonElimination> getBreedPigeonEliminations(Long userId, Long shedId);
}
