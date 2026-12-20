package com.austinwing.mcaibuild;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import java.util.List;

public final class BuildDashboardScreen extends Screen {
    private String category = "All";
    private int page = 0;
    private boolean help = false;
    private int left, top, panelWidth, panelHeight;
    public BuildDashboardScreen() { super(Text.literal("AI Build V2")); }

    @Override protected void init() {
        panelWidth = Math.min(560, width - 16);
        panelHeight = Math.min(340, height - 16);
        left = (width - panelWidth) / 2;
        top = (height - panelHeight) / 2;
        String[] categories = {"All", "Builder", "Planning", "World"};
        int tabWidth = (panelWidth - 24) / 4;
        for (int i = 0; i < categories.length; i++) {
            String tab = categories[i];
            addDrawableChild(ButtonWidget.builder(Text.literal(tab), b -> {
                category = tab; page = 0; clearAndInit();
            }).dimensions(left + 8 + i * tabWidth, top + 58, tabWidth - 3, 20).build());
        }
        List<ModuleCatalog.Module> modules = ModuleCatalog.search(category, "");
        int rows = Math.max(1, (panelHeight - 116) / 24);
        int pages = Math.max(1, (modules.size() + rows - 1) / rows);
        page = Math.min(page, pages - 1);
        for (int i = 0; i < rows && page * rows + i < modules.size(); i++) {
            ModuleCatalog.Module module = modules.get(page * rows + i);
            addDrawableChild(ButtonWidget.builder(Text.literal(module.name()), b -> {
                if (help) client.setScreen(new ModuleHelpScreen(this, module));
                else activate(module.name());
            }).dimensions(left + 10, top + 82 + i * 24, panelWidth - 20, 20).build());
        }
        int w = (panelWidth - 24) / 4;
        int y = top + panelHeight - 26;
        addDrawableChild(ButtonWidget.builder(Text.literal("Previous"), b -> {
            page = Math.max(0, page - 1); clearAndInit();
        }).dimensions(left + 8, y, w - 3, 20).build()).active = page > 0;
        addDrawableChild(ButtonWidget.builder(Text.literal("Next"), b -> {
            page++; clearAndInit();
        }).dimensions(left + 8 + w, y, w - 3, 20).build()).active = page + 1 < pages;
        addDrawableChild(ButtonWidget.builder(Text.literal(help ? "Help: ON" : "Help: OFF"), b -> {
            help = !help; clearAndInit();
        }).dimensions(left + 8 + 2*w, y, w - 3, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> close())
            .dimensions(left + 8 + 3*w, y, w - 3, 20).build());
    }

    private void activate(String name) {
        switch (name) {
            case "Load newest schematic" -> SchematicBuilderClient.dashboardLoadLatest();
            case "Start / Resume" -> SchematicBuilderClient.dashboardStart();
            case "Pause / Resume" -> SchematicBuilderClient.dashboardPause();
            case "Repair missing blocks" -> SchematicBuilderClient.dashboardRepair();
            case "Stop build" -> SchematicBuilderClient.dashboardStop();
            case "Rotate 90°" -> SchematicBuilderClient.dashboardRotate();
            case "Layer mode" -> SchematicBuilderClient.dashboardToggleLayerMode();
            case "Toggle 3D preview" -> SchematicBuilderClient.dashboardTogglePreview();
            case "Materials + storage" -> SchematicBuilderClient.dashboardOpenMaterials();
            case "Selection analyzer" -> client.setScreen(new SelectionAnalyzerScreen());
            case "Redstone detector" -> SchematicBuilderClient.openRedstoneDetector();
            case "Navigation + terrain" -> client.setScreen(new NavigationScreen());
            case "World Intel" -> SchematicBuilderClient.openWorldIntel();
        }
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0xA0000000);
        context.fill(left, top, left + panelWidth, top + panelHeight, 0xEE15191F);
        context.fill(left, top, left + panelWidth, top + 2, 0xFF55B7FF);
        context.drawCenteredTextWithShadow(textRenderer, "AI BUILD V2 | " + category, width / 2, top + 8, 0xFFFFFFFF);
        context.drawTextWithShadow(textRenderer, textRenderer.trimToWidth("Schematic: " + SchematicBuilderClient.dashboardSchematicName(), panelWidth - 20), left + 10, top + 23, 0xFFE3EAF2);
        context.drawTextWithShadow(textRenderer, textRenderer.trimToWidth("Status: " + SchematicBuilderClient.dashboardStatus(), panelWidth - 20), left + 10, top + 35, 0xFFB8C7D9);
        context.drawTextWithShadow(textRenderer, textRenderer.trimToWidth("Progress: " + SchematicBuilderClient.dashboardProgress(), panelWidth - 20), left + 10, top + 47, 0xFF9FD5FF);
        super.render(context, mouseX, mouseY, delta);
    }
    @Override public boolean shouldPause() { return false; }

    private static final class ModuleHelpScreen extends Screen {
        private final Screen parent;
        private final ModuleCatalog.Module module;
        ModuleHelpScreen(Screen parent, ModuleCatalog.Module module) {
            super(Text.literal(module.name())); this.parent = parent; this.module = module;
        }
        @Override protected void init() {
            addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> close())
                .dimensions(width / 2 - 50, height - 32, 100, 20).build());
        }
        @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            context.fill(0, 0, width, height, 0xEE15191F);
            context.drawCenteredTextWithShadow(textRenderer, module.name(), width / 2, 20, 0xFF9FD5FF);
            context.drawCenteredTextWithShadow(textRenderer, textRenderer.trimToWidth(module.help(), width - 20), width / 2, 44, 0xFFFFFFFF);
            super.render(context, mouseX, mouseY, delta);
        }
        @Override public void close() { client.setScreen(parent); }
        @Override public boolean shouldPause() { return false; }
    }
}
