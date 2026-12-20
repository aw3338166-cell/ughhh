package com.austinwing.mcaibuild;

import java.util.List;
import java.util.Locale;

public final class ModuleCatalog {
    private ModuleCatalog() {}
    public record Module(String category, String name, String help) {}
    public static final List<Module> MODULES = List.of(
        new Module("Builder", "Load newest schematic", "Load the latest schematic (F6)."),
        new Module("Builder", "Start / Resume", "Start or resume building (F7)."),
        new Module("Builder", "Pause / Resume", "Pause or resume building (F8)."),
        new Module("Builder", "Repair missing blocks", "Repair missing schematic blocks."),
        new Module("Builder", "Stop build", "Stop building (F9)."),
        new Module("Builder", "Rotate 90°", "Rotate the schematic (R)."),
        new Module("Builder", "Layer mode", "Toggle layer mode (L)."),
        new Module("Builder", "Toggle 3D preview", "Toggle schematic preview (G)."),
        new Module("Planning", "Materials + storage", "Review building materials (M)."),
        new Module("Planning", "Selection analyzer", "Mark corners with J and K; open with N."),
        new Module("World", "Redstone detector", "Inspect redstone in permitted worlds (O)."),
        new Module("World", "Navigation + terrain", "Singleplayer heading assist and local surface preview."),
        new Module("World", "World Intel", "Open existing world tools (P).")
    );
    public static List<Module> search(String category, String query) {
        String q = query.strip().toLowerCase(Locale.ROOT);
        return MODULES.stream().filter(m -> category.equals("All") || m.category().equals(category))
            .filter(m -> (m.name()+" "+m.help()).toLowerCase(Locale.ROOT).contains(q)).toList();
    }
}
