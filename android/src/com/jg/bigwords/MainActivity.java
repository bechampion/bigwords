package com.jg.bigwords;
import android.app.Activity;import android.graphics.Color;import android.os.Bundle;import android.speech.tts.TextToSpeech;import android.webkit.*;import java.util.Locale;
public class MainActivity extends Activity{
 WebView w;TextToSpeech tts;boolean ready=false;
 class Bridge{@JavascriptInterface public void listen(){runOnUiThread(()->{try{android.content.Intent i=new android.content.Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(android.speech.RecognizerIntent.EXTRA_LANGUAGE_MODEL,android.speech.RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);i.putExtra(android.speech.RecognizerIntent.EXTRA_PROMPT,"Say a word");startActivityForResult(i,7);}catch(Exception e){android.widget.Toast.makeText(MainActivity.this,"No speech recognizer available",1).show();}});}@JavascriptInterface public void speak(String s,String id){if(tts!=null&&ready){tts.setSpeechRate(0.8f);tts.speak(s,TextToSpeech.QUEUE_FLUSH,null,id);}}}
 protected void onCreate(Bundle b){super.onCreate(b);
  getWindow().setStatusBarColor(Color.parseColor("#1e1e2e"));getWindow().setNavigationBarColor(Color.parseColor("#181825"));
  tts=new TextToSpeech(this,st->{if(st==TextToSpeech.SUCCESS){tts.setLanguage(Locale.getDefault());ready=true;tts.setOnUtteranceProgressListener(new android.speech.tts.UtteranceProgressListener(){public void onStart(String u){}public void onDone(String u){done(u);}public void onError(String u){done(u);}});}});
  w=new WebView(this);w.setBackgroundColor(Color.parseColor("#1e1e2e"));
  WebSettings s=w.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setMediaPlaybackRequiresUserGesture(false);
  w.addJavascriptInterface(new Bridge(),"Android");
  w.setWebViewClient(new WebViewClient());w.setWebChromeClient(new WebChromeClient());
  setContentView(w);w.loadUrl("file:///android_asset/index.html");}
 protected void onActivityResult(int rq,int rs,android.content.Intent d){super.onActivityResult(rq,rs,d);
  if(rq==7&&rs==RESULT_OK&&d!=null){java.util.ArrayList<String> r=d.getStringArrayListExtra(android.speech.RecognizerIntent.EXTRA_RESULTS);
   if(r!=null&&!r.isEmpty()){String x=r.get(0).replace("\\","").replace("'","");w.evaluateJavascript("heard('"+x+"')",null);}}}
 void done(String u){runOnUiThread(()->w.evaluateJavascript("ttsDone('"+u+"')",null));}
 public void onBackPressed(){finish();}
 protected void onDestroy(){if(tts!=null)tts.shutdown();super.onDestroy();}
}
