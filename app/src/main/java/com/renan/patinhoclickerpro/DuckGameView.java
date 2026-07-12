package com.renan.patinhoclickerpro;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.*;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class DuckGameView extends View {

    public interface AudioController {
        void setMusicVolume(float value);
    }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random random = new Random();
    private final SharedPreferences prefs;
    private final AudioController audioController;
    private final ToneGenerator tone = new ToneGenerator(AudioManager.STREAM_MUSIC, 35);

    private double duckets;
    private int clickLevel, pondLevel, studentLevel, parkLevel, smartLevel;
    private int feederLevel, luckyLevel, factoryLevel, megaLevel;
    private int selectedSkin, selectedScenario;
    private boolean[] skins = new boolean[6];
    private boolean[] scenarios = new boolean[5];

    private int language; // 0 pt, 1 en, 2 es
    private float musicVolume;
    private float effectsVolume;
    private int openMenu = 0; // 0 none, 1 settings, 2 skins, 3 scenarios, 4 missions, 5 events
    private int shopScroll = 0;
    private float bounce = 0f;
    private float time = 0f;
    private long lastFrame = SystemClock.elapsedRealtime();
    private long lastSave = lastFrame;

    private final RectF duckRect = new RectF();
    private final RectF settingsBtn = new RectF();
    private final RectF skinsBtn = new RectF();
    private final RectF missionBtn = new RectF();
    private final RectF scenarioBtn = new RectF();
    private final RectF eventBtn = new RectF();
    private final RectF closeModal = new RectF();
    private final RectF musicMinus = new RectF(), musicPlus = new RectF();
    private final RectF effectsMinus = new RectF(), effectsPlus = new RectF();
    private final RectF languageBtn = new RectF();

    private final List<RectF> shopRows = new ArrayList<>();
    private final List<Floating> floating = new ArrayList<>();

    private final String[][] T = {
            {"CONFIGURAÇÕES","AJUSTES","IDIOMA","MÚSICA","EFEITOS","FECHAR","ROUPAS","CENÁRIOS","MISSÕES","EVENTOS","PODER DO PATO","AUTO-PATO","JOVEM PATINHO","LAGO DOS PATOS","PATO ESTUDANTE","PARQUE DOS PATOS","PATO INTELIGENTE","ALIMENTADOR","SORTE DO PATO","FÁBRICA DE PATOS","MEGA LAGO","COMPRAR","EQUIPAR","SELECIONADO","GANHE PONTOS","TOQUE NO PATO","RECOMPENSA DIÁRIA","LOJA","META","Colete 5.000 duckets","Faça 100 cliques","Compre 3 melhorias","Evento de fim de semana","Ganhos em dobro por tempo limitado","Português","Inglês","Espanhol"},
            {"SETTINGS","OPTIONS","LANGUAGE","MUSIC","EFFECTS","CLOSE","SKINS","SCENARIOS","MISSIONS","EVENTS","DUCK POWER","AUTO-DUCKER","YOUNG DUCKLING","DUCK POND","ASPIRING DUCK","DUCK PARK","SMART DUCK","AUTO FEEDER","LUCKY QUACK","DUCK FACTORY","MEGA POND","BUY","EQUIP","SELECTED","EARN POINTS","TAP THE DUCK","DAILY REWARD","SHOP","GOAL","Collect 5,000 duckets","Make 100 taps","Buy 3 upgrades","Weekend event","Double earnings for a limited time","Portuguese","English","Spanish"},
            {"AJUSTES","OPCIONES","IDIOMA","MÚSICA","EFECTOS","CERRAR","ROPA","ESCENARIOS","MISIONES","EVENTOS","PODER DEL PATO","AUTO-PATO","PATITO JOVEN","ESTANQUE DE PATOS","PATO ESTUDIANTE","PARQUE DE PATOS","PATO INTELIGENTE","ALIMENTADOR","SUERTE DEL PATO","FÁBRICA DE PATOS","MEGA ESTANQUE","COMPRAR","EQUIPAR","SELECCIONADO","GANA PUNTOS","TOCA EL PATO","RECOMPENSA DIARIA","TIENDA","META","Consigue 5.000 monedas","Haz 100 toques","Compra 3 mejoras","Evento de fin de semana","Ganancias dobles por tiempo limitado","Portugués","Inglés","Español"}
    };

    public DuckGameView(Context context, AudioController controller) {
        super(context);
        audioController = controller;
        prefs = context.getSharedPreferences("patinho_pro_save", Context.MODE_PRIVATE);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        for (int i = 0; i < 10; i++) shopRows.add(new RectF());
        loadGame();
    }

    private String tr(int index) { return T[language][index]; }

    private void loadGame() {
        duckets = Double.longBitsToDouble(prefs.getLong("duckets", Double.doubleToLongBits(0)));
        clickLevel = prefs.getInt("clickLevel", 1);
        pondLevel = prefs.getInt("pondLevel", 0);
        studentLevel = prefs.getInt("studentLevel", 0);
        parkLevel = prefs.getInt("parkLevel", 0);
        smartLevel = prefs.getInt("smartLevel", 0);
        feederLevel = prefs.getInt("feederLevel", 0);
        luckyLevel = prefs.getInt("luckyLevel", 0);
        factoryLevel = prefs.getInt("factoryLevel", 0);
        megaLevel = prefs.getInt("megaLevel", 0);
        selectedSkin = prefs.getInt("skin", 0);
        selectedScenario = prefs.getInt("scenario", 0);
        language = prefs.getInt("language", 0);
        musicVolume = prefs.getFloat("musicVolume", 0.38f);
        effectsVolume = prefs.getFloat("effectsVolume", 0.45f);
        for (int i=0;i<skins.length;i++) skins[i] = prefs.getBoolean("skin_"+i, i==0);
        for (int i=0;i<scenarios.length;i++) scenarios[i] = prefs.getBoolean("scenario_"+i, i==0);

        long saved = prefs.getLong("savedAt", System.currentTimeMillis());
        long secs = Math.min(8*60*60, Math.max(0, (System.currentTimeMillis()-saved)/1000));
        duckets += getPerSecond()*secs;
    }

    public void saveGame() {
        SharedPreferences.Editor e = prefs.edit()
                .putLong("duckets", Double.doubleToLongBits(duckets))
                .putInt("clickLevel", clickLevel).putInt("pondLevel", pondLevel)
                .putInt("studentLevel", studentLevel).putInt("parkLevel", parkLevel)
                .putInt("smartLevel", smartLevel).putInt("feederLevel", feederLevel)
                .putInt("luckyLevel", luckyLevel).putInt("factoryLevel", factoryLevel)
                .putInt("megaLevel", megaLevel).putInt("skin", selectedSkin)
                .putInt("scenario", selectedScenario).putInt("language", language)
                .putFloat("musicVolume", musicVolume).putFloat("effectsVolume", effectsVolume)
                .putLong("savedAt", System.currentTimeMillis());
        for (int i=0;i<skins.length;i++) e.putBoolean("skin_"+i, skins[i]);
        for (int i=0;i<scenarios.length;i++) e.putBoolean("scenario_"+i, scenarios[i]);
        e.apply();
    }

    public float getSavedMusicVolume() { return musicVolume; }

    private double getClickPower() {
        return 1 + clickLevel*6 + studentLevel*60 + smartLevel*220 + luckyLevel*400;
    }
    private double getPerSecond() {
        return pondLevel*18 + parkLevel*120 + feederLevel*880 + factoryLevel*3500 + megaLevel*12000;
    }
    private double[] costs() {
        return new double[]{
                120*Math.pow(1.18,clickLevel),
                1200*Math.pow(1.20,pondLevel),
                7500*Math.pow(1.22,studentLevel),
                30000*Math.pow(1.23,parkLevel),
                75000*Math.pow(1.24,smartLevel),
                450000*Math.pow(1.25,feederLevel),
                900000*Math.pow(1.26,luckyLevel),
                2500000*Math.pow(1.28,factoryLevel),
                10000000*Math.pow(1.30,megaLevel)
        };
    }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        long now = SystemClock.elapsedRealtime();
        float dt = Math.min(.05f,(now-lastFrame)/1000f);
        lastFrame=now; time+=dt; bounce=Math.max(0,bounce-dt*4f);
        duckets += getPerSecond()*dt;
        if (now-lastSave>5000){saveGame();lastSave=now;}

        drawBackground(c);
        drawLeftMenu(c);
        drawTopStats(c);
        drawDuck(c);
        drawBoostStrip(c);
        drawShop(c);
        drawBottomNav(c);
        drawFloating(c,dt);
        if(openMenu!=0) drawModal(c);
        postInvalidateOnAnimation();
    }

    private void drawBackground(Canvas c) {
        int w=getWidth(),h=getHeight();
        int a,b;
        switch(selectedScenario){
            case 1: a=0xFF83DFFF;b=0xFFB5E877;break;
            case 2: a=0xFF72D5FF;b=0xFFF6D98D;break;
            case 3: a=0xFF251B4D;b=0xFF5A2D74;break;
            case 4: a=0xFFCDEFFF;b=0xFFF7FCFF;break;
            default:a=0xFFFFA126;b=0xFFFFB23B;
        }
        paint.setShader(new LinearGradient(0,0,w,h,a,b,Shader.TileMode.CLAMP));
        c.drawRect(0,0,w,h,paint);paint.setShader(null);
        int tile=Math.max(50,w/18);
        for(int y=0;y<h;y+=tile){
            for(int x=0;x<w;x+=tile){
                if(((x/tile)+(y/tile))%2==0){
                    paint.setColor(selectedScenario==3?0x182DCEFF:0x18FFFFFF);
                    c.drawRect(x,y,x+tile,y+tile,paint);
                }
            }
        }
        // floating tiny ducks
        for(int i=0;i<8;i++){
            float x=(float)((i*137+time*(18+i*2))%(w*.62f));
            float y=h*(.18f+.07f*(i%5));
            drawMiniDuck(c,x,y,10+(i%3)*2);
        }
    }

    private void panel(Canvas c, RectF r, int fill) {
        paint.setColor(fill);paint.setStyle(Paint.Style.FILL);
        paint.setShadowLayer(7,0,3,0x44000000);c.drawRoundRect(r,13,13,paint);paint.clearShadowLayer();
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(4);paint.setColor(0xFF181818);c.drawRoundRect(r,13,13,paint);paint.setStyle(Paint.Style.FILL);
    }

    private void label(Canvas c,String s,float x,float y,float size,int color,Paint.Align align){
        text.setTypeface(Typeface.create(Typeface.DEFAULT,Typeface.BOLD));text.setTextAlign(align);text.setTextSize(size);text.setColor(0xFF111111);
        text.setShadowLayer(5,0,0,0xFFFFFFFF);c.drawText(s,x,y,text);text.clearShadowLayer();text.setColor(color);
    }

    private void drawLeftMenu(Canvas c){
        float s=getHeight()*.085f,x=14,y=18,g=12;
        settingsBtn.set(x,y,x+s,y+s);skinsBtn.set(x,y+s+g,x+s,y+2*s+g);
        missionBtn.set(x,y+2*(s+g),x+s,y+3*s+2*g);
        scenarioBtn.set(x,y+3*(s+g),x+s,y+4*s+3*g);
        eventBtn.set(x,y+4*(s+g),x+s,y+5*s+4*g);
        RectF[] rs={settingsBtn,skinsBtn,missionBtn,scenarioBtn,eventBtn};
        String[] icons={"⚙","👕","✓","▣","★"};
        for(int i=0;i<rs.length;i++){panel(c,rs[i],0xFFF4F4F4);label(c,icons[i],rs[i].centerX(),rs[i].centerY()+s*.16f,s*.46f,0xFF111111,Paint.Align.CENTER);}
    }

    private void drawTopStats(Canvas c){
        float w=getWidth(),h=getHeight();
        label(c,"🦆  "+format(duckets)+" DUCKETS",w*.48f,h*.065f,h*.055f,0xFFFFFFFF,Paint.Align.CENTER);
        label(c,"☝  "+format(getClickPower())+" "+tr(10),w*.48f,h*.12f,h*.034f,0xFFFFFFFF,Paint.Align.CENTER);
        label(c,"🦆  "+format(getPerSecond())+"/SEC "+tr(11),w*.48f,h*.16f,h*.030f,0xFFFFFFFF,Paint.Align.CENTER);
    }

    private void drawDuck(Canvas c){
        float w=getWidth(),h=getHeight();
        float cx=w*.40f,cy=h*.49f-bounce*14,size=h*.30f;
        duckRect.set(cx-size*.65f,cy-size*.62f,cx+size*.70f,cy+size*.65f);
        paint.setColor(0x553A1F00);c.drawOval(cx-size*.5f,cy+size*.45f,cx+size*.5f,cy+size*.62f,paint);
        // body
        paint.setColor(0xFF181818);c.drawOval(cx-size*.46f,cy-size*.15f,cx+size*.40f,cy+size*.52f,paint);
        paint.setColor(selectedSkin==3?0xFFFFD04A:selectedSkin==4?0xFFBFD9EA:0xFFF4F4F4);
        c.drawOval(cx-size*.43f,cy-size*.12f,cx+size*.37f,cy+size*.48f,paint);
        // head
        paint.setColor(0xFF181818);c.drawCircle(cx+size*.18f,cy-size*.23f,size*.29f,paint);
        paint.setColor(selectedSkin==3?0xFFFFD04A:selectedSkin==4?0xFFBFD9EA:0xFFF4F4F4);
        c.drawCircle(cx+size*.18f,cy-size*.23f,size*.265f,paint);
        // beak
        paint.setColor(0xFF181818);c.drawOval(cx+size*.31f,cy-size*.22f,cx+size*.64f,cy-size*.05f,paint);
        paint.setColor(0xFFFF7F26);c.drawOval(cx+size*.33f,cy-size*.205f,cx+size*.62f,cy-size*.065f,paint);
        // eye
        paint.setColor(0xFF111111);c.drawCircle(cx+size*.22f,cy-size*.30f,size*.035f,paint);
        // wing line
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(5);paint.setColor(0xFF303030);c.drawArc(cx-size*.28f,cy-size*.03f,cx+size*.10f,cy+size*.32f,10,155,false,paint);paint.setStyle(Paint.Style.FILL);
        // legs
        paint.setColor(0xFF181818);c.drawRect(cx-size*.08f,cy+size*.42f,cx-size*.02f,cy+size*.62f,paint);c.drawRect(cx+size*.13f,cy+size*.42f,cx+size*.19f,cy+size*.62f,paint);
        paint.setColor(0xFFFF7F26);c.drawRect(cx-size*.06f,cy+size*.43f,cx-size*.025f,cy+size*.59f,paint);c.drawRect(cx+size*.145f,cy+size*.43f,cx+size*.18f,cy+size*.59f,paint);
        // skin accessory
        if(selectedSkin==1){paint.setColor(0xFFF26A92);c.drawCircle(cx-size*.02f,cy-size*.48f,size*.08f,paint);c.drawOval(cx-size*.20f,cy-size*.58f,cx-size*.02f,cy-size*.40f,paint);c.drawOval(cx-size*.02f,cy-size*.58f,cx+size*.16f,cy-size*.40f,paint);}
        if(selectedSkin==2){paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(6);paint.setColor(0xFF111111);c.drawCircle(cx+size*.14f,cy-size*.30f,size*.08f,paint);c.drawCircle(cx+size*.29f,cy-size*.30f,size*.08f,paint);c.drawLine(cx+size*.22f,cy-size*.30f,cx+size*.23f,cy-size*.30f,paint);paint.setStyle(Paint.Style.FILL);}
        if(selectedSkin==5){paint.setColor(0xFFE7F8FF);c.drawCircle(cx+size*.18f,cy-size*.23f,size*.33f,paint);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(5);paint.setColor(0xFF5EB8D9);c.drawCircle(cx+size*.18f,cy-size*.23f,size*.33f,paint);paint.setStyle(Paint.Style.FILL);}
        label(c,tr(25),cx,cy+size*.82f,h*.029f,0xFFFFFFFF,Paint.Align.CENTER);
    }

    private void drawMiniDuck(Canvas c,float x,float y,float s){
        paint.setColor(0xFF171717);c.drawOval(x-s,y-s*.55f,x+s,y+s*.55f,paint);
        paint.setColor(0xFFFFC63D);c.drawOval(x-s*.9f,y-s*.48f,x+s*.85f,y+s*.48f,paint);
        paint.setColor(0xFF171717);c.drawCircle(x+s*.38f,y-s*.32f,s*.35f,paint);
        paint.setColor(0xFFFFC63D);c.drawCircle(x+s*.38f,y-s*.32f,s*.29f,paint);
        paint.setColor(0xFFFF7F26);c.drawRect(x+s*.58f,y-s*.30f,x+s*.95f,y-s*.12f,paint);
    }

    private void drawBoostStrip(Canvas c){
        float w=getWidth(),h=getHeight();
        RectF r=new RectF(w*.17f,h*.72f,w*.69f,h*.86f);panel(c,r,0xFFF3F0E9);
        String[] a={"LUCKY DUCK","FEED FRENZY","QUACK STORM","GOLDEN HOUR"};
        String[] b={"+50% CLICK","x2 POWER","x3 AUTO","x2 EARNINGS"};
        for(int i=0;i<4;i++){
            float x=r.left+r.width()*(i+.5f)/4f;
            label(c,a[i],x,r.top+h*.035f,h*.021f,0xFF111111,Paint.Align.CENTER);
            label(c,b[i],x,r.top+h*.070f,h*.018f,0xFF333333,Paint.Align.CENTER);
            label(c,String.format(Locale.US,"%02d:%02d",9+i*7,45-i*5),x,r.bottom-h*.018f,h*.019f,0xFF287B25,Paint.Align.CENTER);
        }
    }

    private void drawShop(Canvas c){
        float w=getWidth(),h=getHeight();
        RectF shop=new RectF(w*.72f,h*.025f,w*.985f,h*.955f);panel(c,shop,0xFFF7F7F7);
        label(c,tr(27),shop.centerX(),shop.top+h*.045f,h*.032f,0xFF111111,Paint.Align.CENTER);
        String[] names={tr(12),tr(13),tr(14),tr(15),tr(16),tr(17),tr(18),tr(19),tr(20)};
        String[] effects={"+6/CLICK","+18/SEC","+60/CLICK","+120/SEC","+220/CLICK","+880/SEC","x2 COMBO","+3500/SEC","+12000/SEC"};
        int[] levels={clickLevel,pondLevel,studentLevel,parkLevel,smartLevel,feederLevel,luckyLevel,factoryLevel,megaLevel};
        double[] costs=costs();
        float top=shop.top+h*.07f,rowH=h*.085f,g=h*.012f;
        for(int i=0;i<9;i++){
            float y=top+(i-shopScroll)*(rowH+g);
            RectF rr=shopRows.get(i);
            rr.set(shop.left+w*.012f,y,shop.right-w*.012f,y+rowH);
            if(y+rowH<shop.top+h*.06f || y>shop.bottom-h*.02f) continue;
            panel(c,rr,0xFFEAEAEA);
            label(c,names[i],rr.left+w*.055f,rr.top+rowH*.34f,h*.023f,0xFF111111,Paint.Align.LEFT);
            label(c,effects[i],rr.left+w*.055f,rr.top+rowH*.70f,h*.019f,0xFF222222,Paint.Align.LEFT);
            label(c,String.valueOf(levels[i]),rr.right-w*.018f,rr.top+rowH*.28f,h*.020f,0xFF111111,Paint.Align.RIGHT);
            RectF buy=new RectF(rr.right-w*.085f,rr.centerY()-rowH*.23f,rr.right-w*.012f,rr.centerY()+rowH*.24f);
            paint.setColor(duckets>=costs[i]?0xFF79D44B:0xFFB6B6B6);c.drawRoundRect(buy,10,10,paint);
            paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(3);paint.setColor(0xFF181818);c.drawRoundRect(buy,10,10,paint);paint.setStyle(Paint.Style.FILL);
            label(c,format(costs[i]),buy.centerX(),buy.centerY()+h*.008f,h*.017f,0xFF111111,Paint.Align.CENTER);
        }
    }

    private void drawBottomNav(Canvas c){
        float w=getWidth(),h=getHeight();
        float y=h*.885f,s=h*.075f,g=w*.012f,x=w*.17f;
        String[] names={tr(6),tr(7),tr(8),tr(9)};
        for(int i=0;i<4;i++){
            RectF r=new RectF(x+i*(s*2.25f+g),y,x+i*(s*2.25f+g)+s*2.15f,y+s);
            panel(c,r,i==0?0xFFFFD06A:0xFFF0F0F0);
            label(c,names[i],r.centerX(),r.centerY()+h*.009f,h*.022f,0xFF111111,Paint.Align.CENTER);
        }
    }

    private void drawModal(Canvas c){
        float w=getWidth(),h=getHeight();
        paint.setColor(0x88000000);c.drawRect(0,0,w,h,paint);
        RectF m=new RectF(w*.23f,h*.15f,w*.70f,h*.84f);panel(c,m,0xFFF8F5EE);
        closeModal.set(m.right-w*.055f,m.top+h*.025f,m.right-w*.015f,m.top+h*.075f);
        panel(c,closeModal,0xFFFF8C66);label(c,"X",closeModal.centerX(),closeModal.centerY()+h*.012f,h*.035f,0xFF111111,Paint.Align.CENTER);

        if(openMenu==1) drawSettingsModal(c,m);
        else if(openMenu==2) drawCollectionModal(c,m,true);
        else if(openMenu==3) drawCollectionModal(c,m,false);
        else if(openMenu==4) drawMissionsModal(c,m);
        else drawEventsModal(c,m);
    }

    private void drawSettingsModal(Canvas c,RectF m){
        float w=getWidth(),h=getHeight();
        label(c,tr(0),m.centerX(),m.top+h*.07f,h*.042f,0xFF111111,Paint.Align.CENTER);
        float y=m.top+h*.17f;
        label(c,tr(2),m.left+w*.05f,y,h*.030f,0xFF111111,Paint.Align.LEFT);
        languageBtn.set(m.right-w*.20f,y-h*.04f,m.right-w*.04f,y+h*.02f);
        panel(c,languageBtn,0xFFE8E8E8);
        String ln=language==0?tr(33):language==1?tr(34):tr(35);
        label(c,ln,languageBtn.centerX(),languageBtn.centerY()+h*.010f,h*.024f,0xFF111111,Paint.Align.CENTER);

        y+=h*.15f;label(c,tr(3),m.left+w*.05f,y,h*.030f,0xFF111111,Paint.Align.LEFT);
        musicMinus.set(m.right-w*.20f,y-h*.04f,m.right-w*.15f,y+h*.02f);
        musicPlus.set(m.right-w*.06f,y-h*.04f,m.right-w*.01f,y+h*.02f);
        panel(c,musicMinus,0xFFE8E8E8);panel(c,musicPlus,0xFFE8E8E8);
        label(c,"−",musicMinus.centerX(),musicMinus.centerY()+h*.012f,h*.035f,0xFF111111,Paint.Align.CENTER);
        label(c,"+",musicPlus.centerX(),musicPlus.centerY()+h*.012f,h*.035f,0xFF111111,Paint.Align.CENTER);
        drawVolumeBar(c,m.right-w*.14f,y-h*.02f,w*.075f,musicVolume);

        y+=h*.15f;label(c,tr(4),m.left+w*.05f,y,h*.030f,0xFF111111,Paint.Align.LEFT);
        effectsMinus.set(m.right-w*.20f,y-h*.04f,m.right-w*.15f,y+h*.02f);
        effectsPlus.set(m.right-w*.06f,y-h*.04f,m.right-w*.01f,y+h*.02f);
        panel(c,effectsMinus,0xFFE8E8E8);panel(c,effectsPlus,0xFFE8E8E8);
        label(c,"−",effectsMinus.centerX(),effectsMinus.centerY()+h*.012f,h*.035f,0xFF111111,Paint.Align.CENTER);
        label(c,"+",effectsPlus.centerX(),effectsPlus.centerY()+h*.012f,h*.035f,0xFF111111,Paint.Align.CENTER);
        drawVolumeBar(c,m.right-w*.14f,y-h*.02f,w*.075f,effectsVolume);
    }

    private void drawVolumeBar(Canvas c,float x,float y,float width,float value){
        paint.setColor(0xFFC5C5C5);c.drawRoundRect(x,y,x+width,y+12,6,6,paint);
        paint.setColor(0xFF79D44B);c.drawRoundRect(x,y,x+width*value,y+12,6,6,paint);
    }

    private void drawCollectionModal(Canvas c,RectF m,boolean skinMode){
        float w=getWidth(),h=getHeight();
        label(c,skinMode?tr(6):tr(7),m.centerX(),m.top+h*.07f,h*.042f,0xFF111111,Paint.Align.CENTER);
        int count=skinMode?skins.length:scenarios.length;
        for(int i=0;i<count;i++){
            int col=i%3,row=i/3;
            RectF r=new RectF(m.left+w*(.035f+col*.14f),m.top+h*(.15f+row*.22f),m.left+w*(.15f+col*.14f),m.top+h*(.34f+row*.22f));
            panel(c,r,0xFFEAEAEA);
            String name=skinMode?new String[]{"Classic","Bow","Glasses","Golden","Armor","Space"}[i]:new String[]{"Orange","Farm","Beach","Neon","Snow"}[i];
            label(c,name,r.centerX(),r.top+h*.06f,h*.022f,0xFF111111,Paint.Align.CENTER);
            boolean owned=skinMode?skins[i]:scenarios[i];
            boolean selected=skinMode?selectedSkin==i:selectedScenario==i;
            double price=skinMode?new double[]{0,500,1800,7000,18000,45000}[i]:new double[]{0,2500,7000,18000,42000}[i];
            String action=selected?tr(23):owned?tr(22):tr(21)+" "+format(price);
            label(c,action,r.centerX(),r.bottom-h*.035f,h*.019f,selected?0xFF2D8B27:0xFF111111,Paint.Align.CENTER);
        }
    }

    private void drawMissionsModal(Canvas c,RectF m){
        float h=getHeight(),w=getWidth();
        label(c,tr(8),m.centerX(),m.top+h*.07f,h*.042f,0xFF111111,Paint.Align.CENTER);
        String[] ms={tr(29),tr(30),tr(31)};
        for(int i=0;i<3;i++){RectF r=new RectF(m.left+w*.04f,m.top+h*(.17f+i*.14f),m.right-w*.04f,m.top+h*(.27f+i*.14f));panel(c,r,0xFFEAEAEA);label(c,"✓  "+ms[i],r.left+w*.025f,r.centerY()+h*.01f,h*.025f,0xFF111111,Paint.Align.LEFT);}
    }

    private void drawEventsModal(Canvas c,RectF m){
        float h=getHeight(),w=getWidth();
        label(c,tr(9),m.centerX(),m.top+h*.07f,h*.042f,0xFF111111,Paint.Align.CENTER);
        RectF r=new RectF(m.left+w*.04f,m.top+h*.18f,m.right-w*.04f,m.top+h*.55f);panel(c,r,0xFFFFE2A2);
        label(c,tr(32),r.centerX(),r.top+h*.09f,h*.035f,0xFF111111,Paint.Align.CENTER);
        label(c,tr(33),r.centerX(),r.top+h*.18f,h*.024f,0xFF111111,Paint.Align.CENTER);
        label(c,"48:00:00",r.centerX(),r.bottom-h*.08f,h*.040f,0xFFB55322,Paint.Align.CENTER);
    }

    private void drawFloating(Canvas c,float dt){
        for(int i=floating.size()-1;i>=0;i--){
            Floating f=floating.get(i);f.life-=dt;f.y-=80*dt;
            text.setTypeface(Typeface.create(Typeface.DEFAULT,Typeface.BOLD));text.setTextAlign(Paint.Align.CENTER);text.setTextSize(getHeight()*.035f);text.setColor((f.color&0xFFFFFF)|((int)(255*Math.max(0,f.life))<<24));c.drawText(f.s,f.x,f.y,text);
            if(f.life<=0)floating.remove(i);
        }
    }

    private void tapDuck(float x,float y){
        double gain=getClickPower();
        duckets+=gain;bounce=1f;
        floating.add(new Floating("+"+format(gain),x,y,1f,0xFFFFF2A0));
        playEffect(ToneGenerator.TONE_PROP_BEEP,55);
    }

    private void playEffect(int toneType,int duration){
        if(effectsVolume>.01f) tone.startTone(toneType,duration);
    }

    private void buyUpgrade(int idx){
        double[] c=costs(); if(idx<0||idx>=c.length||duckets<c[idx]) return;
        duckets-=c[idx];
        switch(idx){case 0:clickLevel++;break;case 1:pondLevel++;break;case 2:studentLevel++;break;case 3:parkLevel++;break;case 4:smartLevel++;break;case 5:feederLevel++;break;case 6:luckyLevel++;break;case 7:factoryLevel++;break;case 8:megaLevel++;break;}
        playEffect(ToneGenerator.TONE_PROP_ACK,90);saveGame();
    }

    private void handleCollectionTap(float x,float y,boolean skinMode){
        float w=getWidth(),h=getHeight();
        RectF m=new RectF(w*.23f,h*.15f,w*.70f,h*.84f);
        int count=skinMode?skins.length:scenarios.length;
        for(int i=0;i<count;i++){
            int col=i%3,row=i/3;
            RectF r=new RectF(m.left+w*(.035f+col*.14f),m.top+h*(.15f+row*.22f),m.left+w*(.15f+col*.14f),m.top+h*(.34f+row*.22f));
            if(!r.contains(x,y))continue;
            boolean[] arr=skinMode?skins:scenarios;
            double price=skinMode?new double[]{0,500,1800,7000,18000,45000}[i]:new double[]{0,2500,7000,18000,42000}[i];
            if(arr[i]){if(skinMode)selectedSkin=i;else selectedScenario=i;}
            else if(duckets>=price){duckets-=price;arr[i]=true;if(skinMode)selectedSkin=i;else selectedScenario=i;playEffect(ToneGenerator.TONE_PROP_ACK,100);}
            saveGame();break;
        }
    }

    @Override public boolean onTouchEvent(MotionEvent e){
        if(e.getAction()!=MotionEvent.ACTION_UP)return true;
        float x=e.getX(),y=e.getY();

        if(openMenu!=0){
            if(closeModal.contains(x,y)){openMenu=0;return true;}
            if(openMenu==1){
                if(languageBtn.contains(x,y)){language=(language+1)%3;saveGame();}
                else if(musicMinus.contains(x,y)){musicVolume=Math.max(0,musicVolume-.1f);audioController.setMusicVolume(musicVolume);saveGame();}
                else if(musicPlus.contains(x,y)){musicVolume=Math.min(1,musicVolume+.1f);audioController.setMusicVolume(musicVolume);saveGame();}
                else if(effectsMinus.contains(x,y)){effectsVolume=Math.max(0,effectsVolume-.1f);saveGame();}
                else if(effectsPlus.contains(x,y)){effectsVolume=Math.min(1,effectsVolume+.1f);playEffect(ToneGenerator.TONE_PROP_BEEP,60);saveGame();}
            } else if(openMenu==2) handleCollectionTap(x,y,true);
            else if(openMenu==3) handleCollectionTap(x,y,false);
            return true;
        }

        if(settingsBtn.contains(x,y))openMenu=1;
        else if(skinsBtn.contains(x,y))openMenu=2;
        else if(missionBtn.contains(x,y))openMenu=4;
        else if(scenarioBtn.contains(x,y))openMenu=3;
        else if(eventBtn.contains(x,y))openMenu=5;
        else if(duckRect.contains(x,y))tapDuck(x,y);
        else {
            for(int i=0;i<shopRows.size();i++){
                RectF r=shopRows.get(i);
                if(r.contains(x,y)){buyUpgrade(i);break;}
            }
        }
        performClick();return true;
    }

    @Override public boolean performClick(){super.performClick();return true;}

    private String format(double v){
        if(v>=1_000_000_000)return String.format(Locale.US,"%.2fB",v/1_000_000_000d);
        if(v>=1_000_000)return String.format(Locale.US,"%.2fM",v/1_000_000d);
        if(v>=1_000)return String.format(Locale.US,"%.1fK",v/1_000d);
        return String.format(Locale.US,v>=100?"%.0f":"%.1f",v);
    }

    private static class Floating{
        String s;float x,y,life;int color;
        Floating(String s,float x,float y,float life,int color){this.s=s;this.x=x;this.y=y;this.life=life;this.color=color;}
    }
}
