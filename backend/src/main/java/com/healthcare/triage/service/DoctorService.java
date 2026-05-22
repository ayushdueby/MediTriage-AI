package com.healthcare.triage.service;

import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class DoctorService {

    public Map<String, String> getNearbyDoctors(String specialty, Double lat, Double lng) {
        String encodedSpecialty = specialty.replace(" ", "+");
        String googleMapsUrl = String.format(
                "https://www.google.com/maps/search/%s+near+%s,%s",
                encodedSpecialty, lat, lng);
        String embedQuery = String.format("%s+near+%s,%s", encodedSpecialty, lat, lng);
        String searchQuery = String.format("%s near %s,%s", specialty, lat, lng);

        Map<String, String> result = new HashMap<>();
        result.put("specialty", specialty);
        result.put("searchQuery", searchQuery);
        result.put("googleMapsUrl", googleMapsUrl);
        result.put("googleMapsEmbedQuery", embedQuery);
        return result;
    }
}
