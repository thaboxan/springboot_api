package com.enviro.assessment.junior.thabo.entity;

/**
 * Categorises an investment product; RETIREMENT_ANNUITY and PRESERVATION_FUND
 * are subject to the retirement age withdrawal rule.
 */
public enum ProductType {
    RETIREMENT_ANNUITY(true),
    PRESERVATION_FUND(true),
    UNIT_TRUST(false),
    ENDOWMENT(false),
    TAX_FREE_SAVINGS(false);

    private final boolean retirementProduct;

    ProductType(boolean retirementProduct) {
        this.retirementProduct = retirementProduct;
    }

    public boolean isRetirementProduct() {
        return retirementProduct;
    }
}
