package com.garantieplus.app;

import android.app.*;
import android.os.Bundle;
import android.os.Environment;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import android.content.Intent;
import android.net.Uri;
import androidx.core.content.FileProvider;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import org.json.*;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.*;

public class MainActivity extends Activity {
    private final int BG=Color.rgb(16,16,16), PANEL=Color.rgb(29,29,29), GOLD=Color.rgb(213,180,106), WHITE=Color.rgb(247,244,237), MUTED=Color.rgb(170,170,170);
    private LinearLayout root, list;
    private JSONArray items;
    private android.content.SharedPreferences prefs;
    private EditText productField,sellerField,priceField,dateField,yearsField;
    private String receiptPath="";
    private static final int REQUEST_CAMERA=701;
    private Uri cameraUri;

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
            if(!o.optString("receipt","").isEmpty())card.addView(text("✓ Facture photographiée",12,GOLD,true));
            Button del=new Button(this);del.setText("Supprimer");del.setTextColor(GOLD);del.setAllCaps(false);del.setBackgroundColor(Color.TRANSPARENT);del.setOnClickListener(v->{items.remove(index);save();render();});card.addView(del);list.addView(card);
        }}
    private EditText field(LinearLayout box,String hint){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);e.setHintTextColor(MUTED);e.setTextColor(WHITE);e.setPadding(12,8,12,8);e.setBackground(bg(BG,GOLD));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,5,0,8);box.addView(e,p);return e;}
    private void form(){receiptPath="";LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(20,10,20,10);box.setBackgroundColor(PANEL);
        productField=field(box,"Nom du produit *");sellerField=field(box,"Magasin / vendeur");priceField=field(box,"Prix en euros");dateField=field(box,"Date YYYY-MM-DD (ex. 2026-12-13)");yearsField=field(box,"Durée en années (2 par défaut)");
        dateField.setText(new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date()));yearsField.setText("2");
        Button scan=button("📷  Photographier et lire la facture");scan.setOnClickListener(v->captureReceipt());box.addView(scan);
        TextView help=text("La lecture automatique peut se tromper : vérifie les champs avant d'enregistrer.",11,MUTED,false);help.setPadding(2,8,2,2);box.addView(help);
        ScrollView sc=new ScrollView(this);sc.addView(box);AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Nouvel achat").setView(sc).setNegativeButton("Annuler",null).setPositiveButton("Enregistrer",null).create();
        dialog.setOnShowListener(v->dialog.getButton(-1).setOnClickListener(w->{if(productField.getText().toString().trim().isEmpty()){productField.setError("Obligatoire");return;}try{JSONObject o=new JSONObject();o.put("product",productField.getText().toString());o.put("seller",sellerField.getText().toString());o.put("price",priceField.getText().toString());o.put("date",dateField.getText().toString());o.put("years",Integer.parseInt(yearsField.getText().toString()));new SimpleDateFormat("yyyy-MM-dd",Locale.US).parse(dateField.getText().toString());o.put("receipt",receiptPath);items.put(o);save();dialog.dismiss();build();}catch(Exception ex){dateField.setError("Vérifie la date et la durée");}}));dialog.show();}
    private void captureReceipt(){
        try{
            File dir=getExternalFilesDir(Environment.DIRECTORY_PICTURES);if(dir==null)throw new Exception("Dossier photo indisponible");if(!dir.exists())dir.mkdirs();
            File photo=File.createTempFile("facture_"+System.currentTimeMillis(),".jpg",dir);receiptPath=photo.getAbsolutePath();
            cameraUri=FileProvider.getUriForFile(this,getPackageName()+".fileprovider",photo);
            Intent intent=new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);intent.putExtra(android.provider.MediaStore.EXTRA_OUTPUT,cameraUri);intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            startActivityForResult(intent,REQUEST_CAMERA);
        }catch(Exception e){Toast.makeText(this,"Impossible d'ouvrir l'appareil photo : "+e.getMessage(),Toast.LENGTH_LONG).show();}
    }
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){super.onActivityResult(requestCode,resultCode,data);if(requestCode!=REQUEST_CAMERA)return;if(resultCode==RESULT_OK&&!receiptPath.isEmpty()){readReceipt();}else{receiptPath="";Toast.makeText(this,"Photo annulée.",Toast.LENGTH_SHORT).show();}}
    private void readReceipt(){
        try{
            InputImage image=InputImage.fromFilePath(this,Uri.fromFile(new File(receiptPath)));
            TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS).process(image).addOnSuccessListener(result->{String raw=result.getText();if(raw.trim().isEmpty()){Toast.makeText(this,"Aucun texte détecté. Essaie avec une photo plus nette.",Toast.LENGTH_LONG).show();return;}fillFromOcr(raw);Toast.makeText(this,"Facture lue ! Vérifie les informations détectées.",Toast.LENGTH_LONG).show();}).addOnFailureListener(e->Toast.makeText(this,"Lecture impossible. La photo reste jointe à l'achat.",Toast.LENGTH_LONG).show());
        }catch(Exception e){Toast.makeText(this,"Erreur de lecture de la facture.",Toast.LENGTH_LONG).show();}
    }
    private void fillFromOcr(String raw){
        String[] lines=raw.split("\\r?\\n");
        String normalized=raw.toLowerCase(Locale.FRANCE);
        String seller=detectSeller(lines,normalized);
        if(seller!=null)sellerField.setText(seller);
        String date=detectFrenchDate(raw);
        if(date!=null)dateField.setText(date);
        String price=detectTotal(lines);
        if(price!=null)priceField.setText(price);
        String product=detectProduct(lines);
        productField.setText(product==null?"Article à identifier":product);
        yearsField.setText("2");
    }
    private String detectFrenchDate(String raw){
        Matcher numeric=Pattern.compile("(\\d{1,2})[./-](\\d{1,2})[./-](20\\d{2})").matcher(raw);
        if(numeric.find())return String.format(Locale.US,"%04d-%02d-%02d",Integer.parseInt(numeric.group(3)),Integer.parseInt(numeric.group(2)),Integer.parseInt(numeric.group(1)));
        String[] months={"janvier","février","mars","avril","mai","juin","juillet","août","septembre","octobre","novembre","décembre"};
        Matcher words=Pattern.compile("(?i)\\b(?:le\\s+)?(\\d{1,2})\\s+(janvier|février|fevrier|mars|avril|mai|juin|juillet|août|aout|septembre|octobre|novembre|décembre|decembre)\\s+(20\\d{2})").matcher(raw);
        if(words.find()){String month=words.group(2).toLowerCase(Locale.FRANCE);int m=0;for(int i=0;i<months.length;i++)if(months[i].equals(month)||months[i].replace("é","e").replace("û","u").equals(month)){m=i+1;break;}if(m>0)return String.format(Locale.US,"%04d-%02d-%02d",Integer.parseInt(words.group(3)),m,Integer.parseInt(words.group(1)));}
        return null;
    }
    private String detectSeller(String[] lines,String normalized){
        String[] brands={"Auchan","Carrefour","E.Leclerc","Leclerc","Intermarché","Lidl","Aldi","Fnac","Darty","Boulanger","Decathlon","IKEA","Cdiscount","Amazon"};
        for(String brand:brands)if(normalized.contains(brand.toLowerCase(Locale.FRANCE)))return brand;
        for(int i=0;i<Math.min(lines.length,7);i++){String s=lines[i].trim();if(s.length()>2&&s.length()<40&&!isNoise(s)&&!containsDate(s)&&!containsMoney(s)&&!s.matches(".*\\d{4,}.*"))return s;}
        return null;
    }
    private String detectTotal(String[] lines){
        Pattern money=Pattern.compile("(\\d{1,5}[,.]\\d{2})\\s*€?");
        for(String line:lines){String low=line.toLowerCase(Locale.FRANCE);if(low.contains("total")){Matcher m=money.matcher(line);String found=null;while(m.find())found=m.group(1);if(found!=null)return found.replace(',','.');}}
        for(String line:lines){String low=line.toLowerCase(Locale.FRANCE);if(low.contains("brut")||low.contains("net")||low.contains("tva"))continue;Matcher m=Pattern.compile("(\\d{1,5}[,.]\\d{2})\\s*€").matcher(line);String found=null;while(m.find())found=m.group(1);if(found!=null)return found.replace(',','.');}
        return null;
    }
    private String detectProduct(String[] lines){
        boolean itemSection=true;
        Pattern money=Pattern.compile("\\d{1,5}[,.]\\d{2}");
        for(String line:lines){String s=line.trim();String low=s.toLowerCase(Locale.FRANCE);
            if(low.matches(".*\\btotal\\b.*")){itemSection=false;continue;}
            if(!itemSection||s.length()<4||s.length()>65||isNoise(s)||!money.matcher(s).find())continue;
            if(low.contains("tva")||low.contains("carte")||low.contains("reçu")||low.contains("garantie")||low.contains("caisse")||low.contains("ticket")||low.contains("brut")||low.contains("net"))continue;
            String cleaned=s.replaceAll("\\s+\\d{1,5}[,.]\\d{2}\\s*€?\\s*$","").trim();
            if(cleaned.length()>=3&&!cleaned.matches("[0-9\\s./-]+")&&!cleaned.matches(".*\\d{6,}.*"))return cleaned;
        }
        return null;
    }
    private boolean isNoise(String s){String x=s.toLowerCase(Locale.FRANCE);String[] words={"vous avez été","accueilli","bienvenue","téléphone","www.","merci de votre visite","à bientôt","fidélité","articles","garantie légale","hôte","caisse","ticket"};for(String w:words)if(x.contains(w))return true;return false;}
    private boolean containsDate(String s){return detectFrenchDate(s)!=null;}
    private boolean containsMoney(String s){return Pattern.compile("\\d+[,.]\\d{2}").matcher(s).find();}
    private void save(){prefs.edit().putString("items",items.toString()).apply();}
}
