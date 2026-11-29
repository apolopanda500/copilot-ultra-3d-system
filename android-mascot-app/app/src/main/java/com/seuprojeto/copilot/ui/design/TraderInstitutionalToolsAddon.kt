package com.seuprojeto.copilot.ui.design

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import com.seuprojeto.copilot.MarketData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Ferramentas quantitativas educacionais. Nenhuma ordem real. */
object TraderInstitutionalToolsAddon {
    private fun dp(context: Context, v: Int): Int = (v * context.resources.displayMetrics.density).toInt()

    fun converterHoraParaRj(dateIso: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US)
            val data = parser.parse(dateIso) ?: return dateIso.substringAfter("T").take(5)
            SimpleDateFormat("HH:mm", Locale("pt", "BR")).apply { timeZone = TimeZone.getTimeZone("America/Sao_Paulo") }.format(data)
        } catch (_: Exception) { if (dateIso.contains("T")) dateIso.substringAfter("T").take(5) else "--:--" }
    }

    fun converterMsParaRj(ms: Long): String = SimpleDateFormat("HH:mm", Locale("pt", "BR")).apply { timeZone = TimeZone.getTimeZone("America/Sao_Paulo") }.format(Date(ms))

    private fun fmtPivo(v: Double): String = when {
        kotlin.math.abs(v) >= 1000.0 -> "%,.2f".format(v)
        kotlin.math.abs(v) >= 100.0 -> "%.2f".format(v)
        kotlin.math.abs(v) >= 10.0 -> "%.3f".format(v)
        else -> "%.4f".format(v)
    }

    fun criarPainelTraderInstitucional(context: Context, scope: CoroutineScope, highAnterior: Float, lowAnterior: Float, closeAnterior: Float): LinearLayout {
        val root = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        root.addView(criarCalendarioEconomicoCompacto(context, scope))
        root.addView(criarPivoPanel(context, highAnterior, lowAnterior, closeAnterior))
        root.addView(criarRiscoPanel(context))
        return root
    }

    fun criarCalendarioEconomicoCompacto(context: Context, scope: CoroutineScope): LinearLayout {
        val card = card(context, "#1E3254"); card.addView(TextView(context).apply { text = "Calendario Economico Compacto"; textSize = 12f; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setTextColor(Color.parseColor("#00E5FF")); setPadding(0,0,0,dp(context,6)) })
        val chips = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }; val lista = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }; var filtro = "Todos"
        val chipsViews = mutableListOf<TextView>()
        fun render(listaEventos: List<MarketData.CalendarioEvento>) { lista.removeAllViews(); val filtrados = if (filtro == "Todos") listaEventos else listaEventos.filter { it.impacto.equals(if (filtro == "Alto") "ALTO" else "MEDIO", true) || (filtro == "Medio" && it.impacto.equals("MEDIO", true)) }
            if (filtrados.isEmpty()) { lista.addView(TextView(context).apply { text = "Sem eventos reais no filtro."; textSize = 10.5f; setTextColor(Color.parseColor("#94A3B8")) }); return }
            addHeader(context, lista)
            filtrados.take(12).forEach { ev -> val row = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; minimumHeight = dp(context,30); setPadding(dp(context,6),dp(context,3),dp(context,6),dp(context,3)); background = GradientDrawable().apply { setColor(Color.parseColor("#0B1220")); setStroke(1, Color.parseColor("#1E3254")) } }
                row.addView(celula(context, converterMsParaRj(ev.dataHoraMs), 0.7f, Color.WHITE, true)); row.addView(celula(context, ev.moeda, 0.6f, Color.parseColor("#38BDF8"), false)); row.addView(celula(context, ev.titulo, 1.6f, Color.parseColor("#E2E8F0"), false)); row.addView(celula(context, ev.impacto, 0.7f, if (ev.impacto == "ALTO") Color.parseColor("#FF5252") else Color.parseColor("#FF9100"), true)); lista.addView(row) } }
        for (f in listOf("Todos", "Alto", "Medio")) { val tv = TextView(context).apply { text = f; textSize = 10f; gravity = Gravity.CENTER; typeface = Typeface.create("sans-serif-medium", Typeface.BOLD); setPadding(dp(context,6),dp(context,5),dp(context,6),dp(context,5)); background = GradientDrawable().apply { cornerRadius=dp(context,6).toFloat(); setColor(Color.parseColor("#131A2A")) }; layoutParams=LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,1f).apply{setMargins(2,0,2,0)}; setOnClickListener { filtro = f; chipsViews.forEach { v -> v.setTextColor(Color.parseColor("#94A3B8")) }; setTextColor(Color.WHITE); scope.launch { val evs = withContext(Dispatchers.IO) { runCatching { MarketData.fetchCalendario(false) }.getOrElse { emptyList() } }; render(evs) } } }; chipsViews.add(tv); chips.addView(tv) }
        val scrollChips = HorizontalScrollView(context).apply { isHorizontalScrollBarEnabled=false; addView(chips); setPadding(0,0,0,dp(context,6)) }; card.addView(scrollChips); card.addView(lista); chipsViews.firstOrNull()?.performClick(); return card
    }

    fun criarPivoPanel(context: Context, highAnterior: Float, lowAnterior: Float, closeAnterior: Float): LinearLayout {
        val pp = ((highAnterior + lowAnterior + closeAnterior) / 3f); val r1 = 2f * pp - lowAnterior; val s1 = 2f * pp - highAnterior
        val card = card(context, "#1E3254"); card.addView(TextView(context).apply { text = "Pivo Classico S1 / PP / R1"; textSize=12f; typeface=Typeface.create("sans-serif-medium",Typeface.BOLD); setTextColor(Color.parseColor("#38BDF8")); setPadding(0,0,0,dp(context,6)) })
        val row = LinearLayout(context).apply { orientation=LinearLayout.HORIZONTAL }
        row.addView(box(context,"S1",if (s1.isNaN()) "--" else fmtPivo(s1.toDouble()),"#FF5252","pivo_valor_s1")); row.addView(box(context,"PP",if (pp.isNaN()) "--" else fmtPivo(pp.toDouble()),"#FFD166","pivo_valor_pp")); row.addView(box(context,"R1",if (r1.isNaN()) "--" else fmtPivo(r1.toDouble()),"#00E676","pivo_valor_r1")); card.addView(row); card.addView(TextView(context).apply{text="Sem ordens reais.";textSize=10f;setTextColor(Color.parseColor("#94A3B8"));setPadding(0,dp(context,4),0,0)}); return card
    }

    /** Atualiza S1/PP/R1 com a última vela real carregada (sem gerar ordens). */
    fun atualizarPivos(root: android.view.View, high: Double, low: Double, close: Double) {
        if (!high.isFinite() || !low.isFinite() || !close.isFinite() || high <= 0.0 || low <= 0.0 || close <= 0.0) return
        val pp = (high + low + close) / 3.0
        val valores = mapOf(
            "pivo_valor_s1" to (2.0 * pp - high),
            "pivo_valor_pp" to pp,
            "pivo_valor_r1" to (2.0 * pp - low)
        )
        fun aplicar(view: android.view.View) {
            if (view is TextView) {
                val chave = view.tag as? String
                if (chave != null && valores.containsKey(chave)) view.text = fmtPivo(valores.getValue(chave))
            }
            if (view is android.view.ViewGroup) {
                for (i in 0 until view.childCount) aplicar(view.getChildAt(i))
            }
        }
        aplicar(root)
    }

    fun criarRiscoPanel(context: Context): LinearLayout {
        val card = card(context, "#1E3254"); card.addView(TextView(context).apply{text="Gestao de Risco & Tamanho";textSize=12f;typeface=Typeface.create("sans-serif-medium",Typeface.BOLD);setTextColor(Color.parseColor("#00E5FF"));setPadding(0,0,0,dp(context,6))})
        val row = LinearLayout(context).apply{orientation=LinearLayout.HORIZONTAL}; val saldo=input(context,"Saldo"); val risco=input(context,"Risco %"); val entrada=input(context,"Entrada"); val stop=input(context,"Stop"); row.addView(saldo);row.addView(risco);row.addView(entrada);row.addView(stop);card.addView(row)
        val out=TextView(context).apply{text="Calcula quantidade, sem enviar ordens.";textSize=10.5f;typeface=Typeface.MONOSPACE;setTextColor(Color.parseColor("#94A3B8"));setPadding(0,dp(context,4),0,dp(context,4))};card.addView(out)
        card.addView(TextView(context).apply{text="Calcular";textSize=11f;gravity=Gravity.CENTER;typeface=Typeface.create("sans-serif-medium",Typeface.BOLD);setTextColor(Color.WHITE);setPadding(dp(context,8),dp(context,7),dp(context,8),dp(context,7));background=GradientDrawable().apply{cornerRadius=dp(context,7).toFloat();setColor(Color.parseColor("#2962FF"))};setOnClickListener { val s=num(saldo.text.toString());val r=num(risco.text.toString());val e=num(entrada.text.toString());val st=num(stop.text.toString());if(s!=null&&r!=null&&e!=null&&st!=null&&kotlin.math.abs(e-st)>1e-9){val riscoValor=s*(r/100.0);val qty=riscoValor/kotlin.math.abs(e-st);out.text="Risco %.2f · Qtd %.4f · sem ordem real".format(riscoValor,qty);out.setTextColor(Color.parseColor("#00E676"))}else{out.text="Preencha saldo, risco %, entrada e stop.";out.setTextColor(Color.parseColor("#FF9100"))}}});return card
    }

    private fun addHeader(context: Context, lista: LinearLayout) { val row=LinearLayout(context).apply{orientation=LinearLayout.HORIZONTAL;setPadding(dp(context,6),dp(context,5),dp(context,6),dp(context,5));background=GradientDrawable().apply{setColor(Color.parseColor("#132038"));setStroke(1,Color.parseColor("#1E3254"))}};row.addView(celula(context,"HORA RJ",0.7f,Color.parseColor("#38BDF8"),true));row.addView(celula(context,"MOEDA",0.6f,Color.parseColor("#38BDF8"),true));row.addView(celula(context,"EVENTO",1.6f,Color.parseColor("#38BDF8"),true));row.addView(celula(context,"IMP.",0.7f,Color.parseColor("#38BDF8"),true));lista.addView(row) }
    private fun celula(context: Context, texto: String, peso: Float, cor:Int, bold:Boolean)=TextView(context).apply{text=texto;textSize=10.5f;setTextColor(cor);maxLines=1;ellipsize=android.text.TextUtils.TruncateAt.END;if(bold)typeface=Typeface.create(Typeface.DEFAULT,Typeface.BOLD);layoutParams=LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,peso)}
    private fun box(context: Context,k:String,v:String,cor:String,tag:String?=null)=LinearLayout(context).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(context,8),dp(context,6),dp(context,8),dp(context,6));background=GradientDrawable().apply{cornerRadius=dp(context,7).toFloat();setColor(Color.parseColor("#0A101D"));setStroke(1,Color.parseColor("#1E3254"))};layoutParams=LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,1f).apply{setMargins(2,0,2,0)};addView(TextView(context).apply{text=k;textSize=10f;setTextColor(Color.parseColor(cor))});addView(TextView(context).apply{text=v;textSize=11.5f;typeface=Typeface.MONOSPACE;setTextColor(Color.WHITE);if(tag!=null)this.tag=tag})}
    private fun input(context: Context,hintTxt:String)=EditText(context).apply{hint=hintTxt;textSize=10.5f;setTextColor(Color.WHITE);setHintTextColor(Color.parseColor("#64748B"));setPadding(dp(context,6),dp(context,5),dp(context,6),dp(context,5));background=GradientDrawable().apply{cornerRadius=dp(context,6).toFloat();setColor(Color.parseColor("#0A101D"));setStroke(1,Color.parseColor("#1E3254"))};layoutParams=LinearLayout.LayoutParams(0,LinearLayout.LayoutParams.WRAP_CONTENT,1f).apply{setMargins(2,0,2,0)}}
    private fun num(s:String):Double?=s.replace(",",".").toDoubleOrNull()
    private fun card(context: Context, borda:String)=LinearLayout(context).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(context,10),dp(context,9),dp(context,10),dp(context,9));background=GradientDrawable().apply{cornerRadius=dp(context,12).toFloat();setColor(Color.parseColor("#0C1324"));setStroke(dp(context,2),Color.parseColor(borda))};layoutParams=LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT).apply{setMargins(0,0,0,dp(context,8))}}
}
