package com.quyuanhub.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * @TableName tb_category_video
 */
@TableName(value ="tb_category_video")
@Data
public class TbCategoryVideo {
    private Integer id;

    private String name;

    private Integer sortOrder;

    private Date createTime;
}