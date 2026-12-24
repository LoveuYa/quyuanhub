package com.quyuanhub.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * @TableName tb_resource
 */
@TableName(value ="tb_resource")
@Data
public class TbResource {
    private Long id;

    private String name;

    private String description;

    private String fileUrl;

    private Long fileSize;

    private String fileType;

    private Integer categoryId;

    private Integer downloadCount;

    private Integer status;

    private Date createTime;

    private Date updateTime;

    // 在 TbResource.java 中添加
    @TableField(exist = false)
    private String fileSizeStr;  // 格式化后的文件大小

    @TableField(exist = false)
    private String fileFormat;   // 文件格式（大写）

    @TableField(exist = false)
    private String fileIcon;     // 文件图标类名
}