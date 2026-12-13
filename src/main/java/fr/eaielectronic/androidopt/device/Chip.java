package fr.eaielectronic.androidopt.device;

import java.util.List;

public record Chip(String id, String name, List<String> keywords, int renderDistance, String bigCoresMask) {
    public static final Chip GENERIC = new Chip("generic", "Generic ARM64", List.of(), 6, "f0");
}
