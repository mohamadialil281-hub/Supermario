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
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.os.SystemClock;
import java.util.ArrayList;
import java.util.Random;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        Window w=getWindow();
        w.setStatusBarColor(Color.rgb(20,54,105));
        w.setNavigationBarColor(Color.rgb(20,54,105));
        w.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(new GameView());
    }

    private class GameView extends View {
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Random random=new Random();
        private final ArrayList<Platform> platforms=new ArrayList<>();
        private final ArrayList<Coin> coins=new ArrayList<>();
        private float heroX,heroY,heroW=48,heroH=62,velocityY=0,moveDir=0;
        private float cameraScroll=0,platformSpeed=1f;
        private int score=0,best=0,coinsCollected=0;
        private long lastFrame=0;
        private boolean ready=false,gameOver=false;
        private final float gravity=1550f,jumpPower=790f;

        GameView(){super(MainActivity.this);setLayerType(View.LAYER_TYPE_SOFTWARE,null);}

        private void fill(int color){p.setColor(color);p.setShader(null);p.setStyle(Paint.Style.FILL);}
        private void rect(Canvas c,float l,float t,float r,float b,int color,float radius){
            fill(color);c.drawRoundRect(l,t,r,b,radius,radius,p);
        }
        private void circle(Canvas c,float x,float y,float radius,int color){
            fill(color);c.drawCircle(x,y,radius,p);
        }
        private void drawText(Canvas c,String s,float x,float y,float size,int color,boolean bold){
            fill(color);p.setTextSize(size);p.setTypeface(Typeface.create("sans-serif",bold?Typeface.BOLD:Typeface.NORMAL));c.drawText(s,x,y,p);
        }
        private void resetGame(float w,float h){
            platforms.clear();coins.clear();score=0;coinsCollected=0;cameraScroll=0;platformSpeed=1;
            heroX=w/2;heroY=h-155;velocityY=-jumpPower;moveDir=0;gameOver=false;
            Platform base=new Platform();base.x=w/2-65;base.y=h-85;base.width=130;platforms.add(base);
            float y=h-190;
            while(y>-h){addPlatform(y,w);y-=105+random.nextInt(55);}
            ready=true;
        }
        private void addPlatform(float y,float w){
            Platform a=new Platform();a.width=75+random.nextInt(35);a.x=15+random.nextFloat()*Math.max(1,w-a.width-30);a.y=y;
            a.moving=random.nextFloat()<0.22f;a.direction=random.nextBoolean()?1:-1;platforms.add(a);
            if(random.nextFloat()<0.48f){Coin coin=new Coin();coin.x=a.x+a.width/2;coin.y=y-38;coins.add(coin);}
        }
        @Override protected void onDraw(Canvas c){
            super.onDraw(c);float w=getWidth(),h=getHeight();if(w<=0||h<=0)return;
            if(!ready)resetGame(w,h);
            long now=SystemClock.uptimeMillis();float dt=lastFrame==0?0.016f:Math.min(0.035f,(now-lastFrame)/1000f);lastFrame=now;
            if(!gameOver)update(dt,w,h);
            drawWorld(c,w,h);if(gameOver)drawGameOver(c,w,h);
            postInvalidateDelayed(16);
        }
        private void update(float dt,float w,float h){
            heroX+=moveDir*390*dt;heroX=Math.max(heroW/2,Math.min(w-heroW/2,heroX));
            float oldY=heroY;velocityY+=gravity*dt;heroY+=velocityY*dt;
            for(Platform a:platforms){
                if(a.moving){a.x+=a.direction*95*dt;if(a.x<5||a.x+a.width>w-5)a.direction*=-1;}
                if(velocityY>0&&oldY+heroH/2<=a.y&&heroY+heroH/2>=a.y&&heroX+heroW*.32f>a.x&&heroX-heroW*.32f<a.x+a.width){
                    heroY=a.y-heroH/2;velocityY=-jumpPower;
                }
            }
            float target=h*0.40f;
            if(heroY<target){float shift=target-heroY;heroY=target;cameraScroll+=shift;score=Math.max(score,(int)(cameraScroll/10));for(Platform a:platforms)a.y+=shift;for(Coin coin:coins)coin.y+=shift;}
            for(int i=platforms.size()-1;i>=0;i--)if(platforms.get(i).y>h+35)platforms.remove(i);
            float top=-20;for(Platform a:platforms)top=Math.min(top,a.y);
            while(top> -90){addPlatform(top-105-random.nextInt(65),w);top-=105;}
            for(int i=coins.size()-1;i>=0;i--){Coin coin=coins.get(i);if(coin.y>h+25){coins.remove(i);continue;}
                float dx=coin.x-heroX,dy=coin.y-(heroY-5);if(dx*dx+dy*dy<32*32){coinsCollected++;score+=25;coins.remove(i);}
            }
            if(heroY>h+heroH){gameOver=true;best=Math.max(best,score);}
            platformSpeed=1f+Math.min(0.7f,score/3500f);
        }
        private void drawWorld(Canvas c,float w,float h){
            p.setShader(new LinearGradient(0,0,0,h,Color.rgb(63,164,242),Color.rgb(190,232,255),Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);p.setShader(null);
            circle(c,w-55,95,32,Color.rgb(255,221,92));
            for(int i=0;i<5;i++){float x=(i*117+35)%w,y=145+(i%3)*115;circle(c,x,y,18,Color.WHITE);circle(c,x+22,y-7,24,Color.WHITE);circle(c,x+46,y,18,Color.WHITE);rect(c,x-3,y,x+49,y+12,Color.WHITE,8);}
            for(Platform a:platforms){
                rect(c,a.x,a.y,a.x+a.width,a.y+15,Color.rgb(116,65,35),5);
                rect(c,a.x,a.y,a.x+a.width,a.y+6,a.moving?Color.rgb(255,190,70):Color.rgb(67,190,78),4);
                if(a.moving){rect(c,a.x+8,a.y+7,a.x+a.width-8,a.y+11,Color.rgb(255,225,130),2);}
            }
            for(Coin coin:coins){circle(c,coin.x,coin.y,13,Color.rgb(255,238,140));circle(c,coin.x,coin.y,10,Color.rgb(255,183,20));fill(Color.rgb(255,232,100));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);c.drawOval(coin.x-3,coin.y-7,coin.x+3,coin.y+7,p);p.setStyle(Paint.Style.FILL);}
            drawHero(c);
            rect(c,14,18,Math.min(w-14,185),76,0xCC12345B,16);
            drawText(c,"SCORE  "+score,27,45,19,Color.WHITE,true);
            drawText(c,"COINS  "+coinsCollected,27,66,15,Color.rgb(255,224,112),true);
            rect(c,w-112,18,w-14,62,0xCC12345B,15);drawText(c,"PAUSE",w-91,46,16,Color.WHITE,true);
            drawText(c,"TOUCH LEFT / RIGHT",w/2-82,h-24,13,Color.WHITE,true);
        }
        private void drawHero(Canvas c){
            float x=heroX,y=heroY;
            // Original pixel-style red-capped jumper.
            rect(c,x-21,y-heroH/2+3,x+21,y-heroH/2+16,Color.rgb(190,38,35),4);
            rect(c,x-14,y-heroH/2-5,x+16,y-heroH/2+9,Color.rgb(225,48,38),5);
            rect(c,x-11,y-heroH/2+10,x+11,y-heroH/2+24,Color.rgb(255,207,151),4);
            rect(c,x-17,y-heroH/2+24,x+17,y+heroH/2-8,Color.rgb(40,100,205),4);
            rect(c,x-23,y-heroH/2+27,x-16,y-heroH/2+43,Color.rgb(255,207,151),3);
            rect(c,x+16,y-heroH/2+27,x+23,y-heroH/2+43,Color.rgb(255,207,151),3);
            rect(c,x-19,y+heroH/2-12,x-2,y+heroH/2,Color.rgb(112,62,35),3);
            rect(c,x+2,y+heroH/2-12,x+19,y+heroH/2,Color.rgb(112,62,35),3);
            circle(c,x-6,y-heroH/2+17,2,Color.BLACK);circle(c,x+7,y-heroH/2+17,2,Color.BLACK);
        }
        private void drawGameOver(Canvas c,float w,float h){
            fill(0x99000000);c.drawRect(0,0,w,h,p);
            rect(c,w*.12f,h*.34f,w*.88f,h*.66f,Color.rgb(22,57,99),22);
            drawText(c,"GAME OVER",w*.27f,h*.43f,27,Color.WHITE,true);
            drawText(c,"SCORE: "+score,w*.32f,h*.49f,21,Color.rgb(255,220,100),true);
            drawText(c,"BEST: "+best,w*.34f,h*.54f,17,Color.WHITE,true);
            rect(c,w*.27f,h*.57f,w*.73f,h*.63f,Color.rgb(55,174,82),14);
            drawText(c,"TAP TO PLAY",w*.34f,h*.61f,17,Color.WHITE,true);
        }
        @Override public boolean onTouchEvent(MotionEvent e){
            float x=e.getX(),y=e.getY(),w=getWidth(),h=getHeight();
            if(e.getAction()==MotionEvent.ACTION_DOWN){
                if(gameOver){resetGame(w,h);return true;}
                if(y<85&&x>w-125){moveDir=0;return true;}
                moveDir=x<w/2?-1:1;return true;
            }
            if(e.getAction()==MotionEvent.ACTION_MOVE){if(!gameOver)moveDir=x<w/2?-1:1;return true;}
            if(e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL){moveDir=0;return true;}
            return true;
        }
        private class Platform{float x,y,width,direction;boolean moving;}
        private class Coin{float x,y;}
    }
}