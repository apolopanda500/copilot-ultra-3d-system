package com.seuprojeto.copilot.ui.design

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import android.widget.LinearLayout
import android.widget.TextView
import com.seuprojeto.copilot.MarketData
import com.seuprojeto.copilot.MiniChartView
import com.seuprojeto.copilot.automation.engine.AndroidExternalExecutionBridge
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL

data class NoticiaMercadoItem(val titulo: String, val fonte: String, val link: String)

object ChartFullscreenAndLiveNewsAddon {
    private fun dp(context: Context, v: Int): Int = (v * context.resources.displayMetrics.density).toInt()

    fun abrirGraficoEmTelaCheia(context: Context, chartView: MiniChartView, simboloAtual: String, onTrocarTimeframe: (String) -> Unit) {
        val parentOriginal = chartView.parent as? ViewGroup ?: return; val indexOriginal = parentOriginal.indexOfChild(chartView); val paramsOriginais = chartView.layoutParams
        parentOriginal.removeView(chartView)
        val dialog = Dialog(context, android.R.style.Theme_Black_NoTitleBar_Fullscreen); dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val fsRoot = LinearLayout(context).apply { orientation=LinearLayout.VERTICAL; setBackgroundColor(Color.parseColor("#0B0F19")); setPadding(dp(context,8),dp(context,8),dp(context,8),dp(context,8)) }
        val topBar = LinearLayout(context).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL; setPadding(dp(context,6),dp(context,4),dp(context,6),dp(context,6)) }; topBar.addView(TextView(context).apply{text=simboloAtual;textSize=13f;typeface=Typeface.create("sans-serif-medium",Typeface.BOLD);setTextColor(Color.WHITE);layoutParams=LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,1f)})
        fun pill(rotulo:String,cor:Int,onClick:()->Unit)=TextView(context).apply{text=rotulo;textSize=10.5f;typeface=Typeface.create("sans-serif-medium",Typeface.BOLD);setTextColor(cor);setPadding(dp(context,8),dp(context,5),dp(context,8),dp(context,5));background=GradientDrawable().apply{cornerRadius=dp(context,6).toFloat();setColor(Color.parseColor("#182032"));setStroke(1,Color.parseColor("#2A3958"))};layoutParams=LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,LinearLayout.LayoutParams.WRAP_CONTENT).apply{setMargins(dp(context,4),0,0,0)};setOnClickListener{onClick()}}
        topBar.addView(pill("fx",Color.parseColor("#38BDF8")){TradingViewProWorkspaceEngine.abrirModalIndicadoresTv(context){chartView.postInvalidate();chartView.invalidate()}});topBar.addView(pill("Fibo",Color.parseColor("#FFD600")){ChartProAnalyticsOverlay.mostrarFibonacciAuto=!ChartProAnalyticsOverlay.mostrarFibonacciAuto;chartView.postInvalidate();chartView.invalidate()});topBar.addView(pill("Sair",Color.parseColor("#FF5252")){dialog.dismiss()});fsRoot.addView(topBar)
        val rowTfs=LinearLayout(context).apply{orientation=LinearLayout.HORIZONTAL;setPadding(0,0,0,dp(context,6))};for(tf in MarketData.TIMEFRAMES){rowTfs.addView(TextView(context).apply{text=tf.rotulo;textSize=10.5f;gravity=Gravity.CENTER;typeface=Typeface.create("sans-serif-medium",Typeface.BOLD);setTextColor(Color.parseColor("#CBD5E1"));setPadding(dp(context,4),dp(context,5),dp(context,4),dp(context,5));background=GradientDrawable().apply{cornerRadius=dp(context,6).toFloat();setColor(Color.parseColor("#131A2A"))};layoutParams=LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,1f).apply{setMargins(2,0,2,0)};setOnClickListener{onTrocarTimeframe(tf.id);chartView.postInvalidate();chartView.invalidate()}})};fsRoot.addView(rowTfs)
        chartView.layoutParams=LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,0,1f);fsRoot.addView(chartView)
        dialog.setOnDismissListener{fsRoot.removeView(chartView);chartView.layoutParams=paramsOriginais;parentOriginal.addView(chartView,indexOriginal.coerceIn(0,parentOriginal.childCount));chartView.postInvalidate();chartView.invalidate()};dialog.setContentView(fsRoot);dialog.show()
    }

    fun criarCardNoticiasTempoReal(context: Context, scope: CoroutineScope): LinearLayout {
        val card=LinearLayout(context).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(context,10),dp(context,9),dp(context,10),dp(context,9));background=GradientDrawable().apply{cornerRadius=dp(context,12).toFloat();setColor(Color.parseColor("#0C1324"));setStroke(dp(context,2),Color.parseColor("#1E3254"))};layoutParams=LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT).apply{setMargins(0,0,0,dp(context,8))}}
        val header=LinearLayout(context).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;setPadding(0,0,0,dp(context,6))};header.addView(TextView(context).apply{text="Noticias do Mercado";textSize=12f;typeface=Typeface.create("sans-serif-medium",Typeface.BOLD);setTextColor(Color.WHITE);layoutParams=LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,1f)})
        val btn=TextView(context).apply{text="Atualizar";textSize=10f;typeface=Typeface.create("sans-serif-medium",Typeface.BOLD);setTextColor(Color.parseColor("#00E5FF"));setPadding(dp(context,8),dp(context,4),dp(context,8),dp(context,4));background=GradientDrawable().apply{cornerRadius=dp(context,6).toFloat();setColor(Color.parseColor("#132038"))}};header.addView(btn);card.addView(header)
        val lista=LinearLayout(context).apply{orientation=LinearLayout.VERTICAL};card.addView(lista)
        fun carregar(){lista.removeAllViews();lista.addView(TextView(context).apply{text="Buscando manchetes...";textSize=10.5f;setTextColor(Color.parseColor("#94A3B8"))});scope.launch(Dispatchers.IO){val itens=buscarManchetesReaisEconomia();withContext(Dispatchers.Main){lista.removeAllViews();if(itens.isEmpty())lista.addView(TextView(context).apply{text="Sem manchetes no momento.";textSize=10.5f;setTextColor(Color.parseColor("#94A3B8"))}) else itens.take(6).forEachIndexed{idx,n->val row=LinearLayout(context).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(context,8),dp(context,6),dp(context,8),dp(context,6));background=GradientDrawable().apply{setColor(if(idx%2==0)Color.parseColor("#0B1220")else Color.parseColor("#0F182B"));setStroke(1,Color.parseColor("#1E3254"))};addView(TextView(context).apply{text=n.titulo;textSize=11f;typeface=Typeface.create("sans-serif-medium",Typeface.BOLD);setTextColor(Color.parseColor("#E2E8F0"))});addView(TextView(context).apply{text=n.fonte+" - Toque para ler";textSize=9.5f;setTextColor(Color.parseColor("#38BDF8"));setPadding(0,dp(context,2),0,0)});setOnClickListener{if(n.link.startsWith("http"))AndroidExternalExecutionBridge.abrirNoNavegadorReal(context,n.link)}};lista.addView(row)}}}}
        btn.setOnClickListener{carregar()};carregar();return card
    }

    private fun buscarManchetesReaisEconomia(): List<NoticiaMercadoItem> {
        val lista=mutableListOf<NoticiaMercadoItem>()
        try {
            val url=URL("https://news.google.com/rss/search?q=economia&hl=pt-BR&gl=BR&ceid=BR:pt-419");val conn=(url.openConnection() as HttpURLConnection).apply{setRequestProperty("User-Agent","CopilotUltra3D/12.3");connectTimeout=8000;readTimeout=10000}
            if(conn.responseCode==200){val xml=conn.inputStream.bufferedReader().use{it.readText()};val parser=XmlPullParserFactory.newInstance().newPullParser();parser.setInput(StringReader(xml));var dentro=false;var titulo="";var link="";var event=parser.eventType
                while(event!=XmlPullParser.END_DOCUMENT&&lista.size<8){val tag=parser.name?:"";when(event){XmlPullParser.START_TAG->{if(tag=="item")dentro=true else if(dentro&&tag=="title")titulo=parser.nextText().trim() else if(dentro&&tag=="link")link=parser.nextText().trim()};XmlPullParser.END_TAG->{if(tag=="item"){if(titulo.isNotEmpty()&&link.isNotEmpty()){val partes=titulo.split(" - ");lista.add(NoticiaMercadoItem(partes.dropLast(1).joinToString(" - ").ifEmpty{titulo},if(partes.size>1)partes.last()else "Mercado & Economia",link))};dentro=false;titulo="";link=""}}};event=parser.next()}}
        }catch(_:Exception){}
        return lista
    }
}
