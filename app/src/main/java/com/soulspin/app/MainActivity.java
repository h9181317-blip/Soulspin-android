package com.soulspin.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Typeface;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.media.AudioTrack;
import android.media.AudioFormat;
import android.os.SystemClock;
import android.animation.ValueAnimator;
import android.widget.FrameLayout;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private static final int BG=0xFF090B1D, GOLD=0xFFFFD36A, AQUA=0xFF70E4DD, LAV=0xFFB5A1FF;
    private static final int[] SYMBOL_COLORS={0xFFFFD34E,0xFFFFE7A0,0xFF71C8FF,0xFFFF6B8A,0xFFFFD166,0xFFB5A1FF,0xFFFFA95E,0xFF7DE6D2};
    private static final String[] SYMBOLS={"☯","ॐ","✺","☸","☥","☾","✧","🪷"};
    private static final String[] NAMES={"Yin & Yang","Om","Sacred Sun","Dharma Wheel","Ankh of Life","Moon Wisdom","Star of Wonder","Lotus"};
    private static final int[] MULT={10,8,7,6,5,4,3,2};
    private static final int[][] LINES={
        {0,0,0,0,0},{1,1,1,1,1},{2,2,2,2,2},{3,3,3,3,3},
        {0,1,2,1,0},{3,2,1,2,3},{1,0,1,2,1},{2,3,2,1,2},
        {0,0,1,0,0},{3,3,2,3,3},{1,2,3,2,1},{2,1,0,1,2},
        {0,1,1,1,0},{3,2,2,2,3},{1,1,2,1,1},{2,2,1,2,2},
        {0,1,0,1,0},{3,2,3,2,3},{1,2,1,2,1},{2,1,2,1,2}
    };
    private SharedPreferences prefs;
    private LinearLayout content;
    private TextView balanceView, statusView, levelView, statsView, winBanner, marqueeView;
    private TextView[][] cells=new TextView[4][5];
    private Button spinButton;
    private int bet=10;
    private boolean spinning=false;
    private final Random random=new Random();
    private final android.os.Handler audioHandler=new android.os.Handler();

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs=getSharedPreferences("soulspin_slots",MODE_PRIVATE);
        showGame();
    }
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable panel(int a,int b,int stroke){
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{a,b});
        d.setCornerRadius(dp(18)); d.setStroke(dp(1),stroke); return d;
    }
    private TextView label(String value,int size,int color,boolean bold){
        TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);
        t.setGravity(Gravity.CENTER);t.setPadding(dp(4),dp(5),dp(4),dp(5));
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;
    }
    private void add(LinearLayout parent,View child,int height,int top){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,height<0?height:dp(height));
        p.topMargin=dp(top);parent.addView(child,p);
    }
    private LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    private LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setGravity(Gravity.CENTER);return l;}
    private Button actionButton(String text,boolean primary,Runnable action){
        Button b=new Button(this);b.setText(text);b.setAllCaps(false);b.setTextSize(15);
        b.setTextColor(primary?0xFF21162D:0xFFFFE9B4);
        b.setBackground(panel(primary?GOLD:0xFF1B2850,primary?0xFFFFE7A5:0xFF59649B,0x665D6AA0));
        b.setOnClickListener(v->action.run());return b;
    }
    private void card(String title,String body){
        LinearLayout c=vertical();c.setPadding(dp(12),dp(10),dp(12),dp(10));
        c.setBackground(panel(0xFF202D57,0xFF111A38,0x665D6AA0));
        add(c,label(title,13,GOLD,true),-2,0);add(c,label(body,13,0xFFE8EDFA,false),-2,4);
        add(content,c,-2,10);
    }
    private int coins(){return prefs.getInt("coins",1000);}
    private void setCoins(int n){prefs.edit().putInt("coins",n).apply();if(balanceView!=null)balanceView.setText("✦  "+n+" COSMIC COINS");}
    private void showGame(){
        FrameLayout root=new FrameLayout(this);
        GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xFF321342,0xFF080D25,0xFF172D52,0xFF24123A});
        root.setBackground(bg);
        root.addView(new SpiritualBackdrop(),new FrameLayout.LayoutParams(-1,-1));
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);
        content=vertical();content.setPadding(dp(14),dp(10),dp(14),dp(18));scroll.addView(content);
        root.addView(scroll,new FrameLayout.LayoutParams(-1,-1));
        add(content,label("✦  S O U L S P I N  ✦",27,GOLD,true),-2,12);
        add(content,label("☯  THE INNER COSMOS  ☯",11,AQUA,true),-2,0);
        add(content,label("✧  ॐ  ☸  🪷  ☯  ☾  ✺  ॐ  ✧",19,GOLD,true),-2,5);
        add(content,label("Wisdom in every symbol • wonder in every spin",13,0xFFC6CDEA,false),-2,2);
        balanceView=label("✦  "+coins()+" COSMIC COINS",21,GOLD,true);add(content,balanceView,-2,12);
        levelView=label("",13,AQUA,true);add(content,levelView,-2,2);
        updateLevel();
        buildReels();
        statusView=label("Choose your bet, then spin. All 20 paylines are active.",13,0xFFE8EDFA,false);
        add(content,statusView,-2,10);
        addBetControls();
        spinButton=actionButton("✧  SPIN THE COSMOS  ✧",true,this::spin);add(content,spinButton,58,12);
        statsView=label("",12,0xFFC5CBE5,false);add(content,statsView,-2,8);updateStats();
        add(content,actionButton("✧  DAILY COSMIC GIFT  +100",false,this::claimDaily),48,10);
        card("HOW TO PLAY","Choose a coin bet and spin. Every spin plays all 20 paylines across the 5 reels and 4 rows. Matching symbols must begin on the left and continue across adjacent reels.");
        card("SYMBOLS OF WISDOM","Yin & Yang 10× • Om 8× • Sacred Sun 7× • Dharma Wheel 6× • Ankh of Life 5× • Moon Wisdom 4× • Star of Wonder 3× • Lotus 2×. Three, four, or five matching symbols pay the listed multiplier.");
        card("VIRTUAL PLAY ONLY","Coins are entertainment points with no cash value. They cannot be purchased, transferred, exchanged, or redeemed for prizes.");
        setContentView(root);
    }
    private void buildReels(){
        LinearLayout frame=vertical();frame.setPadding(dp(5),dp(8),dp(5),dp(8));
        frame.setBackground(panel(0xFF49336D,0xFF15152F,0xFFBFA6FF));frame.setElevation(dp(8));
        marqueeView=label("☯  ॐ  ✧  SACRED SYMBOLS  ✧  ॐ  ☯",15,GOLD,true);
        add(frame,marqueeView,-2,0);
        for(int r=0;r<4;r++){
            LinearLayout line=horizontal();
            for(int c=0;c<5;c++){
                int symbol=random.nextInt(SYMBOLS.length);
                TextView cell=label(SYMBOLS[symbol],27,SYMBOL_COLORS[symbol],true);
                cell.setBackground(panel(0xFF30365F,0xFF10172D,0xFF9E8BCE));
                cell.setShadowLayer(dp(12),0,0,SYMBOL_COLORS[symbol]);
                LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(54),1);
                p.setMargins(dp(2),dp(3),dp(2),dp(3));line.addView(cell,p);cells[r][c]=cell;
            }
            frame.addView(line,new LinearLayout.LayoutParams(-1,-2));
        }
        add(content,frame,-2,10);
    }
    private void addBetControls(){
        add(content,label("BET PER SPIN",12,AQUA,true),-2,12);
        LinearLayout choices=horizontal();
        int[] bets={10,25,50,100};
        for(int value:bets){
            Button b=actionButton(value+"",value==bet,()->{
                if(spinning)return;bet=value;showGame();
            });
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(44),1);
            p.setMargins(dp(3),0,dp(3),0);choices.addView(b,p);
        }
        add(content,choices,48,4);
    }
    private void updateLevel(){
        int xp=prefs.getInt("xp",0),level=1+xp/250;
        if(levelView!=null)levelView.setText("✧  LEVEL "+level+"   •   "+(xp%250)+"/250 SPIRIT XP");
    }
    private void updateStats(){
        int played=prefs.getInt("played",0),wins=prefs.getInt("wins",0),earned=prefs.getInt("earned",0);
        if(statsView!=null)statsView.setText("SPINS  "+played+"     WINS  "+wins+"     COINS EARNED  "+earned);
    }
    private void claimDaily(){
        String day=new SimpleDateFormat("yyyyMMdd",Locale.US).format(new Date());
        if(day.equals(prefs.getString("daily",""))){statusView.setText("Your daily cosmic gift has already been claimed. Come back tomorrow.");return;}
        setCoins(coins()+100);prefs.edit().putString("daily",day).apply();
        statusView.setText("✦ A gift from the cosmos: 100 coins added!");
    }
    private void spin(){
        if(spinning)return;
        int startCoins=coins();
        if(startCoins<bet){statusView.setText("Not enough coins for that bet. Claim your daily gift or choose a smaller bet.");return;}
        spinning=true;spinButton.setEnabled(false);setCoins(startCoins-bet);
        statusView.setText("The reels are gathering momentum...");
        if(marqueeView!=null){marqueeView.setText("✦  THE COSMOS IS IN MOTION  ✦");marqueeView.setShadowLayer(dp(16),0,0,GOLD);}
        final int[][] result=new int[4][5];
        for(int r=0;r<4;r++)for(int c=0;c<5;c++)result[r][c]=random.nextInt(SYMBOLS.length);
        // Each reel now has its own continuous vertical roll and its own deceleration.
        playSynth(0,2450,0);
        for(int column=0;column<5;column++){
            final int reel=column;
            content.postDelayed(()->rollReel(result,reel,0),column*165L);
        }
    }
    private void rollReel(int[][] result,int column,int tick){
        // One smooth, frame-driven reel animation: fast at first, then a long natural ease-out.
        final long duration=1500L+column*95L;
        final long[] lastSwap={0L};
        ValueAnimator reel=ValueAnimator.ofFloat(0f,1f);
        reel.setDuration(duration);
        reel.setInterpolator(new DecelerateInterpolator(2.15f));
        reel.addUpdateListener(animation->{
            float progress=(Float)animation.getAnimatedValue();
            long now=SystemClock.elapsedRealtime();
            long interval=(long)(34+progress*95);
            if(now-lastSwap[0]>=interval){
                lastSwap[0]=now;
                for(int r=0;r<4;r++){
                    TextView cell=cells[r][column];
                    cell.setText(SYMBOLS[random.nextInt(SYMBOLS.length)]);
                    cell.setRotation((random.nextFloat()-.5f)*(1.8f-progress*1.5f));
                    cell.setTranslationY(-dp(5+(1-progress)*8));
                    cell.setAlpha(.78f+.22f*progress);
                }
            }
            float pulse=(float)Math.sin(progress*Math.PI*10)*(1-progress);
            for(int r=0;r<4;r++)cells[r][column].setTranslationY(-dp(5*(1-progress))+dp(pulse*2));
        });
        reel.addListener(new android.animation.AnimatorListenerAdapter(){
            @Override public void onAnimationEnd(android.animation.Animator animation){
                for(int r=0;r<4;r++){
                    TextView cell=cells[r][column];
                    cell.setText(SYMBOLS[result[r][column]]);
                    cell.setRotation(0);cell.setTranslationY(0);cell.setAlpha(1f);
                    cell.setBackground(panel(0xFF514078,0xFF171B3A,column%2==0?0xFFFFD36A:0xFF70E4DD));
                    cell.animate().scaleY(1.10f).scaleX(1.04f).setDuration(110)
                        .withEndAction(()->cell.animate().scaleY(1f).scaleX(1f).setDuration(150).start()).start();
                }
                // Each reel gets a distinct, warm resonant stop instead of a stock beep.
                playSynth(1,430,column);
                if(marqueeView!=null)marqueeView.setText("✦  REEL "+(column+1)+"  ✦");
                if(column==4)content.postDelayed(()->settle(result),220);
            }
        });
        reel.start();
    }
    private void playSynth(int kind,int duration,int variation){
        // Original synthesized audio: soft filtered rolling texture, bell-like reel stops,
        // and a layered harmonic bloom for wins. No generic system tones.
        new Thread(()->{
            final int rate=44100, count=rate*duration/1000;
            short[] pcm=new short[count];
            double phase=0,phase2=0,phase3=0;
            Random noise=new Random(0x51A7L+variation+SystemClock.elapsedRealtime());
            for(int i=0;i<count;i++){
                double t=(double)i/rate, p=(double)i/count, sample=0;
                if(kind==0){
                    double glide=92+145*Math.sin(p*Math.PI*.78)+34*Math.sin(p* Math.PI*5);
                    phase+=2*Math.PI*glide/rate;
                    phase2+=2*Math.PI*(glide*1.503)/rate;
                    double envelope=Math.min(1,t/.16)*Math.min(1,(duration/1000.0-t)/.24);
                    double grit=(noise.nextDouble()*2-1)*(.025+.025*Math.sin(p*Math.PI*18));
                    sample=(Math.sin(phase)*.105+Math.sin(phase2)*.035+grit)*Math.max(0,envelope);
                }else if(kind==1){
                    double base=440*Math.pow(2,variation*.055);
                    phase+=2*Math.PI*base/rate;phase2+=2*Math.PI*(base*2.01)/rate;phase3+=2*Math.PI*(base*3.98)/rate;
                    double attack=Math.min(1,t/.012),decay=Math.exp(-t*5.2);
                    sample=(Math.sin(phase)*.19+Math.sin(phase2)*.075+Math.sin(phase3)*.025)*attack*decay;
                }else{
                    double base=392+variation*18;
                    phase+=2*Math.PI*base/rate;phase2+=2*Math.PI*(base*1.25)/rate;phase3+=2*Math.PI*(base*1.5)/rate;
                    double attack=Math.min(1,t/.08),release=Math.min(1,(duration/1000.0-t)/.32);
                    double swell=.72+.28*Math.sin(p*Math.PI);
                    sample=(Math.sin(phase)*.15+Math.sin(phase2)*.09+Math.sin(phase3)*.06)*attack*Math.max(0,release)*swell;
                }
                pcm[i]=(short)(Math.max(-.85,Math.min(.85,sample))*32767);
            }
            AudioTrack track=null;
            try{
                track=new AudioTrack(android.media.AudioAttributes.Builder().setUsage(android.media.AudioAttributes.USAGE_GAME)
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION).build(),
                    new AudioFormat.Builder().setSampleRate(rate).setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build(),pcm.length*2,AudioTrack.MODE_STATIC,AudioTrack.AUDIO_SESSION_ID_GENERATE);
                track.write(pcm,0,pcm.length);track.play();
                Thread.sleep(duration+90L);
            }catch(Exception ignored){}finally{if(track!=null){try{track.stop();}catch(Exception ignored){}track.release();}}
        },"SoulSpin-Audio").start();
    }
    private void settle(int[][] grid){
        int payout=0,hitLines=0;boolean[][] lit=new boolean[4][5];
        for(int[] line:LINES){
            int symbol=grid[line[0]][0],count=1;
            while(count<5&&grid[line[count]][count]==symbol)count++;
            if(count>=3){
                int multiplier=MULT[symbol]*(count==3?1:(count==4?3:8));
                payout+=bet*multiplier;hitLines++;
                for(int c=0;c<count;c++)lit[line[c]][c]=true;
            }
        }
        for(int r=0;r<4;r++)for(int c=0;c<5;c++)if(lit[r][c]){
            TextView cell=cells[r][c];cell.setBackground(panel(0xFF8B65B8,0xFF39265C,GOLD));
            cell.setShadowLayer(dp(22),0,0,GOLD);
            cell.animate().scaleX(1.28f).scaleY(1.28f).alpha(.72f).setDuration(190)
                .withEndAction(()->cell.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(240).start()).start();
        }
        int total=coins()+payout,played=prefs.getInt("played",0)+1;
        int wins=prefs.getInt("wins",0)+(payout>0?1:0),earned=prefs.getInt("earned",0)+payout;
        prefs.edit().putInt("played",played).putInt("wins",wins).putInt("earned",earned)
            .putInt("xp",prefs.getInt("xp",0)+10+(payout>0?15:0)).apply();
        setCoins(total);updateLevel();updateStats();
        if(payout>0){
            if(hitLines>=4){
                playSynth(2,1450,2);
            }else{
                playSynth(2,980,0);
            }
            if(marqueeView!=null){marqueeView.setText("✦  COSMIC JACKPOT ENERGY  ✦");marqueeView.setTextColor(GOLD);marqueeView.setShadowLayer(dp(18),0,0,0xFFFFB84D);}
            statusView.setText("✧ SACRED ALIGNMENT!  "+hitLines+" lines connected. You won "+payout+" coins! ✧");
            if(winBanner==null){
                winBanner=label("",22,GOLD,true);
                winBanner.setBackground(panel(0xFF5A2D54,0xFF24152F,0xFFFFD36A));
                add(content,winBanner,62,8);
            }
            winBanner.setText("✦  BIG WIN!  "+payout+" COINS  ✦");
            winBanner.setShadowLayer(dp(16),0,0,0xFFFFB84D);
            winBanner.setScaleX(.9f);winBanner.setScaleY(.9f);winBanner.setAlpha(.5f);
            winBanner.animate().alpha(1f).scaleX(1.08f).scaleY(1.08f).setDuration(450).withEndAction(
                ()->winBanner.animate().scaleX(1f).scaleY(1f).setDuration(180).start()).start();
        }else {
            if(marqueeView!=null){marqueeView.setText("✦  THE REELS REST  ✦");marqueeView.setAlpha(1f);}
            statusView.setText("The symbols drift apart. Breathe, reflect, and spin again when ready.");
            if(winBanner!=null)winBanner.setText("✧  THE COSMOS AWAITS YOUR NEXT SPIN  ✧");
        }
        spinning=false;spinButton.setEnabled(true);
    }
    private class SpiritualBackdrop extends View {
        private final Paint p=new Paint(3);
        SpiritualBackdrop(){super(MainActivity.this);setLayerType(View.LAYER_TYPE_SOFTWARE,null);}
        @Override protected void onDraw(Canvas canvas){
            super.onDraw(canvas);
            float w=getWidth(),h=getHeight(),cx=w*.5f,cy=h*.43f;
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1));p.setColor(0x269E8BCE);
            float radius=Math.min(w,h)*.34f;
            for(int n=1;n<=7;n++)canvas.drawCircle(cx,cy,radius*n/7f,p);
            for(int n=0;n<24;n++){
                double a=Math.PI*2*n/24.0;
                float x=(float)(cx+Math.cos(a)*radius),y=(float)(cy+Math.sin(a)*radius);
                canvas.drawLine(cx,cy,x,y,p);
                double b=a+Math.PI/12;
                canvas.drawLine(x,y,(float)(cx+Math.cos(b)*radius),(float)(cy+Math.sin(b)*radius),p);
            }
            p.setStyle(Paint.Style.FILL);p.setColor(0x1FFFFFFF);
            for(int n=0;n<42;n++){
                float x=(n*83%Math.max(1,(int)w)),y=(n*137%Math.max(1,(int)h));
                canvas.drawCircle(x,y,dp(n%3==0?1.8f:1f),p);
            }
            p.setStyle(Paint.Style.STROKE);p.setColor(0x189FE6DD);p.setStrokeWidth(dp(2));
            canvas.drawCircle(cx,cy,radius*1.12f,p);canvas.drawCircle(cx,cy,radius*1.2f,p);
        }
    }
}
