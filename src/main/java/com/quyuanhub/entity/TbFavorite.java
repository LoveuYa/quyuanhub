package com.quyuanhub.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * @TableName tb_favorite
 */
@TableName(value ="tb_favorite")
@Data
public class TbFavorite {
    private Long id;

    private Long userId;

    private Long contentId;

    private String contentType;

    private Date createTime;
}