package com.garantieplus.app;

import android.app.*;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private final int BG=Color.rgb(16,16,16), PANEL=Color.rgb(29,29,29), GOLD=Color.rgb(213,180,106), WHITE=Color.rgb(247,244,237), MUTED=Color.rgb(170,170,170);
    private LinearLayout root, list;
    private JSONArray items;
    private android.content.SharedPreferences prefs;
    public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);prefs=getSharedPreferences("gp",0);try{items=new JSONArray(prefs.getString("items","[]"));}catch(Exception e){items=new JSONArray();}build();}
    private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
    private GradientDrawable bg(int color,int stroke){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(28);if(stroke!=0)d.setStroke(1,stroke);return d;}
    private Button button(String s){Button b=new Button(this);b.setText(s);b.setTextColor(Color.BLACK);b.setTextSize(14);b.setAllCaps(false);b.setTypeface(null,Typeface.BOLD);b.setBackground(bg(GOLD,0));return b;}
    private void build(){
        root=new LinearLayout(this);root.setOrientation(1);root.setPadding(22,24,22,18);root.setBackgroundColor(BG);
        TextView brand=text("GARANTIEPLUS",12,GOLD,true);brand.setLetterSpacing(.22f);root.addView(brand);
        root.addView(text("Tes achats protégés.",27,WHITE,true));
        root.addView(text("Tes factures et garanties au même endroit.",13,MUTED,false));
        LinearLayout stats=new LinearLayout(this);stats.setOrientation(0);stats.setPadding(0,22,0,18);
        int active=0,soon=0;for(int i=0;i<items.length();i++){JSONObject o=items.optJSONObject(i);if(o!=null){long end=end(o);if(end>=System.currentTimeMillis()){active++;if(end-System.currentTimeMillis()<60L*86400000)soon++;}}}
        stats.addView(stat(""+items.length(),"PRODUITS"));stats.addView(stat(""+active,"ACTIVES"));stats.addView(stat(""+soon,"BIENTÔT"));
        root.addView(stats);
        Button add=button("+  Ajouter un achat");add.setOnClickListener(v->form());root.addView(add);
        TextView heading=text("Mes garanties",19,WHITE,true);LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2);hp.setMargins(0,24,0,10);root.addView(heading,hp);
        ScrollView scroll=new ScrollView(this);list=new LinearLayout(this);list.setOrientation(1);scroll.addView(list);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        render();setContentView(root);
    }
    private View stat(String n,String label){LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(12,12,8,12);box.setBackground(bg(PANEL,Color.DKGRAY));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(0,0,8,0);box.setLayoutParams(p);box.addView(text(n,23,GOLD,true));box.addView(text(label,10,MUTED,true));return box;}
    private long end(JSONObject o){try{Calendar c=Calendar.getInstance();c.setTimeInMillis(new SimpleDateFormat("yyyy-MM-dd",Locale.FRANCE).parse(o.optString("date")).getTime());c.add(Calendar.YEAR,o.optInt("years",2));return c.getTimeInMillis();}catch(Exception e){return 0;}}
    private void render(){list.removeAllViews();if(items.length()==0){TextView empty=text("Aucun achat enregistré.\nAppuie sur Ajouter un achat pour commencer.",14,MUTED,false);empty.setPadding(8,28,8,28);list.addView(empty);return;}
        for(int i=0;i<items.length();i++){final int index=i;JSONObject o=items.optJSONObject(i);if(o==null)continue;LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(16,14,16,14);card.setBackground(bg(PANEL,Color.DKGRAY));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.setMargins(0,0,0,10);card.setLayoutParams(cp);
            card.addView(text(o.optString("product","Produit"),17,GOLD,true));
            card.addView(text(o.optString("seller","Vendeur non indiqué")+" · "+o.optString("price","")+" €",12,MUTED,false));
            String exp=new SimpleDateFormat("dd/MM/yyyy",Locale.FRANCE).format(new Date(end(o)));
            card.addView(text("Fin indicative de garantie : "+exp,12,WHITE,false));
            Button del=new Button(this);del.setText("Supprimer");del.setTextColor(GOLD);del.setAllCaps(false);del.setBackgroundColor(Color.TRANSPARENT);del.setOnClickListener(v->{items.remove(index);save();render();});card.addView(del);list.addView(card);
        }}
    private EditText field(LinearLayout box,String hint){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);e.setHintTextColor(MUTED);e.setTextColor(WHITE);e.setPadding(12,8,12,8);e.setBackground(bg(BG,GOLD));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,5,0,8);box.addView(e,p);return e;}
    private void form(){LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(20,10,20,10);box.setBackgroundColor(PANEL);
        EditText product=field(box,"Nom du produit *"),seller=field(box,"Magasin / vendeur"),price=field(box,"Prix en euros"),date=field(box,"Date YYYY-MM-DD (ex. 2026-12-13)"),years=field(box,"Durée en années (2 par défaut)");
        date.setText(new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date()));years.setText("2");
        ScrollView sc=new ScrollView(this);sc.addView(box);AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Nouvel achat").setView(sc).setNegativeButton("Annuler",null).setPositiveButton("Enregistrer",null).create();
        dialog.setOnShowListener(v->dialog.getButton(-1).setOnClickListener(w->{if(product.getText().toString().trim().isEmpty()){product.setError("Obligatoire");return;}try{JSONObject o=new JSONObject();o.put("product",product.getText().toString());o.put("seller",seller.getText().toString());o.put("price",price.getText().toString());o.put("date",date.getText().toString());o.put("years",Integer.parseInt(years.getText().toString()));new SimpleDateFormat("yyyy-MM-dd",Locale.US).parse(date.getText().toString());items.put(o);save();dialog.dismiss();build();}catch(Exception ex){date.setError("Vérifie la date et la durée");}}));dialog.show();}
    private void save(){prefs.edit().putString("items",items.toString()).apply();}
}
