package com.austinwing.mcaibuild;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.world.Heightmap;

public final class NavigationScreen extends Screen {
    private TextFieldWidget x, z;
    private String report = "Terrain preview not sampled.";
    public NavigationScreen() { super(Text.literal("Navigation and terrain")); }
    @Override protected void init() {
        int w = Math.min(240, width - 20), l = (width-w)/2;
        x = new TextFieldWidget(textRenderer,l,32,w/2-3,20,Text.literal("Target X"));
        z = new TextFieldWidget(textRenderer,l+w/2+3,32,w/2-3,20,Text.literal("Target Z"));
        if (client.player != null) {
            x.setText(Integer.toString(client.player.getBlockX()));
            z.setText(Integer.toString(client.player.getBlockZ()));
        }
        addDrawableChild(x); addDrawableChild(z);
        addDrawableChild(ButtonWidget.builder(Text.literal("Arm heading assist"), b -> {
            try {
                int tx = Integer.parseInt(x.getText()), tz = Integer.parseInt(z.getText());
                if (Math.abs((long)tx)>29999984 || Math.abs((long)tz)>29999984) throw new NumberFormatException();
                NavigationClient.start(client,tx,tz);
                if (client.isInSingleplayer() && client.player != null && client.player.isGliding()) close();
            } catch (NumberFormatException e) { NavigationClient.stop("Invalid coordinates"); }
        }).dimensions(l,58,w,20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Disengage"), b -> NavigationClient.stop("Stopped manually")).dimensions(l,82,w,20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Sample current chunk terrain"), b -> sample()).dimensions(l,106,w,20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> client.setScreen(new BuildDashboardScreen())).dimensions(l,height-28,w,20).build());
    }
    private void sample() {
        if (client.world == null || client.player == null || !client.isInSingleplayer()) {
            report = "Terrain preview requires singleplayer."; return;
        }
        int cx = client.player.getBlockX() >> 4, cz = client.player.getBlockZ() >> 4;
        if (!client.world.isChunkLoaded(cx,cz)) { report = "Chunk not loaded."; return; }
        int min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
        for (int i=0;i<16;i+=4) for(int j=0;j<16;j+=4) {
            int y = client.world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,cx*16+i,cz*16+j);
            min = Math.min(min,y); max = Math.max(max,y);
        }
        report = "Surface relief: " + (max-min) + " blocks (16 samples)";
    }
    @Override public void render(DrawContext c,int mx,int my,float delta) {
        c.fill(0,0,width,height,0xEE15191F);
        c.drawCenteredTextWithShadow(textRenderer,"ELYTRA | TERRAIN PREVIEW",width/2,8,0xFF9FD5FF);
        c.drawCenteredTextWithShadow(textRenderer,"Target X / Z",width/2,21,0xFFFFFFFF);
        c.drawCenteredTextWithShadow(textRenderer,textRenderer.trimToWidth(NavigationClient.status(),width-12),width/2,132,0xFFFFFFFF);
        c.drawCenteredTextWithShadow(textRenderer,textRenderer.trimToWidth(report,width-12),width/2,144,0xFFFFFFFF);
        super.render(c,mx,my,delta);
    }
    @Override public boolean shouldPause() { return false; }
}
