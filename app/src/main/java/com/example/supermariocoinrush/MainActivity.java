package com.example.supermariocoinrush;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.graphics.Typeface;
import android.os.SystemClock;
import java.util.ArrayList;
import java.util.Random;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        Window w = getWindow();
        w.setStatusBarColor(Color.rgb(20, 54, 105));
        w.setNavigationBarColor(Color.rgb(20, 54, 105));
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(new GameView());
    }

    private class GameView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Random random = new Random();
        private final ArrayList<Coin> coins = new ArrayList<>();
        private float heroX = 0, heroY, heroW = 54, heroH = 68;
        private float moveDir = 0;
        private int score = 0, level = 1;
        private float fallSpeed = 250f;
        private long lastFrame = 0;
        private boolean ready = false;
        private final float[] cloudX = new float[5];
        private final float[] cloudY = new float[5];

        GameView() {
            super(MainActivity.this);
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
            for (int i=0;i<5;i++) {
                cloudX[i] = random.nextInt(500);
                cloudY[i] = 90 + random.nextInt(430);
            }
            for (int i=0;i<5;i++) spawnCoin();
        }

        private void color(int c) { p.setColor(c); p.setShader(null); p.setStyle(Paint.Style.FILL); }
        private void rect(Canvas c, float l,float t,float r,float b,int col,float rad) {
            color(col); c.drawRoundRect(l,t,r,b,rad,rad,p);
        }
        private void circle(Canvas c,float x,float y,float r,int col) {
            color(col); c.drawCircle(x,y,r,p);
        }
        private void text(Canvas c,String s,float x,float y,float size,int col,boolean bold) {
            color(col); p.setTextSize(size); p.setTypeface(bold?Typeface.create("sans-serif",Typeface.BOLD):Typeface.create("sans-serif",Typeface.NORMAL));
            c.drawText(s,x,y,p);
        }
        private void spawnCoin() {
            Coin coin = new Coin();
            coin.x = 28 + random.nextFloat() * Math.max(1,getWidth()-56);
            coin.y = -30 - random.nextInt(650);
            coin.r = 15;
            coins.add(coin);
        }

        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w=getWidth(), h=getHeight();
            if (!ready) {
                heroX=w/2f; heroY=h-180; ready=true;
            }
            long now=SystemClock.uptimeMillis();
            float dt=lastFrame==0?0.016f:Math.min(0.04f,(now-lastFrame)/1000f);
            lastFrame=now;
            update(dt,w,h);
            drawWorld(c,w,h);
            postInvalidateDelayed(16);
        }

        private void update(float dt,float w,float h) {
            heroX += moveDir * 360f * dt;
            heroX = Math.max(heroW/2+8,Math.min(w-heroW/2-8,heroX));
            for (Coin coin:coins) {
                coin.y += fallSpeed*dt;
                if (coin.y > h+25) resetCoin(coin);
                float dx=coin.x-heroX, dy=coin.y-(heroY-heroH*0.25f);
                if (dx*dx+dy*dy < 42*42) {
                    score++;
                    if (score%10==0) { level++; fallSpeed += 65f; }
                    resetCoin(coin);
                }
            }
        }
        private void resetCoin(Coin coin) {
            coin.x=25+random.nextFloat()*Math.max(1,getWidth()-50);
            coin.y=-25-random.nextInt(260);
        }

        private void drawWorld(Canvas c,float w,float h) {
            p.setShader(new LinearGradient(0,0,0,h,Color.rgb(62,166,245),Color.rgb(190,232,255),Shader.TileMode.CLAMP));
            c.drawRect(0,0,w,h,p); p.setShader(null);

            // distant clouds
            for(int i=0;i<5;i++) {
                cloudX[i]-=0.25f;
                if(cloudX[i]<-100) cloudX[i]=w+40;
                float x=cloudX[i], y=cloudY[i];
                circle(c,x,y,22,Color.WHITE); circle(c,x+22,y-8,28,Color.WHITE);
                circle(c,x+48,y,22,Color.WHITE); rect(c,x-4,y,x+51,y+16,Color.WHITE,10);
            }
            // sun
            circle(c,w-55,95,34,Color.rgb(255,221,92));
            // green rolling hills
            color(Color.rgb(93,194,105));
            c.drawOval(-w*.25f,h-270,w*.55f,h+20,p);
            color(Color.rgb(54,164,88));
            c.drawOval(w*.30f,h-240,w*1.25f,h+30,p);
            // distant block platforms
            for(int i=0;i<7;i++) {
                float bx=(i*105f+25)%(w+70);
                rect(c,bx,h-112,bx+52,h-60,Color.rgb(181,111,55),5);
                rect(c,bx,h-112,bx+52,h-101,Color.rgb(255,190,75),4);
            }
            // ground
            rect(c,0,h-58,w,h,Color.rgb(119,75,42),0);
            rect(c,0,h-65,w,h-56,Color.rgb(74,190,75),0);
            for(int x=0;x<w;x+=34) {
                rect(c,x,h-48,x+30,h-44,Color.rgb(151,99,57),2);
                rect(c,x+12,h-29,x+15,h-12,Color.rgb(151,99,57),1);
            }

            // coins
            for(Coin coin:coins) {
                circle(c,coin.x,coin.y,coin.r+3,Color.rgb(255,244,160));
                circle(c,coin.x,coin.y,coin.r,Color.rgb(255,190,25));
                color(Color.rgb(255,229,93)); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(3);
                c.drawOval(coin.x-5,coin.y-10,coin.x+5,coin.y+10,p); p.setStyle(Paint.Style.FILL);
            }
            drawHero(c);

            // HUD
            rect(c,14,18,Math.min(w-14,250),76,0xCC12345B,18);
            text(c,"COINS  "+score,30,43,20,Color.WHITE,true);
            text(c,"LEVEL  "+level,30,66,16,Color.rgb(255,224,112),true);
            rect(c,w-112,18,w-14,62,0xDD9B3030,15);
            text(c,"EXIT",w-88,47,18,Color.WHITE,true);

            // touch hints
            text(c,"TOUCH LEFT OR RIGHT TO MOVE",w/2-124,h-82,13,Color.WHITE,true);
        }

        private void drawHero(Canvas c) {
            float x=heroX, y=heroY;
            // original pixel-style red-capped adventurer (custom drawn, no external sprites)
            rect(c,x-23,y-heroH+8,x+23,y-heroH+23,Color.rgb(190,38,35),5);
            rect(c,x-15,y-heroH-2,x+18,y-heroH+13,Color.rgb(225,48,38),6);
            rect(c,x-11,y-heroH+10,x+12,y-heroH+23,Color.rgb(255,207,151),4);
            rect(c,x-18,y-heroH+23,x+18,y-heroH+52,Color.rgb(40,100,205),5);
            rect(c,x-26,y-heroH+26,x-17,y-heroH+44,Color.rgb(255,207,151),4);
            rect(c,x+17,y-heroH+26,x+26,y-heroH+44,Color.rgb(255,207,151),4);
            rect(c,x-20,y-heroH+49,x-3,y-heroH+65,Color.rgb(112,62,35),4);
            rect(c,x+3,y-heroH+49,x+20,y-heroH+65,Color.rgb(112,62,35),4);
            circle(c,x-7,y-heroH+16,2,Color.BLACK); circle(c,x+8,y-heroH+16,2,Color.BLACK);
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            float x=e.getX(), y=e.getY(), w=getWidth();
            if(e.getAction()==MotionEvent.ACTION_DOWN || e.getAction()==MotionEvent.ACTION_MOVE) {
                if(e.getAction()==MotionEvent.ACTION_DOWN && y<85 && x>w-125) {
                    new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Exit Coin Rush?")
                        .setMessage("Are you sure you want to leave the game?")
                        .setNegativeButton("Stay", (d,which)->d.dismiss())
                        .setPositiveButton("Exit", (d,which)->finish())
                        .show();
                    moveDir=0;
                } else moveDir=x<w/2f?-1f:1f;
                return true;
            }
            if(e.getAction()==MotionEvent.ACTION_UP || e.getAction()==MotionEvent.ACTION_CANCEL) {
                moveDir=0; return true;
            }
            return true;
        }

        private class Coin { float x,y,r; }
    }
}
