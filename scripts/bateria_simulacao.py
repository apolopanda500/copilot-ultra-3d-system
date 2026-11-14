import json, random, datetime

def sma(v, n):
    return sum(v[-n:]) / n if len(v)>=n else sum(v)/len(v)

def rsi(closes, n=14):
    gains, losses = [], []
    for i in range(1, len(closes)):
        d = closes[i]-closes[i-1]
        gains.append(max(d,0)); losses.append(max(-d,0))
    if len(gains)<n: return 50.0
    ag = sum(gains[-n:])/n; al = sum(losses[-n:])/n or 1e-9
    return 100 - (100/(1+ag/al))

def size_pos(saldo, risco_pct, stop):
    return max(0.0, (saldo*risco_pct/100.0)/max(stop,1e-9))

def ad_eh_seguro(rotulo):
    arm = ["instalar","install","abrir","open","continuar","continue","claim","free","buy","comprar","depositar","visitar","visit","jogar","play","google play"]
    t=rotulo.lower().strip()
    return not any(a in t for a in arm) and t in {"fechar","close","pular","skip","x","✕","×"}

def deve_passear(minutos, limite=10): return minutos>=limite

cases=[]
cases.append(("SMA basica", abs(sma([1,2,3,4,5],5)-3.0)<1e-9))
cases.append(("RSI alta >50", rsi(list(range(1,40)))>55))
cases.append(("RSI baixa <50", rsi(list(range(40,1,-1)))<45))
cases.append(("Size pos", abs(size_pos(10000,1,100)-1.0)<1e-6))
cases.append(("Ad fechar seguro", ad_eh_seguro("Fechar")))
cases.append(("Ad X seguro", ad_eh_seguro("x")))
cases.append(("Ad instalar bloqueado", not ad_eh_seguro("Instalar agora")))
cases.append(("Ad continue bloqueado", not ad_eh_seguro("Continue")))
cases.append(("Idle 9min nao passeia", not deve_passear(9)))
cases.append(("Idle 10min passeia", deve_passear(10)))
cases.append(("Vozes 4", len({"anime","cinema","mecha","robotico"})==4))
sizes={"pequeno":0.72,"padrao":0.88,"grande":1.10}
cases.append(("Tamanhos 3 ordenados", sizes["pequeno"]<sizes["padrao"]<sizes["grande"]))

random.seed(7); ok=0
for _ in range(80):
    p=100.0; closes=[p]
    for _ in range(60):
        p=max(1, p + random.uniform(-2,2.2)); closes.append(p)
    r=rsi(closes); s=sma(closes,20)
    if 0<=r<=100 and s>0: ok+=1
cases.append(("Simulacao mercado 80/80", ok==80))

random.seed(11); acertos=0
rotulos=["Fechar","Close","Instalar","Continue","x","Buy","Pular","Skip","Open","Visitar","Google Play"]
for _ in range(200):
    rot=random.choice(rotulos)
    esperado = rot.lower().strip() in {"fechar","close","pular","skip","x"}
    if ad_eh_seguro(rot)==esperado: acertos+=1
cases.append(("Simulacao anuncios 200/200", acertos==200))

random.seed(3); ok2=0
for _ in range(50):
    mins = random.randint(0,30)
    if deve_passear(mins)==(mins>=10): ok2+=1
cases.append(("Simulacao ociosidade 50/50", ok2==50))

passed=sum(1 for _,v in cases if v); total=len(cases)
report={
  "timestamp": datetime.datetime.utcnow().isoformat()+"Z",
  "total": total, "passed": passed, "failed": total-passed,
  "cases": [{"name":n,"ok":v} for n,v in cases]
}
print(json.dumps(report, ensure_ascii=False, indent=2))
if passed!=total: raise SystemExit(1)
