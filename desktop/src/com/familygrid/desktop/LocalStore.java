package com.familygrid.desktop;

import java.util.ArrayList;
import java.util.List;

/**
 * Local in-memory store for Desktop FamilyGrid CRUD screens (Members, Measurements,
 * Brands, Sizes, Purchases, and Preferences).
 */
public final class LocalStore {

    public static final class Member {
        public String name, relationship, ageOrDob, notes;
        public Member(String name, String relationship, String ageOrDob, String notes) {
            this.name = name;
            this.relationship = relationship;
            this.ageOrDob = ageOrDob;
            this.notes = notes;
        }
    }

    public static final class Measurement {
        public String member, name, value, unit, date, notes;
        public Measurement(String member, String name, String value, String unit, String date, String notes) {
            this.member = member;
            this.name = name;
            this.value = value;
            this.unit = unit;
            this.date = date;
            this.notes = notes;
        }
    }

    public static final class Brand {
        public String name, category, notes;
        public Brand(String name, String category, String notes) {
            this.name = name;
            this.category = category;
            this.notes = notes;
        }
    }

    public static final class SizeEntry {
        public String member, brand, type, size, measurement, date, notes;
        public SizeEntry(String member, String brand, String type, String size, String measurement, String date, String notes) {
            this.member = member;
            this.brand = brand;
            this.type = type;
            this.size = size;
            this.measurement = measurement;
            this.date = date;
            this.notes = notes;
        }
    }

    public static final class Purchase {
        public String member, brand, item, size, price, date, notes;
        public Purchase(String member, String brand, String item, String size, String price, String date, String notes) {
            this.member = member;
            this.brand = brand;
            this.item = item;
            this.size = size;
            this.price = price;
            this.date = date;
            this.notes = notes;
        }
    }

    public final List<Member> members = new ArrayList<>();
    public final List<Measurement> measurements = new ArrayList<>();
    public final List<Brand> brands = new ArrayList<>();
    public final List<SizeEntry> sizes = new ArrayList<>();
    public final List<Purchase> purchases = new ArrayList<>();

    public String defaultUnit = "cm";
    public boolean notificationsEnabled = true;

    public void clearAll() {
        members.clear();
        measurements.clear();
        brands.clear();
        sizes.clear();
        purchases.clear();
    }
}
