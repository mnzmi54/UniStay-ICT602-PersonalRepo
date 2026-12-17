
package com.example.unistayy;

import java.util.ArrayList;

public class AccommodationData {

    public static ArrayList<Accommodation> getListings() {

        ArrayList<Accommodation> listings = new ArrayList<>();

        listings.add(new Accommodation(
                1,
                "Cozy Student Room",
                "Section 7, Shah Alam",
                "Single Room",
                350,
                "A comfortable student room located near UiTM Shah Alam. " +
                        "Suitable for students looking for affordable accommodation.",
                "WiFi, Study Table, Wardrobe, Shared Kitchen",
                "Available",
                "Sample Landlord",
                "60123456789"
        ));

        listings.add(new Accommodation(
                2,
                "Vista Residence",
                "Section 13, Shah Alam",
                "Shared Room",
                550,
                "A shared accommodation option with convenient access " +
                        "to shops and public facilities.",
                "WiFi, Swimming Pool, Parking, Security",
                "Available",
                "Sample Landlord",
                "60123456789"
        ));

        listings.add(new Accommodation(
                3,
                "Section 7 Apartment",
                "Section 7, Shah Alam",
                "Private Room",
                450,
                "A private room in a student-friendly residential area.",
                "WiFi, Laundry, Study Table, Kitchen",
                "Available",
                "Sample Landlord",
                "60123456789"
        ));

        listings.add(new Accommodation(
                4,
                "i-City Studio Apartment",
                "i-City, Shah Alam",
                "Studio",
                700,
                "A studio-style accommodation with convenient " +
                        "access to nearby commercial facilities.",
                "WiFi, Air Conditioning, Parking, Security",
                "Available",
                "Sample Landlord",
                "60123456789"
        ));

        listings.add(new Accommodation(
                5,
                "Budget Student House",
                "Section 2, Shah Alam",
                "Single Room",
                300,
                "An affordable room option for students seeking " +
                        "a budget-friendly place to stay.",
                "Study Table, Wardrobe, Shared Kitchen",
                "Available",
                "Sample Landlord",
                "60123456789"
        ));

        return listings;
    }
}

