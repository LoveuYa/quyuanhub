package com.quyuanhub.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * @TableName tb_history
 */
@TableName(value ="tb_history")
@Data
public class TbHistory {
    private Long id;

    private Long userId;

    private Long contentId;

    private String contentType;

    private Date createTime;
}