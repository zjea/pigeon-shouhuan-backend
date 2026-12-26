package io.renren.modules.app.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * 
 * 
 * @author chenshun
 * @email sunlightcs@gmail.com
 * @date 2024-05-25 21:29:18
 */
@Data
@TableName("lay_egg_record")
public class AppLayEggRecordEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键下单记录id
	 */
	@TableId
	private Long id;
	/**
	 * 鸽笼ID
	 */
	private Long cageId;
	/**
	 * 下蛋日期
	 */
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	@JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
	private Date date;
	/**
	 * 窝次
	 */
	private Integer epoch;
	/**
	 * 鸽笼编号
	 */
	private String cageCode;
	/**
	 * 创建人ID
	 */
	private Long createUserId;
	/**
	 * 创建时间
	 */
	private Date createTime;
	/**
	 * 留窝或抽蛋
	 * 0：留窝
	 * 1：抽蛋
	 */
	private Integer pumpingEgg;
	/**
	 * 照蛋，1表示照蛋，只有留窝才能进行照蛋，
	 */
	private Integer lightEgg;
	/**
	 * 加仔，1表示加仔，只有留窝才能进行加仔
	 */
	private Integer addChild;
	/**
	 * 异常信息
	 */
	private String abnormal;
}
