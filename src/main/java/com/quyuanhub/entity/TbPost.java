package com.quyuanhub.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * @TableName tb_post
 */
@TableName(value ="tb_post")
@Data
public class TbPost {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String title;

    private String content;

    private Long userId;

    private Integer viewCount;

    private Integer likeCount;

    private Integer replyCount;

    private Integer isTop;

    private Integer status;

    private Date createTime;

    private Date updateTime;

    // 在 TbPost.java 中添加
    @TableField(exist = false)
    private String authorName;        // 作者名称

    @TableField(exist = false)
    private String lastReplyUserName; // 最后回复用户

    @TableField(exist = false)
    private Date lastReplyTime;       // 最后回复时间


}