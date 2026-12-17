package com.progolf.sim.economy;

/** Approved catalogue sectors; independent of legacy SponsorIndustry and sporting enums. */
public enum CommercialSector {
    GOLF_EQUIPMENT("01-golf-equipment"), APPAREL("02-sportswear-apparel"),
    AUTOMOTIVE("03-automotive"), FINANCIAL_SERVICES("04-financial-services"),
    LUXURY("05-luxury-goods-timepieces"), TRAVEL("06-travel-hospitality"),
    TECHNOLOGY("07-technology-telecommunications"), FOOD_BEVERAGES("08-food-beverages"),
    INDUSTRIAL_ENERGY("09-industrial-energy");

    private final String id;
    CommercialSector(String id) { this.id = id; }
    public String id() { return id; }
    public static CommercialSector fromId(String id) {
        for (var sector : values()) if (sector.id.equals(id)) return sector;
        throw new IllegalArgumentException("Unknown commercial sector: " + id);
    }
}
