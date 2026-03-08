package com.example.earthquake.entity;

import java.time.LocalDate;
import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 
 * </p>
 *
 * @author GGBond
 * @since 2025-04-14
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class EqData implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private LocalDate time;

    private Double longitude;

    private Double latitude;

    private Integer depth;

    private String eqType;

    private Double magnitude;

    private String location;

    private String eventType;


}
