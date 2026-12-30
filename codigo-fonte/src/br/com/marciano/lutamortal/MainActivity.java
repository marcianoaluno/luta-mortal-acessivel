package br.com.marciano.lutamortal;
import android.app.Activity;import android.content.*;import android.graphics.*;import android.media.*;import android.net.Uri;import android.os.*;import android.speech.tts.TextToSpeech;import android.view.*;import android.widget.*;
import java.util.*;
// Luta Mortal Acessível - jogo de pancadaria um contra um, criado por Marciano dos Santos.
// Lutadores e nomes originais. Adversário em estéreo, narrador curto, sons reais.
public class MainActivity extends Activity implements TextToSpeech.OnInitListener{
 static final String NOME="Luta Mortal Acessível";
 TextToSpeech tts;Handler h=new Handler(Looper.getMainLooper());Random rnd=new Random();
 SoundPool pool;HashMap<String,Integer> sons=new HashMap<>();MediaPlayer torcidaFundo;
 SharedPreferences prefs;Vibrator vibrador;TextView info,status;ArenaView arena;
 // lutadores do jogador: nome, estilo, especial, som do especial, força, velocidade, vida
 String[][] lutadores={
  {"Brasa","lutador do fogo, soco pesado","Bola de Fogo","fogo","9","6","105"},
  {"Nevasca","lutadora do gelo, rápida e fria","Lança de Gelo","gelo","7","9","95"},
  {"Faísca","lutador do raio, o mais rápido","Descarga Elétrica","raio","7","10","90"},
  {"Corrente","lutador da corrente, alcança de longe","Corrente Presa","corrente","8","7","100"},
  {"Vendaval","lutadora do vento, empurra o adversário","Furacão","vento","7","8","98"},
  {"Muralha","lutador da força bruta, aguenta muita pancada","Terremoto","forca","10","5","120"}};
 // adversários do campeonato: nome, estilo, som do especial, vida, dano, rapidez (ms), defesa %, agressividade %
 String[][] adversarios={
  {"Bento Punho","brigão de rua, lento","forca","85","6","1500","10","45"},
  {"Lina Veloz","rápida nos chutes","vento","90","7","1350","15","55"},
  {"Rocha","pesado e resistente","forca","115","8","1400","25","50"},
  {"Sombra","some e ataca de surpresa","vento","100","9","1200","30","60"},
  {"Fera do Beco","agressivo, não para de avançar","fogo","110","10","1150","20","75"},
  {"Capitã Vendaval","controla a distância com vento","vento","115","10","1100","35","65"},
  {"Mestre Ferro","defende muito e contra-ataca","corrente","125","11","1050","50","60"},
  {"Rainha Nevasca","gelo que congela e atrasa","gelo","130","12","1000","40","70"},
  {"General Brasa","fogo forte e pouca piedade","fogo","140","13","950","45","80"},
  {"Trovão Negro","raio rápido que não avisa","raio","145","13","930","45","78"},
  {"Dona Corrente","prende e puxa de longe","corrente","150","14","920","50","72"},
  {"Urso da Montanha","força bruta e muita vida","forca","175","14","960","40","70"},
  {"Viúva Gelada","gelo silencioso que congela","gelo","155","14","900","50","75"},
  {"Falcão Veloz","voa em cima sem parar","vento","145","13","830","45","82"},
  {"Capitão Tempestade","raio e vento em sequência","raio","160","15","880","50","80"},
  {"Brasa Negra","fogo escuro, agressiva demais","fogo","165","16","870","48","84"},
  {"Mestre das Correntes","defende quase tudo e prende","corrente","170","15","860","58","76"},
  {"Rainha do Furacão","vento que empurra e derruba","vento","165","16","840","55","82"},
  {"General do Gelo Eterno","o gelo mais forte do campeonato","gelo","180","17","830","58","85"},
  {"Imperador da Arena","o chefão final, forte, rápido e esperto","raio","200","18","780","62","88"}};
 int lutador=0,adversario=0,vitoriasCamp=0,geracaoEntre=0;boolean campeonato=true,manterCamp=false,lutando=false,pausado=false,roundAtivo=false,aguardandoFinal=false,entreLutas=false;
 int vidaJog=100,vidaJogMax=100,vidaAdv=100,vidaAdvMax=100,energia=30,distancia=3,roundsJog=0,roundsAdv=0,round=1,tempo=60;
 float ladoAdv=0.7f;long ultimoGolpe=0,defesaAte=0,congeladoAte=0;int marcoJog=100,marcoAdv=100;String ataquePendente=null;
 public void onCreate(Bundle b){super.onCreate(b);
  prefs=getSharedPreferences("lutamortal",MODE_PRIVATE);lutador=prefs.getInt("lutador",0);
  vibrador=(Vibrator)getSystemService(VIBRATOR_SERVICE);
  pool=new SoundPool.Builder().setMaxStreams(8).setAudioAttributes(new AudioAttributes.Builder()
   .setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();
  String[] nomes={"soco","soco2","chute","erro_ar","defesa","pulo","queda","grito","gongo","torcida","fogo","gelo","raio","corrente","vento","forca","golpe_final","impacto","passos","dano","aplausos","derrota","vitoria"};
  for(String n:nomes){int id=getResources().getIdentifier(n,"raw",getPackageName());if(id!=0)sons.put(n,pool.load(this,id,1));}
  tts=new TextToSpeech(this,this);menu();}
 public void onInit(int s){if(s==TextToSpeech.SUCCESS){tts.setLanguage(new Locale("pt","BR"));tts.setSpeechRate(1.25f);
  falar("Bem-vindo ao "+NOME+"! Pancadaria um contra um, só pelo ouvido. "+(temSalvo()?"Campeonato salvo com "+lutadores[Math.max(0,Math.min(lutadores.length-1,prefs.getInt("camp_lutador",lutador)))][0]+": adversário "+(adversarioSalvo()+1)+" de "+adversarios.length+", "+adversarios[adversarioSalvo()][0]+". Aperte Continuar campeonato para retomar.":"Campeonato com "+adversarios.length+" adversários. Aperte Novo campeonato para começar."));}}
 int progresso(){return Math.max(0,Math.min(adversarios.length-1,prefs.getInt("progresso",0)));}
 int adversarioSalvo(){return Math.max(0,Math.min(adversarios.length-1,prefs.getInt("camp_adversario",progresso())));}
 boolean temSalvo(){return prefs.getBoolean("camp_salvo",false)||progresso()>0;}
 int vitoriasSalvas(){return prefs.getInt("camp_vitorias",adversarioSalvo());}
 void salvarCampeonato(boolean anunciar){
  int adv=campeonato?adversario:adversarioSalvo();
  int vit=campeonato?vitoriasCamp:vitoriasSalvas();
  int lut=campeonato?lutador:prefs.getInt("camp_lutador",lutador);
  prefs.edit().putBoolean("camp_salvo",true).putInt("camp_lutador",lut)
   .putInt("camp_adversario",adv).putInt("camp_vitorias",vit).putInt("progresso",adv).apply();
  if(anunciar)falar("Campeonato salvo! Lutador "+lutadores[lut][0]+", adversário "+(adv+1)+" de "+adversarios.length+
   ", "+adversarios[adv][0]+", "+vit+" vitórias. Pode fechar o aplicativo e depois apertar Continuar campeonato.");}
 void falar(String t){if(tts!=null)tts.speak(t,TextToSpeech.QUEUE_FLUSH,null,"m");}
 void falarDepois(String t){if(tts!=null)tts.speak(t,TextToSpeech.QUEUE_ADD,null,"m");}
 void vibrar(long ms){try{if(vibrador!=null)vibrador.vibrate(VibrationEffect.createOneShot(ms,VibrationEffect.DEFAULT_AMPLITUDE));}catch(Exception e){}}
 void tocar(String nome,float pan,float vol){Integer id=sons.get(nome);if(id==null||pool==null)return;
  float e=vol*(pan<0?1f:1f-pan*0.75f),d=vol*(pan>0?1f:1f+pan*0.75f);
  pool.play(id,Math.max(0.05f,e),Math.max(0.05f,d),1,0,1f);}
 void tocar(String nome){tocar(nome,0f,1f);}
 LinearLayout tela(String titulo){ScrollView sv=new ScrollView(this);LinearLayout l=new LinearLayout(this);
  l.setOrientation(LinearLayout.VERTICAL);l.setPadding(30,30,30,30);l.setBackgroundColor(Color.rgb(26,10,10));
  TextView t=new TextView(this);t.setText(titulo);t.setTextSize(34);t.setTextColor(Color.rgb(255,190,40));
  t.setGravity(Gravity.CENTER);t.setTypeface(Typeface.DEFAULT_BOLD);t.setContentDescription(titulo);l.addView(t);
  info=new TextView(this);info.setTextSize(22);info.setTextColor(Color.WHITE);info.setGravity(Gravity.CENTER);
  info.setPadding(0,20,0,20);l.addView(info);sv.addView(l);setContentView(sv);return l;}
 Button botao(LinearLayout l,String texto,View.OnClickListener c){Button b=new Button(this);b.setText(texto);
  b.setTextSize(26);b.setMinHeight(140);b.setContentDescription(texto);b.setOnClickListener(c);
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,12,0,12);b.setLayoutParams(p);l.addView(b);return b;}
 void pararTudo(){lutando=false;roundAtivo=false;entreLutas=false;geracaoEntre++;h.removeCallbacksAndMessages(null);
  if(torcidaFundo!=null){try{torcidaFundo.stop();torcidaFundo.release();}catch(Exception e){}torcidaFundo=null;}}
 void menu(){pararTudo();LinearLayout l=tela(NOME);
  arena=new ArenaView(this);arena.setContentDescription("Desenho de uma arena de luta com dois lutadores frente a frente e torcida atrás.");
  float dens=getResources().getDisplayMetrics().density;
  l.addView(arena,new LinearLayout.LayoutParams(-1,(int)(240*dens)));
  info.setText("Pancadaria um contra um, só pelo ouvido. Seu lutador: "+lutadores[lutador][0]+", "+lutadores[lutador][1]+".\n"+
   (temSalvo()?"Campeonato salvo com "+lutadores[Math.max(0,Math.min(lutadores.length-1,prefs.getInt("camp_lutador",lutador)))][0]+": adversário "+(adversarioSalvo()+1)+" de "+adversarios.length+", "+adversarios[adversarioSalvo()][0]+", "+vitoriasSalvas()+" vitórias."
              :"Campeonato com "+adversarios.length+" adversários, um atrás do outro até você perder ou virar campeão."));
  if(temSalvo())botao(l,"Continuar campeonato, adversário "+(adversarioSalvo()+1)+" de "+adversarios.length+", "+adversarios[adversarioSalvo()][0],v->continuarCampeonato());
  botao(l,"Novo campeonato, "+adversarios.length+" adversários um atrás do outro",v->escolherLutador(true));
  if(temSalvo())botao(l,"Salvar campeonato",v->salvarCampeonato(true));
  botao(l,"Luta rápida separada, não mexe no campeonato",v->escolherLutador(false));
  botao(l,"Como jogar",v->comoJogar());
  botao(l,"Sobre o criador",v->sobre());}
 void escolherLutador(boolean camp){escolherLutador(camp,false);}
 void escolherLutador(boolean camp,boolean manter){campeonato=camp;manterCamp=manter;pararTudo();LinearLayout l=tela("Escolha seu lutador");
  info.setText(camp?(manter?"Trocar de lutador no campeonato, continuando contra "+adversarios[adversario][0]+", adversário "+(adversario+1)+" de "+adversarios.length+"."
                    :"Novo campeonato: "+adversarios.length+" adversários um atrás do outro, anunciando o próximo a cada vitória, até você perder ou derrotar o Imperador da Arena.")
                    :"Luta rápida separada, contra adversário sorteado. Não avança, não altera e não mistura com o campeonato salvo.");
  falar("Escolha seu lutador. São "+lutadores.length+" lutadores.");
  for(int i=0;i<lutadores.length;i++){final int ii=i;String[] f=lutadores[i];
   botao(l,f[0]+", "+f[1]+". Especial: "+f[2]+". Força "+f[4]+", velocidade "+f[5]+", vida "+f[6]+".",
    v->{lutador=ii;prefs.edit().putInt("lutador",ii).apply();
     if(campeonato&&!manterCamp){adversario=0;vitoriasCamp=0;salvarCampeonato(false);}
     iniciarLuta();});}
  botao(l,"Voltar ao menu",v->menu());}
 void comoJogar(){pararTudo();LinearLayout l=tela("Como jogar");
  String texto="Use fones de ouvido. O adversário fica em estéreo: se você ouve os passos e a respiração dele na direita, ele está na direita. "
   +"A distância importa: soco só acerta de perto, chute acerta um pouco mais longe, e o especial alcança de longe. Se estiver longe, o narrador avisa e você aperta Avançar. "
   +"Botões da luta: Soco, Chute, Voadora, Defender, Especial, Avançar, Recuar e Vida, que anuncia o placar. Um dedo de cada vez. "
   +"Quando ouvir o adversário gritar e preparar o golpe, aperte Defender rápido para apanhar bem menos. "
   +"Acertar golpes enche sua energia. Com energia pela metade ou mais, o Especial fica liberado. "
   +"Cada round dura 60 segundos. Quem zerar a vida do outro, ou tiver mais vida no fim do tempo, ganha o round. Quem ganhar dois rounds ganha a luta. "
   +"No fim da luta, se você vencer, vem o grito Acaba com ele, e aí você aperta o botão Golpe final. "
   +"No campeonato são "+adversarios.length+" adversários, cada vez mais fortes, até o Imperador da Arena. Venceu uma luta, o jogo anuncia o próximo adversário e já segue para a próxima, sucessivamente, até você perder. "
   +"O botão Salvar campeonato guarda seu lutador, o adversário atual e suas vitórias. Depois, mesmo fechando o aplicativo, o botão Continuar campeonato no menu retoma de onde você parou. "
   +"A luta rápida é separada: é só uma partida sorteada e não mexe no campeonato salvo. Boa pancadaria!";
  info.setText(texto);falar(texto);
  botao(l,"Novo campeonato",v->escolherLutador(true));
  botao(l,"Voltar ao menu",v->menu());}
 void sobre(){pararTudo();LinearLayout l=tela("Sobre o criador");
  info.setText(NOME+", criado por Marciano dos Santos, natural de Maceió, Alagoas. Professor, pessoa com deficiência visual, "
   +"pai de Evelyn, Lucas e Eloá. Formado em Análise de Sistemas e em Serviço Social, pós-graduado em Docência da Educação "
   +"e especialista em acessibilidade.");
  falar(info.getText().toString());
  botao(l,"Falar com Marciano no WhatsApp, (82) 99655-0478",
   v->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://wa.me/5582996550478"))));
  botao(l,"Voltar",v->menu());}
 void iniciarLuta(){pararTudo();
  if(!campeonato)adversario=rnd.nextInt(adversarios.length);
  // no campeonato, adversario já vem do novo campeonato, da troca de lutador ou do salvo
  roundsJog=0;roundsAdv=0;round=1;energia=30;aguardandoFinal=false;
  telaLuta();
  if(campeonato)falar("Campeonato, luta "+(adversario+1)+" de "+adversarios.length+". "+lutadores[lutador][0]+" contra "+adversarios[adversario][0]+", "+adversarios[adversario][1]+".");
  else falar("Luta rápida separada, não mexe no campeonato. "+lutadores[lutador][0]+" contra "+adversarios[adversario][0]+", "+adversarios[adversario][1]+".");
  h.postDelayed(this::novoRound,3800);}
 void continuarCampeonato(){pararTudo();campeonato=true;manterCamp=true;
  lutador=Math.max(0,Math.min(lutadores.length-1,prefs.getInt("camp_lutador",lutador)));
  adversario=adversarioSalvo();vitoriasCamp=vitoriasSalvas();
  roundsJog=0;roundsAdv=0;round=1;energia=30;aguardandoFinal=false;
  telaLuta();
  falar("Continuando o campeonato de onde você parou. "+vitoriasCamp+" vitórias. Luta "+(adversario+1)+" de "+adversarios.length+
   ": "+lutadores[lutador][0]+" contra "+adversarios[adversario][0]+", "+adversarios[adversario][1]+".");
  h.postDelayed(this::novoRound,3200);}
 void telaLuta(){LinearLayout l=tela(lutadores[lutador][0]+" contra "+adversarios[adversario][0]);
  info.setText(campeonato?"Campeonato, luta "+(adversario+1)+" de "+adversarios.length+". Vitórias: "+vitoriasCamp+"."
                          :"Luta rápida separada. Não altera o campeonato salvo.");
  arena=new ArenaView(this);arena.setContentDescription("Desenho da arena com os dois lutadores frente a frente.");
  float dens=getResources().getDisplayMetrics().density;
  l.addView(arena,new LinearLayout.LayoutParams(-1,(int)(200*dens)));
  status=new TextView(this);status.setTextSize(26);status.setTextColor(Color.rgb(255,220,90));
  status.setGravity(Gravity.CENTER);status.setPadding(0,10,0,10);l.addView(status);
  String[][] botoes={{"Soco","soco"},{"Chute","chute"},{"Voadora","voadora"},{"Defender","defender"},
   {"Especial, "+lutadores[lutador][2],"especial"},{"Avançar","avancar"},{"Recuar","recuar"},{"Vida, ouvir placar","vida"}};
  for(int i=0;i<botoes.length;i+=2){LinearLayout linha=new LinearLayout(this);linha.setOrientation(LinearLayout.HORIZONTAL);
   for(int j=i;j<Math.min(i+2,botoes.length);j++){final String acao=botoes[j][1];
    Button b=new Button(this);b.setText(botoes[j][0]);b.setTextSize(24);b.setTypeface(Typeface.DEFAULT_BOLD);
    b.setTextColor(Color.WHITE);b.setBackgroundColor(j%2==0?Color.rgb(170,30,30):Color.rgb(40,60,150));
    b.setMinHeight((int)(150*dens));b.setContentDescription(botoes[j][0]);
    LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(6,10,6,10);b.setLayoutParams(p);
    b.setOnClickListener(v->acao(acao));linha.addView(b);}
   l.addView(linha);}
  botao(l,"Pausar ou continuar",v->{pausado=!pausado;falar(pausado?"Pausado.":"Valendo!");});
  if(campeonato)botao(l,"Salvar campeonato",v->salvarCampeonato(true));
  botao(l,"Sair para o menu",v->menu());}
 void novoRound(){vidaJogMax=Integer.parseInt(lutadores[lutador][6]);vidaJog=vidaJogMax;
  vidaAdvMax=Integer.parseInt(adversarios[adversario][3]);vidaAdv=vidaAdvMax;
  energia=Math.max(energia,30);distancia=3;tempo=60;marcoJog=100;marcoAdv=100;ataquePendente=null;
  ladoAdv=rnd.nextBoolean()?0.7f:-0.7f;pausado=false;lutando=true;roundAtivo=false;
  atualizarStatus();if(arena!=null)arena.invalidate();
  tocar("torcida",0,0.8f);
  falar("Round "+round+". "+lutadores[lutador][0]+" contra "+adversarios[adversario][0]+", "+adversarios[adversario][1]+". Prepare-se!");
  h.postDelayed(()->{if(!lutando)return;tocar("gongo");falar("Lutem!");roundAtivo=true;
   iniciarTorcida();h.postDelayed(this::tiqueTempo,1000);agendarAdversario();},2600);}
 void iniciarTorcida(){try{if(torcidaFundo!=null)return;
   torcidaFundo=MediaPlayer.create(this,R.raw.torcida);torcidaFundo.setLooping(true);
   torcidaFundo.setVolume(0.12f,0.12f);torcidaFundo.start();}catch(Exception e){}}
 String placar(){return "Round "+round+". Você "+vidaJog+" de vida, "+adversarios[adversario][0]+" "+vidaAdv+
  ". Energia "+energia+". Tempo "+tempo+" segundos. Rounds: você "+roundsJog+", adversário "+roundsAdv+".";}
 void atualizarStatus(){if(status!=null){status.setText("Você "+vidaJog+"  x  "+vidaAdv+" "+adversarios[adversario][0]
   +"\nEnergia "+energia+"   Tempo "+tempo);
  status.setContentDescription(placar());}}
 void tiqueTempo(){if(!lutando||!roundAtivo)return;if(pausado){h.postDelayed(this::tiqueTempo,500);return;}
  tempo--;atualizarStatus();
  if(tempo==10)falar("Dez segundos!");
  if(tempo<=0){fimRound(vidaJog>=vidaAdv,"Tempo esgotado!");return;}
  h.postDelayed(this::tiqueTempo,1000);}
 boolean podeAgir(long cooldown){long agora=System.currentTimeMillis();
  if(!roundAtivo||pausado)return false;
  if(agora<congeladoAte){falar("Você está congelado!");return false;}
  if(agora-ultimoGolpe<cooldown)return false;ultimoGolpe=agora;return true;}
 void acao(String a){
  if(aguardandoFinal){if(a.equals("especial")||a.equals("soco"))golpeFinal();return;}
  switch(a){
   case "vida":falar(placar());return;
   case "avancar":if(!podeAgir(350))return;if(distancia>0){distancia--;tocar("passos",0,0.7f);
     falar(distancia==0?"Colado nele!":distancia<=2?"Perto, pode bater!":"Avançando.");}else falar("Já está colado!");return;
   case "recuar":if(!podeAgir(350))return;if(distancia<5){distancia++;tocar("passos",0,0.7f);
     falar("Recuando.");}else falar("Já está longe!");return;
   case "defender":if(!roundAtivo||pausado)return;defesaAte=System.currentTimeMillis()+1000;
     tocar("defesa");falar("Defendendo!");return;
   case "soco":if(!podeAgir(450))return;golpeJogador("soco",2,6+rnd.nextInt(5),"Soco");return;
   case "chute":if(!podeAgir(700))return;golpeJogador("chute",3,9+rnd.nextInt(6),"Chute");return;
   case "voadora":if(!podeAgir(900))return;tocar("pulo");golpeJogador("impacto",3,12+rnd.nextInt(7),"Voadora");return;
   case "especial":if(!podeAgir(1200))return;
     if(energia<50){falar("Energia fraca, "+energia+". Bata mais para encher!");return;}
     energia-=50;tocar(lutadores[lutador][3],ladoAdv,1f);vibrar(120);
     h.postDelayed(()->danoNoAdversario(16+rnd.nextInt(9),lutadores[lutador][2],true),450);
     atualizarStatus();return;}}
 void golpeJogador(String som,int alcance,int dano,String nome){
  if(distancia>alcance){tocar("erro_ar");falar(nome+" no ar! Longe demais, avance!");return;}
  int defesaAdv=Integer.parseInt(adversarios[adversario][6]);
  if(rnd.nextInt(100)<defesaAdv){tocar("defesa",ladoAdv,1f);falar("Ele defendeu!");energia=Math.min(100,energia+4);return;}
  tocar(som,ladoAdv,1f);danoNoAdversario(dano,nome,false);}
 void danoNoAdversario(int dano,String nome,boolean especial){
  if(!roundAtivo)return;
  dano=(int)Math.round(dano*(0.7+Integer.parseInt(lutadores[lutador][4])*0.05));
  vidaAdv=Math.max(0,vidaAdv-dano);energia=Math.min(100,energia+(especial?0:9));
  tocar(rnd.nextBoolean()?"soco2":"impacto",ladoAdv,0.9f);tocar("grito",ladoAdv,0.7f);vibrar(60);
  if(especial&&lutadores[lutador][3].equals("vento")&&distancia<5)distancia++;
  if(especial&&lutadores[lutador][3].equals("corrente"))distancia=1;
  falar(nome+" acertou! "+adversarios[adversario][0]+" com "+vidaAdv+" de vida.");
  marcos();atualizarStatus();if(arena!=null)arena.invalidate();
  if(vidaAdv<=0)fimRound(true,"Nocaute!");}
 void marcos(){int pj=vidaJog*100/Math.max(1,vidaJogMax),pa=vidaAdv*100/Math.max(1,vidaAdvMax);
  for(int m:new int[]{75,50,25}){if(marcoAdv>m&&pa<=m&&vidaAdv>0)falarDepois("Ele está com "+pa+" por cento de vida!");
   if(marcoJog>m&&pj<=m&&vidaJog>0)falarDepois("Cuidado! Você está com "+pj+" por cento de vida!");}
  marcoAdv=Math.min(marcoAdv,pa);marcoJog=Math.min(marcoJog,pj);}
 void agendarAdversario(){if(!lutando||!roundAtivo)return;
  long base=Long.parseLong(adversarios[adversario][5]);
  h.postDelayed(this::turnoAdversario,(long)(base*(0.75+rnd.nextDouble()*0.6)));}
 void turnoAdversario(){if(!lutando||!roundAtivo)return;if(pausado){agendarAdversario();return;}
  String[] adv=adversarios[adversario];int agress=Integer.parseInt(adv[7]);
  // muda de lado às vezes, audível nos passos
  if(rnd.nextInt(100)<30){ladoAdv=ladoAdv>0?-0.7f:0.7f;tocar("passos",ladoAdv,0.9f);
   if(rnd.nextInt(100)<60)falar(ladoAdv>0?"Ele vem pela direita!":"Ele vem pela esquerda!");}
  int sorte=rnd.nextInt(100);
  if(distancia>3&&sorte<70){distancia--;tocar("passos",ladoAdv,1f);
   if(distancia==3)falar(ladoAdv>0?"Ele se aproxima pela direita!":"Ele se aproxima pela esquerda!");}
  else if(sorte<agress){prepararAtaque();}
  else if(sorte<agress+15&&distancia<5){distancia++;tocar("passos",ladoAdv,0.8f);falar("Ele recuou.");}
  else if(sorte<agress+25){tocar("defesa",ladoAdv,0.8f);}
  else if(distancia>0){distancia--;tocar("passos",ladoAdv,0.9f);}
  atualizarStatus();agendarAdversario();}
 void prepararAtaque(){String[] adv=adversarios[adversario];
  boolean especial=rnd.nextInt(100)<Math.min(38,18+adversario*2);
  ataquePendente=especial?"especial":(rnd.nextBoolean()?"soco":"chute");
  tocar("grito",ladoAdv,0.9f);
  falar(especial?"Ele prepara o especial! Defenda!":(ladoAdv>0?"Golpe vindo da direita!":"Golpe vindo da esquerda!"));
  h.postDelayed(this::executarAtaque,650);}
 void executarAtaque(){if(!lutando||!roundAtivo||ataquePendente==null)return;
  String tipo=ataquePendente;ataquePendente=null;String[] adv=adversarios[adversario];
  int danoBase=Integer.parseInt(adv[4]);boolean especial=tipo.equals("especial");
  int alcance=especial?5:(tipo.equals("soco")?2:3);
  if(distancia>alcance){tocar("erro_ar",ladoAdv,1f);falar("Ele errou! Longe demais.");return;}
  if(especial)tocar(adv[2],ladoAdv,1f);
  else tocar(tipo.equals("soco")?"soco":"chute",ladoAdv,1f);
  int dano=especial?danoBase+8+rnd.nextInt(7):danoBase+rnd.nextInt(5);
  boolean defendendo=System.currentTimeMillis()<defesaAte;
  if(defendendo){dano=Math.max(1,dano/4);tocar("defesa",0,1f);falar("Você defendeu! Apanhou só "+dano+".");}
  vidaJog=Math.max(0,vidaJog-dano);energia=Math.min(100,energia+7);
  tocar("dano",0,0.9f);vibrar(defendendo?60:180);
  if(especial&&adv[2].equals("gelo")&&!defendendo){congeladoAte=System.currentTimeMillis()+1600;falar("Ele te congelou!");}
  else if(!defendendo)falar("Ele acertou! Você com "+vidaJog+" de vida.");
  marcos();atualizarStatus();if(arena!=null)arena.invalidate();
  if(vidaJog<=0)fimRound(false,"Você caiu!");}
 void fimRound(boolean jogadorVenceu,String motivo){if(!roundAtivo&&!lutando)return;
  roundAtivo=false;ataquePendente=null;tocar("queda",jogadorVenceu?ladoAdv:0,1f);tocar("gongo");
  if(jogadorVenceu){roundsJog++;tocar("aplausos",0,0.9f);}else roundsAdv++;
  falar(motivo+" Fim do round "+round+". Rounds: você "+roundsJog+", "+adversarios[adversario][0]+" "+roundsAdv+".");
  atualizarStatus();
  if(roundsJog>=2){h.postDelayed(this::acabaComEle,2200);return;}
  if(roundsAdv>=2){h.postDelayed(this::derrotaLuta,2200);return;}
  round++;h.postDelayed(this::novoRound,3000);}
 void acabaComEle(){if(!lutando)return;aguardandoFinal=true;tocar("torcida",0,1f);vibrar(200);
  LinearLayout l=tela("Acaba com ele!");
  info.setText(adversarios[adversario][0]+" está tonto, cambaleando. Aperte o botão Golpe final!");
  falar("Acaba com ele! Aperte o botão Golpe final!");
  botao(l,"Golpe final, "+lutadores[lutador][2],v->golpeFinal());
  botao(l,"Sair para o menu",v->menu());}
 void golpeFinal(){if(!aguardandoFinal)return;aguardandoFinal=false;lutando=false;
  tocar(lutadores[lutador][3],0,1f);vibrar(300);
  h.postDelayed(()->{tocar("golpe_final");tocar("queda");vibrar(400);},500);
  h.postDelayed(()->{tocar("vitoria");tocar("aplausos");vitoriaLuta();},1800);}
 void vitoriaLuta(){
  if(!campeonato){ // luta rápida separada: não toca no campeonato
   LinearLayout l=tela("Você venceu a luta rápida!");
   String texto="Você venceu "+adversarios[adversario][0]+" por "+roundsJog+" rounds a "+roundsAdv+
    " na luta rápida separada. Seu campeonato salvo continua do mesmo jeito, sem mistura.";
   info.setText(texto);falar(texto);
   botao(l,"Outra luta rápida separada",v->escolherLutador(false));
   botao(l,"Voltar ao menu",v->menu());return;}
  vitoriasCamp++;
  boolean ultimo=adversario>=adversarios.length-1;
  if(ultimo){
   prefs.edit().putBoolean("camp_salvo",false).putInt("progresso",0)
    .putInt("camp_adversario",0).putInt("camp_vitorias",0).apply();
   LinearLayout l=tela("Campeão da Arena!");
   String texto="Você derrotou o Imperador da Arena, venceu os "+adversarios.length+
    " adversários e é o campeão do "+NOME+"! Parabéns, "+lutadores[lutador][0]+"!";
   info.setText(texto);falar(texto);tocar("aplausos",0,1f);
   botao(l,"Novo campeonato",v->escolherLutador(true));
   botao(l,"Voltar ao menu",v->menu());return;}
  adversario++; // próximo adversário já fica salvo antes da tela entre lutas
  salvarCampeonato(false);
  entreLutas(); }
 void entreLutas(){entreLutas=true;final int gen=++geracaoEntre;
  LinearLayout l=tela("Próximo adversário");
  String texto="Você venceu! "+vitoriasCamp+(vitoriasCamp==1?" vitória":" vitórias")+" no campeonato. "+
   "Próximo adversário: "+adversarios[adversario][0]+", "+adversarios[adversario][1]+
   ". Luta "+(adversario+1)+" de "+adversarios.length+". Já vai começar. "+
   "Se quiser parar aqui, aperte Salvar campeonato.";
  info.setText(texto);falar(texto);
  botao(l,"Salvar campeonato e parar aqui",v->{geracaoEntre++;entreLutas=false;salvarCampeonato(true);
   botao(l,"Continuar campeonato agora, contra "+adversarios[adversario][0],vv->comecarProximaLuta());
   botao(l,"Voltar ao menu",vv->menu());});
  botao(l,"Lutar agora contra "+adversarios[adversario][0],v->comecarProximaLuta());
  botao(l,"Voltar ao menu",v->menu());
  h.postDelayed(()->{if(entreLutas&&gen==geracaoEntre)comecarProximaLuta();},9000);}
 void comecarProximaLuta(){if(!entreLutas)return;entreLutas=false;geracaoEntre++;
  roundsJog=0;roundsAdv=0;round=1;energia=30;aguardandoFinal=false;
  telaLuta();
  falar("Luta "+(adversario+1)+" de "+adversarios.length+". "+lutadores[lutador][0]+" contra "+
   adversarios[adversario][0]+", "+adversarios[adversario][1]+".");
  h.postDelayed(this::novoRound,3800);}
 void derrotaLuta(){lutando=false;tocar("derrota");
  LinearLayout l=tela("Você perdeu");
  String texto;
  if(campeonato){salvarCampeonato(false);
   texto="Fim da campanha por enquanto. "+adversarios[adversario][0]+" venceu por "+roundsAdv+" rounds a "+roundsJog+
    ". Você parou no adversário "+(adversario+1)+" de "+adversarios.length+", com "+vitoriasCamp+
    " vitórias. Seu campeonato ficou salvo aqui: tente de novo agora ou continue depois pelo menu.";
  }else texto=adversarios[adversario][0]+" venceu a luta rápida separada por "+roundsAdv+" rounds a "+roundsJog+
    ". Seu campeonato salvo não foi alterado.";
  info.setText(texto);falar(texto);
  botao(l,"Tentar de novo contra "+adversarios[adversario][0],
   v->{roundsJog=0;roundsAdv=0;round=1;energia=30;telaLuta();novoRound();});
  if(campeonato)botao(l,"Salvar campeonato",v->salvarCampeonato(true));
  botao(l,"Trocar de lutador",v->escolherLutador(campeonato,campeonato));
  botao(l,"Voltar ao menu",v->menu());}
 protected void onPause(){super.onPause();if(lutando)pausado=true;
  if(torcidaFundo!=null&&torcidaFundo.isPlaying())torcidaFundo.pause();}
 protected void onResume(){super.onResume();
  if(torcidaFundo!=null&&lutando&&roundAtivo)try{torcidaFundo.start();}catch(Exception e){}}
 protected void onDestroy(){pararTudo();if(tts!=null)tts.shutdown();if(pool!=null)pool.release();super.onDestroy();}
 class ArenaView extends View{Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  ArenaView(Context c){super(c);}
  protected void onDraw(Canvas cv){super.onDraw(cv);int w=getWidth(),hgt=getHeight();
   p.setColor(Color.rgb(60,20,20));cv.drawRect(0,0,w,hgt,p);
   p.setColor(Color.rgb(120,90,60));cv.drawRect(0,hgt*0.75f,w,hgt,p); // chão da arena
   // torcida: bolinhas coloridas atrás
   Random r=new Random(7);
   for(int i=0;i<70;i++){p.setColor(Color.rgb(120+r.nextInt(120),80+r.nextInt(100),60+r.nextInt(100)));
    cv.drawCircle(r.nextInt(Math.max(1,w)),r.nextInt(Math.max(1,(int)(hgt*0.35f))),8+r.nextInt(8),p);}
   desenharLutador(cv,w*0.30f,hgt*0.78f,Color.rgb(40,90,220),vidaJog);
   desenharLutador(cv,w*0.70f,hgt*0.78f,Color.rgb(200,40,40),vidaAdv);
   // barras de vida
   p.setColor(Color.GREEN);cv.drawRect(20,16,20+(w/2-40)*Math.max(0,vidaJog)/Math.max(1,vidaJogMax),40,p);
   p.setColor(Color.RED);float larg=(w/2-40)*Math.max(0,vidaAdv)/Math.max(1,vidaAdvMax);
   cv.drawRect(w-20-larg,16,w-20,40,p);}
  void desenharLutador(Canvas cv,float x,float base,int cor,int vida){
   float queda=vida<=0?base*0.12f:0;
   p.setColor(cor);cv.drawCircle(x,base-150+queda,42,p);              // cabeça
   p.setStrokeWidth(26);p.setStrokeCap(Paint.Cap.ROUND);
   cv.drawLine(x,base-110+queda,x,base-20+queda,p);                    // tronco
   cv.drawLine(x,base-90+queda,x+70,base-120+queda,p);                // braço soco
   cv.drawLine(x,base-90+queda,x-55,base-55+queda,p);                 // outro braço
   cv.drawLine(x,base-20+queda,x-45,base+queda,p);                    // perna
   cv.drawLine(x,base-20+queda,x+50,base+queda,p);}}}
