package com.book.store.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 订单表
 */
@Data
@ApiModel(value = "订单表")
public class Order {

    /**
     * 主键
     */
    @ApiModelProperty(value = "主键")
    private Long id;

    /**
     * 订单编号
     */
    @ApiModelProperty(value = "订单编号")
    private String orderNo;

    /**
     * 书籍id
     */
    @ApiModelProperty(value = "书籍id")
    private Long bookId;

    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id")
    private Long uid;

    /**
     * 订单状态
     */
    @ApiModelProperty(value = "订单状态")
    private Integer orderStatus;

    /**
     * 支付金额
     */
    @ApiModelProperty(value = "支付金额")
    private Double payment;

    /**
     * 下单数量
     */
    @ApiModelProperty(value = "下单数量")
    private Integer orderNumber;

    /**
     * 收货人姓名
     */
    @ApiModelProperty(value = "收货人姓名")
    private String nickname;

    /**
     * 收获地址
     */
    @ApiModelProperty(value = "收获地址")
    private String address;

    /**
     * 手机号码
     */
    @ApiModelProperty(value = "手机号码")
    private String phone;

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

    /**
     * 书籍
     */
    @ApiModelProperty(value = "书籍")
    private Books books;
}
