package com.book.store.entity;

import lombok.Data;

import java.util.Date;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 书籍表
 */
@Data
@ApiModel(value = "书籍表")
public class Books {

    /**
     * 主键
     */
    @ApiModelProperty(value = "主键")
    private Long id;

    /**
     * 书名
     */
    @ApiModelProperty(value = "书名")
    private String name;

    /**
     * 作者
     */
    @ApiModelProperty(value = "作者")
    private String author;

    /**
     * 书籍类型
     */
    @ApiModelProperty(value = "书籍类型")
    private String type;

    /**
     * 价格
     */
    @ApiModelProperty(value = "价格")
    private Double price;

    /**
     * 历史价格
     */
    @ApiModelProperty(value = "历史价格")
    private Double historyPrice;

    /**
     * 封面url
     */
    @ApiModelProperty(value = "封面url")
    private String cover;

    /**
     * 书籍开本
     */
    @ApiModelProperty(value = "书籍开本")
    private String folio;

    /**
     * 简介
     */
    @ApiModelProperty(value = "简介")
    private String introduction;

    /**
     * 库存
     */
    @ApiModelProperty(value = "库存")
    private Integer stock;

    /**
     * 书籍编码
     */
    @ApiModelProperty(value = "书籍编码")
    private String code;

    /**
     * 创建时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 创建用户
     */
    @ApiModelProperty(value = "创建用户")
    private Long createUserId;

    /**
     * 更新时间
     */
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

    /**
     * 更新用户
     */
    @ApiModelProperty(value = "更新用户")
    private Long updateUserId;

    /**
     * 是否已删除
     */
    @ApiModelProperty(value = "是否已删除")
    private Boolean deleted;

    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String remark;
}
