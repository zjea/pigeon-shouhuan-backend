package io.renren.modules.app.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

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
@TableName("pigeon_cage")
public class AppPigeonCageEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@TableId
	private Long id;
	/**
	 * 鸽笼编号
	 */
	private String cageCode;
	/**
	 * 状态（0：空笼，1：有鸽子）
	 */
	private Integer status;
	/**
	 * 基地ID
	 */
	private Long baseId;
	/**
	 * 鸽棚ID
	 */
	private Long shedId;
	/**
	 * 创建人ID
	 */
	private Long createUserId;
	/**
	 * 创建时间
	 */
	private Date createTime;
	/**
	 * 窝次
	 */
	private Integer epoch;
	/**
	 * 标签
	 */
	private String label;

	/**
	 * 基地名称
	 */
	@TableField(exist = false)
	private String baseName;
	/**
	 * 鸽棚编号
	 */
	@TableField(exist = false)
	private String shedCode;

}
