package controllers;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import models.Shipment;

public class ShipmentController {

    public Set<Shipment> filterAndOrderShipments(
            List<Shipment> shipments,
            double minimumVolume) {
        Comparator<Shipment> comparator = (a, b) -> {
            int volCmp = Double.compare(b.getDimensions().getVolume(), a.getDimensions().getVolume());
            if (volCmp != 0)
                return volCmp;
            return a.getTrackingCode().compareToIgnoreCase(b.getTrackingCode());
        };

        Set<Shipment> result = new TreeSet<>(comparator);

        for (Shipment s : shipments) {
            if (s.getDimensions().getVolume() >= minimumVolume) {
                result.add(s);
            }
        }
        return result;
    }

    public List<Shipment> classifyAndExtractShipments(
            List<Shipment> shipments,
            String requestedCategory) {
        Comparator<Shipment> comparator = (a, b) -> {
            int prioCmp = Integer.compare(b.getPriority(), a.getPriority());
            if (prioCmp != 0)
                return prioCmp;
            return a.getTrackingCode().compareToIgnoreCase(b.getTrackingCode());
        };

        Map<String, Set<Shipment>> classified = new TreeMap<>();
        classified.put("BULKY", new TreeSet<>(comparator));
        classified.put("LIGHT", new TreeSet<>(comparator));
        classified.put("REGULAR", new TreeSet<>(comparator));

        for (Shipment s : shipments) {
            classified.get(categoryOf(s)).add(s);
        }

        List<Shipment> extracted = new ArrayList<>();
        if (requestedCategory == null) {
            return extracted;
        }

        String key = requestedCategory.trim().toUpperCase();
        Set<Shipment> group = classified.get(key);
        if (group == null) {
            return extracted;
        }

        extracted.addAll(group);
        return extracted;
    }

    private String categoryOf(Shipment s) {
        double volume = s.getDimensions().getVolume();
        double weight = s.getDimensions().getWeight();
        if (volume >= 120000 || weight >= 25)
            return "BULKY";
        if (volume >= 30000)
            return "REGULAR";
        return "LIGHT";
    }
}