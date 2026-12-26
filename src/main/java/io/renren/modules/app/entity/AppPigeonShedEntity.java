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
@TableName("pigeon_shed")
public class AppPigeonShedEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@TableId
	private Long id;
	/**
	 * 编号
	 */
	private String code;
	/**
	 * 鸽笼数量
	 */
	private Integer cageNumber;
	/**
	 * 鸽笼行数
	 */
	private Integer cageRows;
	/**
	 * 鸽笼列数
	 */
	private Integer cageColumns;
	/**
	 * 基地ID
	 */
	private Long baseId;
	/**
	 * 创建时间
	 */
	private Date createTime;
	/**
	 * 创建人ID
	 */
	private Long createUserId;

	/**
	 * 基地名称
	 */
	@TableField(exist = false)
	private String baseName;

}
