package com.example.unistayy;

import java.io.Serializable;

public class Accommodation implements Serializable {

    public int id;
    public String name;
    public String location;
    public String roomType;
    public int price;
    public String description;
    public String facilities;
    public String availability;
    public String landlordName;
    public String landlordPhone;

    // NEW: Accommodation image path
    public String imagePath;

    // Updated constructor
    public Accommodation(
            int id,
            String name,
            String location,
            String roomType,
            int price,
            String description,
            String facilities,
            String availability,
            String landlordName,
            String landlordPhone,
            String imagePath) {

        this.id = id;
        this.name = name;
        this.location = location;
        this.roomType = roomType;
        this.price = price;
        this.description = description;
        this.facilities = facilities;
        this.availability = availability;
        this.landlordName = landlordName;
        this.landlordPhone = landlordPhone;
        this.imagePath = imagePath;
    }

    // Keep old constructor for existing Java code
    public Accommodation(
            int id,
            String name,
            String location,
            String roomType,
            int price,
            String description,
            String facilities,
            String availability,
            String landlordName,
            String landlordPhone) {

        this(id, name, location, roomType, price, description,
                facilities, availability, landlordName,
                landlordPhone, null);
    }
}
