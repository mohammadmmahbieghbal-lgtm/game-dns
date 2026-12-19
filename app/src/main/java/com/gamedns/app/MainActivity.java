package com.gamedns.app;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends Activity {
    private static final int BG=0xFF080D1B, CARD=0xFF121D33, MUTED=0xFF9AABC7, CYAN=0xFF39D9FF, GREEN=0xFF35E69A;
    private String dnsName="Cloudflare", dnsHost="one.one.one.one", testUrl="https://cloudflare-dns.com/dns-query?name=roblox.com&type=A";
    private TextView status, latency, selected;
    private Button connect, test;
    private boolean testing=false;

    public void onCreate(Bundle b){super.onCreate(b); getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(BG); build();}
    private int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private TextView label(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private LinearLayout.Layout(LinearLayout parent) { return parent; }
    private void build(){
      LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(20),dp(24),dp(20),dp(22));root.setBackgroundColor(BG);
      TextView brand=label("✦  PingNova",29,Color.WHITE,true);brand.setGravity(Gravity.CENTER);root.addView(brand);
      TextView sub=label("ROBLOX  •  SMART DNS TOOL",12,CYAN,true);sub.setGravity(Gravity.CENTER);add(root,sub,0,dp(22));
      LinearLayout hero=card(root);
      TextView orb=label("◉",48,CYAN,true);orb.setGravity(Gravity.CENTER);hero.addView(orb);
      TextView p=label("پینگ و کیفیت پاسخ DNS",17,Color.WHITE,true);p.setGravity(Gravity.CENTER);hero.addView(p);
      latency=label("— ms",38,GREEN,true);latency.setGravity(Gravity.CENTER);add(hero,latency,0,dp(4));
      status=label("برای بررسی، تست را اجرا کن",13,MUTED,false);status.setGravity(Gravity.CENTER);add(hero,status,0,dp(12));
      test=new Button(this);test.setText("تست DNS برای Roblox");test.setOnClickListener(v->runTest());hero.addView(test,params());
      TextView choose=label("انتخاب سرویس DNS",17,Color.WHITE,true);add(root,choose,0,dp(20));
      addDns(root,"Cloudflare","سریع و عمومی","one.one.one.one");
      addDns(root,"Google","سرویس عمومی گوگل","dns.google");
      addDns(root,"Quad9","تمرکز بیشتر بر امنیت","dns.quad9.net");
      selected=label("انتخاب‌شده: Cloudflare  •  one.one.one.one",13,CYAN,true);add(root,selected,0,dp(14));
      connect=new Button(this);connect.setText("تنظیم DNS در گوشی");connect.setOnClickListener(v->openSettings());add(root,connect,0,dp(10));
      Button copy=new Button(this);copy.setText("کپی آدرس DNS");copy.setOnClickListener(v->{((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Private DNS",dnsHost));Toast.makeText(this,"آدرس DNS کپی شد",Toast.LENGTH_SHORT).show();});add(root,copy,0,dp(8));
      TextView note=label("روش اعمال: در تنظیمات گوشی، Private DNS را روی نام میزبان ارائه‌دهنده تنظیم کن و آدرس بالا را وارد کن. این برنامه DNS را خودش در پس‌زمینه تغییر نمی‌دهد.",12,MUTED,false);add(root,note,0,dp(18));
      TextView caveat=label("توجه: تست بالا زمان پاسخ DNS را می‌سنجد، نه پینگ داخل سرور Roblox. DNS سریع‌تر تضمین‌کننده کاهش پینگ بازی نیست.",12,0xFFFFC978,false);add(root,caveat,0,dp(12));
      setContentView(root);
    }
    private LinearLayout card(LinearLayout root){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setGravity(Gravity.CENTER);c.setPadding(dp(16),dp(16),dp(16),dp(16));c.setBackgroundColor(CARD);add(root,c,0,dp(8));return c;}
    private void addDns(LinearLayout root,String name,String desc,String host){LinearLayout c=card(root);c.setGravity(Gravity.START);TextView a=label(name,16,Color.WHITE,true);c.addView(a);TextView b=label(desc+"  •  "+host,12,MUTED,false);add(c,b,0,dp(4));c.setOnClickListener(v->{dnsName=name;dnsHost=host;selected.setText("انتخاب‌شده: "+name+"  •  "+host);Toast.makeText(this,name+" انتخاب شد",Toast.LENGTH_SHORT).show();});}
    private void add(LinearLayout p,View v,int left,int top){LinearLayout.LayoutParams x=new LinearLayout.LayoutParams(-1,-2);x.setMargins(left,top,0,0);p.addView(v,x);}
    private LinearLayout.LayoutParams params(){return new LinearLayout.LayoutParams(-1,dp(50));}
    private void openSettings(){try{startActivity(new Intent("android.settings.PRIVATE_DNS_SETTINGS"));}catch(Exception e){startActivity(new Intent(Settings.ACTION_WIRELESS_SETTINGS));}}
    private void runTest(){
      if(testing)return;testing=true;test.setEnabled(false);status.setText("در حال اندازه‌گیری پاسخ DNS...");
      new Thread(()->{long start=System.nanoTime();String message="";long ms=-1;try{URL u=new URL("https://dns.google/resolve?name=roblox.com&type=A"); if(dnsName.equals("Cloudflare"))u=new URL("https://cloudflare-dns.com/dns-query?name=roblox.com&type=A"); if(dnsName.equals("Quad9"))u=new URL("https://dns.quad9.net:5053/dns-query?name=roblox.com&type=A"); HttpURLConnection c=(HttpURLConnection)u.openConnection();c.setConnectTimeout(5000);c.setReadTimeout(5000);c.setRequestProperty("accept","application/dns-json");c.setRequestMethod("GET");int code=c.getResponseCode();ms=(System.nanoTime()-start)/1000000L;message=code>=200&&code<300?"پاسخ دریافت شد":"پاسخ ناموفق: HTTP "+code;c.disconnect();}catch(Exception e){message="خطا در اتصال یا پاسخ DNS";}final long result=ms;final String msg=message;runOnUiThread(()->{latency.setText(result>=0?result+" ms":"— ms");status.setText(msg);test.setEnabled(true);testing=false;});}).start();
    }
}