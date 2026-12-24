package com.quyuanhub.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * @TableName tb_reply
 */
@TableName(value ="tb_reply")
@Data
public class TbReply {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String content;

    private Long postId;

    private Long userId;

    private Long parentId;

    private Integer likeCount;

    private Integer status;

    private Date createTime;

    @TableField(exist = false)
    private String authorName;

    @TableField(exist = false)
    private Integer floor;
}