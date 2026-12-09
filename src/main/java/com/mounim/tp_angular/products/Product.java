package com.mounim.tp_angular.products;

import java.math.BigDecimal;

public record Product(long id, String name, BigDecimal price, boolean selected) {
}
