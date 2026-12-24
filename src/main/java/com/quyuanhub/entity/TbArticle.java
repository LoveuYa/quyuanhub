package com.quyuanhub.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@TableName(value ="tb_article")
@Data
public class TbArticle {
    private Long id;
    private String title;
    private String summary;
    private String content;
    private String coverUrl;
    private Integer categoryId;
    private String author;
    private Integer viewCount;
    private Integer status;
    private Date createTime;
    private Date updateTime;

    // 非数据库字段，用于显示分类名称
    @TableField(exist = false)
    private String categoryName;

}