// Required deterministic chatbot; no optional external AI API.
const rules=[
 {terms:['salut','hello','buna','hey'],answer:'Salut! Sunt asistentul EMS. Cu ce te pot ajuta?'},
 {terms:['consum','consumption'],answer:'Consumul pe ore se vede in sectiunea Consumption, dupa selectarea dispozitivului si datei.'},
 {terms:['dispozitiv','device','contor'],answer:'Dispozitivele asociate contului apar in My devices.'},
 {terms:['alarma','alerta','notificare','notificar'],answer:'Primesti o alerta in timp real cand consumul orar depaseste limita setata a dispozitivului.'},
 {terms:['limita','prag','maxim'],answer:'Administratorul poate configura campul Max consumption (kWh/ora) pentru fiecare dispozitiv.'},
 {terms:['parola','password'],answer:'Pentru probleme cu parola, contacteaza administratorul prin acest chat.'},
 {terms:['admin','administrator'],answer:'Administratorul poate raspunde in conversatia aceasta, dupa ce trimiti mesajul.'},
 {terms:['rabbitmq','broker'],answer:'RabbitMQ transporta masuratorile de la simulator catre serviciile de monitorizare.'},
 {terms:['grafic','chart','istoric'],answer:'Graficul consumului afiseaza totalurile orare pentru ziua selectata.'},
 {terms:['login','autentificare','conectare'],answer:'Autentifica-te cu numele de utilizator si parola contului tau EMS.'},
 {terms:['simulator','simulare'],answer:'Simulatorul trimite citiri prin RabbitMQ; administratorul poate genera date pentru test.'},
 {terms:['asign','asoci','atribui'],answer:'Doar administratorul poate asocia un dispozitiv unui utilizator.'}
];
function answer(text){const normalized=text.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g,'');
 const rule=rules.find(r=>r.terms.some(term=>normalized.includes(term)));
 return rule?.answer||null;}
module.exports={rules,answer};
