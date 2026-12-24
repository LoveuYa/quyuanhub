package com.quyuanhub.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@TableName(value ="tb_video")
@Data
public class TbVideo {
    private Long id;
    private String title;
    private String description;
    private String coverUrl;
    private String videoUrl;
    private Integer categoryId;
    private Integer duration;
    private Integer playCount;
    private Integer status;
    private Date createTime;
    private Date updateTime;

    // 非数据库字段，用于前端显示格式化时长
    @TableField(exist = false)
    private String durationStr;

    @TableField(exist = false)
    private String categoryName;  // 分类名称
}