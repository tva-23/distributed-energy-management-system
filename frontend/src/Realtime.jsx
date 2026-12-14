import React,{useEffect,useRef,useState} from 'react';
import {MessageCircle,Bell,Send,RefreshCw} from 'lucide-react';
async function api(path,token,options={}){
 const r=await fetch(path,{...options,headers:{Authorization:`Bearer ${token}`,'Content-Type':'application/json',...(options.headers||{})}});
 if(!r.ok)throw Error(`HTTP ${r.status}`);return r.json();
}
export function useChannel(token,kind,onMessage){
 const handler=useRef(onMessage);handler.current=onMessage;
 const [connected,setConnected]=useState(false);
 useEffect(()=>{
  let ws,disposed=false,retry;
  async function connect(){try{
    const {ticket}=await api('/api/realtime/ticket',token,{method:'POST'});
    if(disposed)return;
    ws=new WebSocket(`${location.protocol==='https:'?'wss':'ws'}://${location.host}/ws/${kind}?ticket=${encodeURIComponent(ticket)}`);
    ws.onopen=()=>setConnected(true);ws.onmessage=e=>{try{handler.current(JSON.parse(e.data))}catch{}};
    ws.onclose=()=>{setConnected(false);if(!disposed)retry=setTimeout(connect,2500)};
    ws.onerror=()=>ws.close();
  }catch{setConnected(false);if(!disposed)retry=setTimeout(connect,3000)}}
  connect();return()=>{disposed=true;clearTimeout(retry);if(ws)ws.close()};
 },[token,kind]);return connected;
}
export function Alerts({items,connected}){
 return <div className="panel realtime-panel"><div className="panel-heading"><div><h2><Bell size={17}/> Live consumption alerts</h2><p>{connected?'WebSocket connected':'Reconnecting to notifications…'}</p></div><span className="count">{items.length}</span></div>
 <div className="realtime-body">{items.length===0?<p className="muted">No new alerts in this session. Alerts arrive when the hourly device total exceeds its configured maximum.</p>:
 items.map((item,i)=><div className="alert-item" key={`${item.deviceId}-${item.hour}-${i}`}><b>Overconsumption: {item.deviceId}</b><span>{item.hour} · {item.totalKwh} kWh / limit {item.thresholdKwh} kWh</span></div>)}</div></div>;
}
export function SupportChat({token,admin}){
 const [users,setUsers]=useState([]),[target,setTarget]=useState(''),[messages,setMessages]=useState([]),[draft,setDraft]=useState(''),[error,setError]=useState(''),[sending,setSending]=useState(false);
 const scroll=useRef();
 async function refreshUsers(){if(admin){try{const u=await api('/api/support/conversations',token);setUsers(u);setTarget(t=>t||u[0]?.userId||'')}catch(e){setError(e.message)}}}
 async function refreshMessages(userId=target){if(admin&&!userId){setMessages([]);return}try{const qs=admin?`?userId=${encodeURIComponent(userId)}`:'';setMessages(await api('/api/support/messages'+qs,token))}catch(e){setError(e.message)}}
 useEffect(()=>{refreshUsers()},[token,admin]);
 useEffect(()=>{refreshMessages()},[token,admin,target]);
 const connected=useChannel(token,'chat',event=>{
  if(event.type!=='chat')return;
  const m=event.message;
  if(!admin||m.senderId===target||m.recipientId===target) setMessages(previous=>previous.some(p=>String(p.id)===String(m.id))?previous:[...previous,m]);
  if(admin)refreshUsers();
 });
 useEffect(()=>{scroll.current?.scrollTo({top:scroll.current.scrollHeight,behavior:'smooth'})},[messages]);
 async function send(e){e.preventDefault();if(!draft.trim()||(admin&&!target))return;
  setSending(true);setError('');try{
   const body={text:draft.trim(),...(admin?{recipientId:target}:{})};setDraft('');
   await api('/api/support/messages',token,{method:'POST',body:JSON.stringify(body)});
   await refreshMessages();if(admin)await refreshUsers();
  }catch(e){setError(e.message)}finally{setSending(false)}
 }
 return <div className="panel chat-panel"><div className="panel-heading"><div><h2><MessageCircle size={18}/> Customer support</h2><p>{connected?'Live chat connected':'Waiting for WebSocket…'} · 12 automatic support rules</p></div><button className="text-button" onClick={()=>{refreshUsers();refreshMessages()}}><RefreshCw size={15}/> Refresh</button></div>
 <div className="chat-layout">{admin&&<aside className="chat-users"><b>Client conversations</b>{users.length===0&&<p>No conversations yet.</p>}{users.map(u=><button className={target===u.userId?'chosen':''} key={u.userId} onClick={()=>setTarget(u.userId)}>{u.userId}</button>)}</aside>}
 <section className="chat-main"><div className="chat-messages" ref={scroll}>{messages.length===0?<p className="muted">{admin?'Select a client conversation.':'Ask a common question or write to an administrator.'}</p>:messages.map(m=><div key={m.id} className={'chat-bubble '+(m.senderRole==='BOT'?'chat-bot':m.senderRole==='ADMIN'?'chat-admin':'chat-client')}><small>{m.senderRole==='BOT'?'Auto assistant':m.senderRole==='ADMIN'?'Administrator':'Client'}</small><div>{m.text}</div></div>)}</div>
 {error&&<div className="error">{error}</div>}<form className="chat-compose" onSubmit={send}><input aria-label="Chat message" placeholder={admin?'Reply to selected client…':'Type a support question…'} maxLength={2000} value={draft} onChange={e=>setDraft(e.target.value)}/><button className="primary" disabled={sending||admin&&!target||!draft.trim()}><Send size={17}/> Send</button></form></section></div></div>;
}
