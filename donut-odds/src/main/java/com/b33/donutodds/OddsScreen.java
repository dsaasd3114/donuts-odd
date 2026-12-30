package com.b33.donutodds;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public class OddsScreen extends Screen {
    private String tab = "Tracker";
    private final List<String> log = new ArrayList<>();
    private TextFieldWidget amount, outcome, serverSeed, clientSeed, nonce, commit, kField;
    private String status = "Enter a bet amount and outcome to track it.";
    private double wins=0, losses=0, wagered=0, returned=0;
    protected OddsScreen() { super(Text.literal("Donut Odds Toolkit")); }
    @Override protected void init() { build(); }
    private void build() {
        clearChildren(); int cx=width/2;
        addDrawableChild(ButtonWidget.builder(Text.literal("Tracker"), b->{tab="Tracker";build();}).dimensions(cx-190,35,90,20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Analyzer"), b->{tab="Analyzer";build();}).dimensions(cx-95,35,90,20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Verifier"), b->{tab="Verifier";build();}).dimensions(cx,35,90,20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Help"), b->{tab="Help";build();}).dimensions(cx+95,35,90,20).build());
        if(tab.equals("Tracker")) {
            amount=field("Bet amount",cx-180,90,170); outcome=field("Returned amount (0 if lost)",cx+10,90,170);
            addDrawableChild(ButtonWidget.builder(Text.literal("Record bet"),b->record()).dimensions(cx-70,125,140,22).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Reset session"),b->{wins=losses=wagered=returned=0;log.clear();status="Session reset.";}).dimensions(cx-70,153,140,20).build());
        } else if(tab.equals("Analyzer")) {
            amount=field("Win probability % (0-100)",cx-180,90,170); outcome=field("Payout multiplier (e.g. 2)",cx+10,90,170);
            addDrawableChild(ButtonWidget.builder(Text.literal("Calculate expected value"),b->analyze()).dimensions(cx-105,125,210,22).build());
        } else if(tab.equals("Verifier")) {
            serverSeed=field("Server seed (hex)",cx-180,83,360); clientSeed=field("Client seed",cx-180,112,170); nonce=field("Nonce",cx+10,112,170); commit=field("Displayed SHA-256 commitment",cx-180,141,360); kField=field("k index (whole bet; starts at 0)",cx-180,170,170);
            addDrawableChild(ButtonWidget.builder(Text.literal("Verify commitment"),b->verifyCommit()).dimensions(cx-180,198,170,22).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Verify HMAC sample"),b->verifyHmac()).dimensions(cx+10,198,170,22).build());
        }
    }
    private TextFieldWidget field(String hint,int x,int y,int w){TextFieldWidget f=new TextFieldWidget(textRenderer,x,y,w,20,Text.literal(hint));f.setPlaceholder(Text.literal(hint).formatted(Formatting.GRAY));addDrawableChild(f);return f;}
    private void record(){try{double bet=Double.parseDouble(amount.getText()), ret=Double.parseDouble(outcome.getText());if(bet<=0||ret<0)throw new NumberFormatException();wagered+=bet;returned+=ret;if(ret>bet)wins++;else losses++;log.add(String.format("Bet %.2f → return %.2f",bet,ret));status=String.format("Recorded. Net: %.2f",returned-wagered);}catch(Exception e){status="Enter valid positive amounts.";}}
    private void analyze(){try{double p=Double.parseDouble(amount.getText())/100.0,m=Double.parseDouble(outcome.getText());if(p<0||p>1||m<=0)throw new NumberFormatException();double ev=p*m-1;status=String.format("Expected net per 1 unit wager: %+.4f (%+.2f%%). Break-even win chance: %.2f%%. This is math, not a prediction.",ev,ev*100,100.0/m);}catch(Exception e){status="Enter probability 0–100 and a positive total-return multiplier.";}}
    private byte[] hex(String s){return HexFormat.of().parseHex(s.trim());}
    private void verifyCommit(){try{byte[] digest=MessageDigest.getInstance("SHA-256").digest(serverSeed.getText().trim().toLowerCase().getBytes(StandardCharsets.UTF_8));String actual=HexFormat.of().formatHex(digest);status=actual.equalsIgnoreCase(commit.getText().trim())?"MATCH: SHA-256(UTF-8 seed-hex text) equals commitment.":"NO MATCH: commitment differs from SHA-256(UTF-8 seed-hex text).";}catch(Exception e){status="Invalid input. Enter a 64-character hex seed and SHA-256 commitment.";}}
    private void verifyHmac(){try{byte[] key=hex(serverSeed.getText());String msg=clientSeed.getText()+":"+Long.parseLong(nonce.getText().trim())+":"+Long.parseLong(kField.getText().trim());Mac mac=Mac.getInstance("HmacSHA256");mac.init(new SecretKeySpec(key,"HmacSHA256"));byte[] digest=mac.doFinal(msg.getBytes(StandardCharsets.UTF_8));long n=((digest[0]&255L)<<24)|((digest[1]&255L)<<16)|((digest[2]&255L)<<8)|(digest[3]&255L);status=String.format("HMAC-SHA256 sample: %s | first uint32 (big-endian): %d. Compare with the game's published algorithm.",HexFormat.of().formatHex(digest),n);}catch(Exception e){status="Invalid input. Server seed must be hex; nonce must be an integer.";}}
    @Override public void render(DrawContext ctx,int mouseX,int mouseY,float delta){renderBackground(ctx,mouseX,mouseY,delta);ctx.drawCenteredTextWithShadow(textRenderer,title,width/2,12,0xFFFFFF);ctx.drawCenteredTextWithShadow(textRenderer,"Donut Odds Toolkit  •  Client-side only  •  Press O to open",width/2,22,0xA78BFA);super.render(ctx,mouseX,mouseY,delta);int y=215;
        if(tab.equals("Tracker")){ctx.drawTextWithShadow(textRenderer,String.format("Wins: %.0f   Losses: %.0f   Wagered: %.2f   Returned: %.2f   Net: %+.2f",wins,losses,wagered,returned,returned-wagered),width/2-190,y,0xFFFFFF);}
        ctx.drawCenteredTextWithShadow(textRenderer,status,width/2,250,0xFFD166);
        if(tab.equals("Help")){ctx.drawCenteredTextWithShadow(textRenderer,"O opens this screen. Tracker data is session-only in this build.",width/2,90,0xFFFFFF);ctx.drawCenteredTextWithShadow(textRenderer,"Analyzer uses your supplied probability and total-return multiplier.",width/2,108,0xFFFFFF);ctx.drawCenteredTextWithShadow(textRenderer,"Commitment hashes the 64-char seed hex text; HMAC key uses decoded seed bytes.",width/2,126,0xFFFFFF);ctx.drawCenteredTextWithShadow(textRenderer,"HMAC message: clientSeed:nonce:k (k continues across the entire bet).",width/2,144,0xFFFFFF);ctx.drawCenteredTextWithShadow(textRenderer,"No prediction can know future random outcomes.",width/2,162,0xFFFFFF);}
        int ly=275;for(int i=Math.max(0,log.size()-4);i<log.size();i++){ctx.drawCenteredTextWithShadow(textRenderer,log.get(i),width/2,ly,0xCCCCCC);ly+=13;}
    }
    @Override public boolean shouldPause(){return false;}
}
