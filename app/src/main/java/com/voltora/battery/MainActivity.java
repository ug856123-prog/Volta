package com.voltora.battery;

import android.app.Activity;
import android.os.Bundle;
import android.os.BatteryManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.util.Locale;

public class MainActivity extends Activity {
    private final int BG=Color.rgb(8,13,24), CARD=Color.rgb(17,26,43);
    private final int CYAN=Color.rgb(85,230,209), PURPLE=Color.rgb(166,139,255);
    private TextView percent, status, current, voltage, temperature, power, health, speed, estimate, targetLabel;
    private SeekBar target;
    private Handler handler=new Handler();
    private int alertAt=90;
    private boolean alerted=false;
    private long lastAlert=0;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        buildUi();
        refresh();
        handler.postDelayed(tick, 2500);
    }

    private Runnable tick=new Runnable(){ public void run(){ refresh(); handler.postDelayed(this,2500); } };

    private void buildUi() {
        ScrollView scroll=new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20),dp(22),dp(20),dp(28));
        root.setBackgroundColor(BG);
        scroll.addView(root);
        setContentView(scroll);

        TextView brand=text("VOL TORA",12,CYAN,true);
        brand.setLetterSpacing(.22f);
        root.addView(brand);
        TextView title=text("Battery, in focus.",28,Color.WHITE,true);
        LinearLayout.LayoutParams tp=params(-1,-2); tp.topMargin=dp(7); root.addView(title,tp);
        TextView subtitle=text("Live power insights for your device",14,0xff98A8C2,false);
        root.addView(subtitle);

        LinearLayout hero=card();
        LinearLayout.LayoutParams hp=params(-1,-2); hp.topMargin=dp(22); root.addView(hero,hp);
        TextView eyebrow=text("BATTERY LEVEL",11,0xff98A8C2,true);
        hero.addView(eyebrow);
        percent=text("—%",54,Color.WHITE,true);
        LinearLayout.LayoutParams pp=params(-1,-2); pp.topMargin=dp(5); hero.addView(percent,pp);
        status=text("Checking battery…",14,CYAN,true);
        LinearLayout.LayoutParams sp=params(-1,-2); sp.topMargin=dp(3); hero.addView(status,sp);
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100); bar.setProgressTintList(android.content.res.ColorStateList.valueOf(CYAN));
        bar.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff2B3950));
        LinearLayout.LayoutParams bp=params(-1,dp(7)); bp.topMargin=dp(18); hero.addView(bar,bp);
        hero.setTag(bar);

        TextView section=text("LIVE TELEMETRY",11,0xff98A8C2,true);
        LinearLayout.LayoutParams secp=params(-1,-2); secp.topMargin=dp(24); root.addView(section,secp);
        LinearLayout grid=new LinearLayout(this); grid.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams gp=params(-1,-2); gp.topMargin=dp(10); root.addView(grid,gp);
        LinearLayout row1=new LinearLayout(this); row1.setOrientation(LinearLayout.HORIZONTAL); grid.addView(row1);
        current=metric(row1,"CURRENT","Reading…",CYAN);
        voltage=metric(row1,"VOLTAGE","Reading…",PURPLE);
        LinearLayout row2=new LinearLayout(this); row2.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams r2=params(-1,-2); r2.topMargin=dp(10); grid.addView(row2,r2);
        temperature=metric(row2,"TEMPERATURE","Reading…",PURPLE);
        power=metric(row2,"POWER","Reading…",CYAN);

        LinearLayout charge=card(); LinearLayout.LayoutParams cp=params(-1,-2); cp.topMargin=dp(18); root.addView(charge,cp);
        charge.addView(text("CHARGING ANALYSIS",11,0xff98A8C2,true));
        speed=text("Waiting for charging data",18,Color.WHITE,true);
        LinearLayout.LayoutParams s2=params(-1,-2); s2.topMargin=dp(12); charge.addView(speed,s2);
        estimate=text("Power is estimated from battery current and voltage when the device exposes those readings.",13,0xff98A8C2,false);
        LinearLayout.LayoutParams e=params(-1,-2); e.topMargin=dp(6); charge.addView(estimate,e);

        LinearLayout healthCard=card(); LinearLayout.LayoutParams hcp=params(-1,-2); hcp.topMargin=dp(12); root.addView(healthCard,hcp);
        healthCard.addView(text("BATTERY CONDITION",11,0xff98A8C2,true));
        health=text("Checking…",18,Color.WHITE,true);
        LinearLayout.LayoutParams hh=params(-1,-2); hh.topMargin=dp(10); healthCard.addView(health,hh);
        TextView note=text("Android reports a condition state, not a reliable battery-capacity health percentage on every phone.",12,0xff98A8C2,false);
        LinearLayout.LayoutParams nn=params(-1,-2); nn.topMargin=dp(6); healthCard.addView(note,nn);

        LinearLayout alert=card(); LinearLayout.LayoutParams ap=params(-1,-2); ap.topMargin=dp(12); root.addView(alert,ap);
        alert.addView(text("CHARGE TARGET ALERT",11,0xff98A8C2,true));
        targetLabel=text("Alert me at 90%",19,Color.WHITE,true);
        LinearLayout.LayoutParams tl=params(-1,-2); tl.topMargin=dp(10); alert.addView(targetLabel,tl);
        target=new SeekBar(this); target.setMax(100); target.setProgress(90);
        target.setProgressTintList(android.content.res.ColorStateList.valueOf(CYAN));
        target.setThumbTintList(android.content.res.ColorStateList.valueOf(CYAN));
        LinearLayout.LayoutParams sl=params(-1,-2); sl.topMargin=dp(8); alert.addView(target,sl);
        target.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar s,int p,boolean u){ alertAt=Math.max(50,p); targetLabel.setText("Alert me at "+alertAt+"%"); alerted=false; }
            public void onStartTrackingTouch(SeekBar s){}
            public void onStopTrackingTouch(SeekBar s){}
        });
        TextView alertNote=text("The alert works while Voltora is open. It cannot stop charging automatically.",12,0xff98A8C2,false);
        LinearLayout.LayoutParams an=params(-1,-2); an.topMargin=dp(5); alert.addView(alertNote,an);

        Button refresh=new Button(this); refresh.setText("REFRESH NOW"); refresh.setTextColor(BG);
        refresh.setAllCaps(false); refresh.setTextSize(14); refresh.setTypeface(null,Typeface.BOLD);
        refresh.setBackground(round(CYAN,dp(16)));
        LinearLayout.LayoutParams rp=params(-1,dp(52)); rp.topMargin=dp(18); root.addView(refresh,rp);
        refresh.setOnClickListener(v->refresh());
        TextView footer=text("VOLTORA  •  SIMPLE. CLEAR. POWERFUL.",10,0xff66758E,true);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams fp=params(-1,-2); fp.topMargin=dp(22); root.addView(footer,fp);
    }

    private TextView metric(LinearLayout row,String label,String value,int accent){
        LinearLayout c=card(); c.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(104),1); p.setMargins(0,0,dp(6),0); row.addView(c,p);
        c.addView(text(label,10,0xff98A8C2,true));
        TextView v=text(value,20,accent,true); LinearLayout.LayoutParams vp=params(-1,-2); vp.topMargin=dp(14); c.addView(v,vp);
        if(label.equals("CURRENT")) current=v;
        if(label.equals("VOLTAGE")) voltage=v;
        if(label.equals("TEMPERATURE")) temperature=v;
        if(label.equals("POWER")) power=v;
        return v;
    }

    private void refresh(){
        try {
            Intent i=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if(i==null)return;
            int level=i.getIntExtra(BatteryManager.EXTRA_LEVEL,-1);
            int scale=i.getIntExtra(BatteryManager.EXTRA_SCALE,100);
            int pct=(level>=0 && scale>0)?Math.round(level*100f/scale):-1;
            int statusCode=i.getIntExtra(BatteryManager.EXTRA_STATUS,-1);
            int plug=i.getIntExtra(BatteryManager.EXTRA_PLUGGED,0);
            int temp=i.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,-1);
            int mv=i.getIntExtra(BatteryManager.EXTRA_VOLTAGE,-1);
            int healthCode=i.getIntExtra(BatteryManager.EXTRA_HEALTH,-1);
            boolean charging=statusCode==BatteryManager.BATTERY_STATUS_CHARGING || statusCode==BatteryManager.BATTERY_STATUS_FULL;
            percent.setText(pct>=0?pct+"%":"N/A");
            status.setText(statusCode==BatteryManager.BATTERY_STATUS_FULL?"Fully charged":charging?"Charging":plug!=0?"Connected":"On battery");
            ((ProgressBar)((LinearLayout)percent.getParent()).getTag()).setProgress(Math.max(0,pct));
            voltage.setText(mv>0?String.format(Locale.US,"%.2f V",mv/1000f):"N/A");
            temperature.setText(temp>=0?String.format(Locale.US,"%.1f °C",temp/10f):"N/A");
            BatteryManager bm=(BatteryManager)getSystemService(Context.BATTERY_SERVICE);
            int ua=bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW);
            current.setText(ua!=Integer.MIN_VALUE?String.format(Locale.US,"%.0f mA",Math.abs(ua)/1000f):"N/A");
            if(ua!=Integer.MIN_VALUE && mv>0){
                double watts=Math.abs((double)ua)*mv/1_000_000_000d;
                power.setText(String.format(Locale.US,"%.2f W",watts));
                if(!charging) speed.setText("Not charging");
                else if(watts<5) speed.setText("Slow charging");
                else if(watts<15) speed.setText("Standard charging");
                else speed.setText("Fast charging");
                estimate.setText("Estimated battery-side power. Actual charger output may differ.");
            } else {
                power.setText("N/A"); speed.setText(charging?"Charging • power unavailable":"Not charging");
            }
            health.setText(healthName(healthCode));
            if(pct>=alertAt && charging && !alerted){
                alerted=true;
                Toast.makeText(this,"Charge target reached: "+pct+"%",Toast.LENGTH_LONG).show();
            }
            if(pct<alertAt) alerted=false;
        } catch(Exception ex) {
            status.setText("Battery information unavailable");
        }
    }

    private String healthName(int h){
        switch(h){
            case BatteryManager.BATTERY_HEALTH_GOOD:return "Good";
            case BatteryManager.BATTERY_HEALTH_OVERHEAT:return "Overheating";
            case BatteryManager.BATTERY_HEALTH_DEAD:return "Battery failure reported";
            case BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE:return "Over-voltage reported";
            case BatteryManager.BATTERY_HEALTH_COLD:return "Too cold";
            case BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE:return "Unspecified issue";
            default:return "Not reported by device";
        }
    }
    private LinearLayout card(){
        LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(17),dp(16),dp(17),dp(16)); l.setBackground(round(CARD,dp(20))); return l;
    }
    private TextView text(String s,int size,int color,boolean bold){
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD); return t;
    }
    private GradientDrawable round(int color,int radius){
        GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); return d;
    }
    private LinearLayout.LayoutParams params(int w,int h){return new LinearLayout.LayoutParams(w,h);}
    private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    @Override protected void onDestroy(){super.onDestroy();handler.removeCallbacks(tick);}
}
