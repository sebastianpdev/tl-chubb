package com.northgate.policies.rating;

import java.math.BigDecimal;

public enum BusinessType {
    OFFICE("1.20"),
    RETAIL_SHOP("2.10"),
    RESTAURANT("3.40"),
    WORKSHOP("4.50");

    private final BigDecimal ratePerThousand;

    BusinessType(String ratePerThousand) {
        this.ratePerThousand = new BigDecimal(ratePerThousand);
    }

    public BigDecimal ratePerThousand() {
        return ratePerThousand;
    }
}
