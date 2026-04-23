package com.re.ss14b3;

import lombok.Data;
import org.springframework.data.annotation.Id;

@Entity
@Data
public class Product {
    @Id
    private Long id;
    private String name;
    private int stock;
}
