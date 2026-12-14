const http=require('node:http');
const {WebSocketServer,WebSocket}=require('ws');const amqp=require('amqplib');
const {makeTicket,verifyTicket}=require('./ticket');
const INTERNAL_TOKEN=process.env.INTERNAL_TOKEN||'';
const url=process.env.AMQP_URL||'amqp://ems:ems_dev_password@rabbitmq:5672';
const wssChat=new WebSocketServer({noServer:true}),wssAlerts=new WebSocketServer({noServer:true});
const sockets=new Map(),usedTickets=new Map();
function sendTo(userId,kind,payload){
 for(const c of sockets.values())if(c.userId===userId&&c.kind===kind&&c.ws.readyState===WebSocket.OPEN)c.ws.send(JSON.stringify(payload));
}
function deliverChat(message){
 const recipients=new Set([String(message.senderId),String(message.recipientId)]);
 // Admin can watch user conversations. Broadcast to connected administrators, never other clients.
 for(const c of sockets.values())if(c.kind==='chat'&&c.ws.readyState===WebSocket.OPEN&&(c.role==='ADMIN'||recipients.has(c.userId)))c.ws.send(JSON.stringify({type:'chat',message}));
}
const server=http.createServer(async(req,res)=>{
 function output(status,data){res.writeHead(status,{'Content-Type':'application/json','Cache-Control':'no-store'});res.end(JSON.stringify(data));}
 const u=new URL(req.url,'http://local');
 if(u.pathname==='/health')return output(200,{status:'ok'});
 if(req.method==='POST'&&u.pathname==='/api/realtime/ticket'){
  const id=req.headers['x-user-id'],role=req.headers['x-user-role'];
  if(!id||!['ADMIN','CLIENT'].includes(role))return output(401,{error:'Authentication required'});
  return output(200,{ticket:makeTicket({userId:String(id),role:String(role)})});
 }
 if(req.method==='POST'&&u.pathname==='/internal/chat'){
  if(!INTERNAL_TOKEN||req.headers['x-internal-token']!==INTERNAL_TOKEN)return output(403,{error:'Forbidden'});
  let body='';for await(const chunk of req){body+=chunk;if(body.length>30000)return output(413,{error:'Too large'});}
  try{const msg=JSON.parse(body);if(!msg.senderId||!msg.recipientId||!msg.text)return output(400,{error:'Bad message'});deliverChat(msg);return output(202,{delivered:true});}
  catch{return output(400,{error:'Invalid JSON'});}
 }
 return output(404,{error:'Not found'});
});
server.on('upgrade',(req,socket,head)=>{
 try{
  const u=new URL(req.url,'http://local');if(!['/ws/chat','/ws/notifications'].includes(u.pathname))throw Error('Bad route');
  const ticket=verifyTicket(u.searchParams.get('ticket'));
  if(usedTickets.has(ticket.nonce))throw Error('Ticket already used');
  usedTickets.set(ticket.nonce,ticket.exp);
  for(const [k,exp] of usedTickets)if(exp<Date.now())usedTickets.delete(k);
  const kind=u.pathname==='/ws/chat'?'chat':'alerts';const wss=kind==='chat'?wssChat:wssAlerts;
  wss.handleUpgrade(req,socket,head,ws=>{const key=Symbol();sockets.set(key,{ws,userId:ticket.userId,role:ticket.role,kind});
   ws.on('close',()=>sockets.delete(key));ws.on('error',()=>sockets.delete(key));
   ws.on('message',()=>ws.close(1008,'Use REST API for outgoing messages'));
   ws.send(JSON.stringify({type:'connected',channel:kind}));});
 }catch(e){socket.write('HTTP/1.1 401 Unauthorized\r\nConnection: close\r\n\r\n');socket.destroy();}
});
async function consume(){for(;;){try{
 const conn=await amqp.connect(url);const ch=await conn.createChannel();
 await ch.assertExchange('ems.notifications','fanout',{durable:true});
 await ch.assertQueue('websocket.notifications',{durable:true});
 await ch.bindQueue('websocket.notifications','ems.notifications','');
 await ch.consume('websocket.notifications',msg=>{if(!msg)return;try{
  const event=JSON.parse(msg.content.toString());if(event.type==='OVERCONSUMPTION'&&event.userId)sendTo(String(event.userId),'alerts',event);
  ch.ack(msg);
 }catch(e){console.error(e);ch.nack(msg,false,false);}},{noAck:false});
 await new Promise(resolve=>conn.on('close',resolve));
 }catch(e){console.error('Notification channel:',e.message);}await new Promise(r=>setTimeout(r,3000));}}
server.listen(8090,'0.0.0.0',()=>console.log('WebSocket transport on :8090'));consume();
