package guat.lxy.smarshop.entity;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class Product implements Serializable {
    private Integer id;
    private String name;
    private String photoUrl;
    private BigDecimal price;
    private String descp;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate releaseDate;

    private Integer catId;
    private String categoryName;
}
