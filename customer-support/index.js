const http=require('node:http');const mysql=require('mysql2/promise');
const {answer}=require('./rules');
const INTERNAL_TOKEN=process.env.INTERNAL_TOKEN||'';
let pool;
function respond(res,status,data){res.writeHead(status,{'Content-Type':'application/json','Cache-Control':'no-store'});res.end(JSON.stringify(data));}
async function readJson(req){let s='';for await(const chunk of req){s+=chunk;if(s.length>12000)throw Error('Message too large');}return JSON.parse(s||'{}');}
async function push(message){try{
 const response=await fetch('http://websocket-service:8090/internal/chat',{method:'POST',headers:{'Content-Type':'application/json','X-Internal-Token':INTERNAL_TOKEN},body:JSON.stringify(message),signal:AbortSignal.timeout(2000)});
 if(!response.ok)console.error('Chat delivery returned',response.status);
 }catch(e){console.error('Live delivery unavailable; history is saved:',e.message);}}
async function persist(senderId,recipientId,text,senderRole,kind){
 const [result]=await pool.execute('INSERT INTO support_messages(sender_id,recipient_id,text,sender_role,kind) VALUES (?,?,?,?,?)',[senderId,recipientId,text,senderRole,kind]);
 return {id:String(result.insertId),senderId,recipientId,text,senderRole,kind,createdAt:new Date().toISOString()};
}
async function handle(req,res){
 const path=new URL(req.url,'http://local').pathname;
 if(path==='/health')return respond(res,200,{status:'ok'});
 const id=String(req.headers['x-user-id']||''),role=req.headers['x-user-role'];
 if(!id||!['ADMIN','CLIENT'].includes(role))return respond(res,401,{error:'Authentication required'});
 try{
 if(req.method==='GET'&&path==='/api/support/conversations'){
  if(role!=='ADMIN')return respond(res,403,{error:'Admin only'});
  const [rows]=await pool.query("SELECT DISTINCT CASE WHEN sender_role='CLIENT' THEN sender_id ELSE recipient_id END AS userId FROM support_messages WHERE kind != 'BOT' ORDER BY userId");
  return respond(res,200,rows);
 }
 if(req.method==='GET'&&path==='/api/support/messages'){
  const target=role==='ADMIN'?new URL(req.url,'http://local').searchParams.get('userId'):id;
  if(!target||! /^[0-9a-f-]{36}$/i.test(target))return respond(res,400,{error:'Valid userId required'});
  const [rows]=await pool.execute("SELECT id,sender_id AS senderId,recipient_id AS recipientId,text,sender_role AS senderRole,kind,created_at AS createdAt FROM support_messages WHERE sender_id=? OR recipient_id=? ORDER BY id ASC LIMIT 500",[target,target]);
  return respond(res,200,rows.map(r=>({...r,id:String(r.id)})));
 }
 if(req.method==='POST'&&path==='/api/support/messages'){
  const data=await readJson(req),text=String(data.text||'').trim();
  if(!text||text.length>2000)return respond(res,400,{error:'Message must contain 1..2000 characters'});
  let recipientId;
  if(role==='CLIENT')recipientId='ADMIN';
  else {recipientId=String(data.recipientId||'');if(!/^[0-9a-f-]{36}$/i.test(recipientId))return respond(res,400,{error:'Valid client recipientId required'});}
  const message=await persist(id,recipientId,text,role,'HUMAN');await push(message);
  let autoReply=null;
  if(role==='CLIENT'){
   const matched=answer(text);
   if(matched){autoReply=await persist('BOT',id,matched,'BOT','BOT');await push(autoReply);}
   // Unknown messages remain visible to the administrator (no AI integration).
  }
  return respond(res,201,{message,autoReply,escalated:role==='CLIENT'&&!autoReply});
 }
 return respond(res,404,{error:'Not found'});
 }catch(e){console.error(e);return respond(res,500,{error:'Support service error'});}
}
async function start(){for(;;){try{
 pool=mysql.createPool({
  host:process.env.DB_HOST||'mysql',
  user:process.env.DB_USER||'support_app',
  password:process.env.DB_PASSWORD||'support_dev_pass',
  database:process.env.DB_NAME||'support_db',
  waitForConnections:true,
  connectionLimit:5,
  allowPublicKeyRetrieval:true
 });
 await pool.query(`CREATE TABLE IF NOT EXISTS support_messages (id BIGINT AUTO_INCREMENT PRIMARY KEY,sender_id VARCHAR(36) NOT NULL,recipient_id VARCHAR(36) NOT NULL,text VARCHAR(2000) NOT NULL,sender_role VARCHAR(16) NOT NULL,kind VARCHAR(16) NOT NULL,created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,INDEX ix_sender(sender_id),INDEX ix_recipient(recipient_id))`);
 break;
 }catch(e){console.error('Support DB unavailable:',e.message);await new Promise(r=>setTimeout(r,3000));}}
 http.createServer((req,res)=>{handle(req,res);}).listen(8091,'0.0.0.0',()=>console.log('Customer Support on 8091'));
}
start().catch(e=>{console.error(e);process.exit(1)});
