package com.cms.entity.enums;

/**
 * The category of the parcel being shipped. Used together with weight to
 * determine the shipping price (replaces the old plain "fragile" flag as the
 * primary price driver, while still implying fragility for FRAGILE_GLASSWARE).
 */
public enum ProductType {
    DOCUMENTS,
    CLOTHING,
    ELECTRONICS,
    FOOD,
    FRAGILE_GLASSWARE,
    OTHER
}
