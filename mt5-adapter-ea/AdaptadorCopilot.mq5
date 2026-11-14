//+------------------------------------------------------------------+
//| PROJETO: Copilot Ultra 3D System (Adaptador MT5)                 |
//| DESENVOLVEDOR & AUTOR: Henrique De Carvalho                      |
//| CONTATO / WHATSAPP: +55 (21) 98315-8911                          |
//| E-MAIL: rickjax123@gmail.com                                     |
//| PROPRIEDADE INTELECTUAL EXCLUSIVA - TODOS OS DIREITOS RESERVADOS |
//+------------------------------------------------------------------+

#property strict
#include <Trade\Trade.mqh>
CTrade trade;
input string HubURL = "https://koyeb.app"; input string ApiToken = "TOKEN_SECRETO_123"; input double PerdaMaximaDiariaReais = 500.0; input int MaxPosicoesSimultaneas = 3; double saldoInicialDia = 0;
int OnInit() { trade.SetAsyncMode(true); saldoInicialDia = AccountInfoDouble(ACCOUNT_BALANCE); EventSetMillisecondTimer(200); return(INIT_SUCCEEDED); }
void OnDeinit(const int reason) { EventKillTimer(); }
void OnTick() { VerificarBlindagemFinanceira(); }
void OnTimer() { VerificarBlindagemFinanceira(); char post[], result[]; string headers = "x-token: " + ApiToken + "

"; string result_headers; int res = WebRequest("GET", HubURL, headers, 500, post, result, result_headers); if(res == 200) { string json = CharArrayToString(result); if(StringFind(json, ""acao"") >= 0) { string acao = ExtrairJson(json, "acao"); string ativo = ExtrairJson(json, "ativo"); double vol = StringToDouble(ExtrairJson(json, "volume")); int sl = (int)StringToInteger(ExtrairJson(json, "sl_pontos")); int tp = (int)StringToInteger(ExtrairJson(json, "tp_pontos")); ExecutarDireto(acao, ativo, vol, sl, tp); } }
}
void ExecutarDireto(string acao, string ativo, double vol, int sl_pts, int tp_pts) { if(acao == "CLOSE_ALL") { FecharTodasPosicoes(); return; } SymbolSelect(ativo, true); double point = SymbolInfoDouble(ativo, SYMBOL_POINT); if(acao == "BUY") { double ask = SymbolInfoDouble(ativo, SYMBOL_ASK); double sl = (sl_pts > 0) ? ask - sl_pts * point : 0; double tp = (tp_pts > 0) ? ask + tp_pts * point : 0; trade.Buy(vol, ativo, ask, sl, tp, "Copilot Ultra"); } else if(acao == "SELL") { double bid = SymbolInfoDouble(ativo, SYMBOL_BID); double sl = (sl_pts > 0) ? bid + sl_pts * point : 0; double tp = (tp_pts > 0) ? bid - tp_pts * point : 0; trade.Sell(vol, ativo, bid, sl, tp, "Copilot Ultra"); } }
void VerificarBlindagemFinanceira() { double equity = AccountInfoDouble(ACCOUNT_EQUITY); if((PerdaMaximaDiariaReais > 0 && (equity - saldoInicialDia) <= -MathAbs(PerdaMaximaDiariaReais)) || (MaxPosicoesSimultaneas > 0 && PositionsTotal() > MaxPosicoesSimultaneas)) { FecharTodasPosicoes(); ExpertRemove(); } }
void FecharTodasPosicoes() { for(int i = PositionsTotal() - 1; i >= 0; i--) { ulong ticket = PositionGetTicket(i); if(PositionSelectByTicket(ticket)) trade.PositionClose(ticket); } }
string ExtrairJson(string json, string chave) { string busca = """ + chave + "":""; int inicio = StringFind(json, busca); if(inicio < 0) return ""; inicio += StringLen(busca); while(StringSubstr(json, inicio, 1) == " " || StringSubstr(json, inicio, 1) == """) inicio++; int fim = inicio; while(fim < StringLen(json)) { string c = StringSubstr(json, fim, 1); if(c == """ || c == "," || c == "}") break; fim++; } return StringSubstr(json, inicio, fim - inicio); }
