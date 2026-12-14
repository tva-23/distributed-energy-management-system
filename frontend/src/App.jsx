import React, {useEffect,useState,useCallback} from 'react';
import {Alerts,SupportChat,useChannel} from './Realtime.jsx';
import {Activity, Gauge, Users, Layers, LogOut, Plus, Trash2, Pencil, Link2, Unlink,
  Zap, ShieldCheck, ArrowRight, RefreshCw, AlertCircle, X, CheckCircle2, Cpu, LayoutDashboard, BarChart3, MessageCircle, Bell} from 'lucide-react';

const emptyUser={username:'',password:'',fullName:'',email:'',role:'CLIENT'};
const emptyDevice={name:'',maxConsumption:'',description:''};
function parseError(body, status){return body?.error||body?.message||`HTTP ${status}`;}
async function request(path, token, options={}){
  const response=await fetch(path,{...options,headers:{'Content-Type':'application/json',
    ...(token?{Authorization:`Bearer ${token}`} :{}),...(options.headers||{})}});
  const text=await response.text();
  let data=null;try{data=text?JSON.parse(text):null;}catch{data=text;}
  if(!response.ok)throw Error(parseError(data,response.status));
  return data;
}
function Modal({title,subtitle,children,onClose}){
  return <div className="overlay" onMouseDown={onClose}><div className="modal" onMouseDown={e=>e.stopPropagation()}>
    <div className="modal-head"><div><h2>{title}</h2>{subtitle&&<p>{subtitle}</p>}</div><button className="icon-btn" onClick={onClose} aria-label="Close"><X size={20}/></button></div>{children}</div></div>;
}
function AuthScreen({onAuthenticated}){
  const [mode,setMode]=useState('login');const [form,setForm]=useState({username:'',password:'',fullName:'',email:''});
  const [error,setError]=useState('');const [loading,setLoading]=useState(false);
  async function submit(e){e.preventDefault();setError('');setLoading(true);
    try{const data=await request(`/auth/${mode}`,null,{method:'POST',body:JSON.stringify(form)});onAuthenticated(data);}
    catch(err){setError(err.message)}finally{setLoading(false)}
  }
  return <main className="auth-shell"><div className="auth-left">
    <div className="brand"><span className="brand-mark"><Zap size={22}/></span><span>GridPulse<span className="brand-dot">.</span></span></div>
    <div className="hero-content"><span className="eyebrow"><span className="live-dot"/> ENERGY INTELLIGENCE PLATFORM</span>
      <h1>Every watt.<br/><em>Under control.</em></h1><p>A modern command center for your connected energy devices. Monitor your infrastructure and manage access in one place.</p>
      <div className="hero-features"><span><ShieldCheck size={17}/> Role-based access</span><span><Activity size={17}/> Device monitoring</span></div>
    </div><div className="auth-foot">DISTRIBUTED SYSTEMS · ASSIGNMENT 3</div>
  </div><div className="auth-right"><div className="auth-card">
    <div className="mini-brand"><Zap size={18}/> GRIDPULSE EMS</div><h2>{mode==='login'?'Welcome back':'Create an account'}</h2>
    <p className="muted">{mode==='login'?'Sign in to your energy management dashboard.':'New accounts automatically receive Client access.'}</p>
    {error&&<div className="error"><AlertCircle size={16}/>{error}</div>}
    <form onSubmit={submit} className="stack">{mode==='register'&&<><label>Full name<input required value={form.fullName} onChange={e=>setForm({...form,fullName:e.target.value})} placeholder="Alex Morgan"/></label>
    <label>Email<input required type="email" value={form.email} onChange={e=>setForm({...form,email:e.target.value})} placeholder="alex@example.com"/></label></>}
    <label>Username<input required value={form.username} onChange={e=>setForm({...form,username:e.target.value})} placeholder="Your username" autoComplete="username"/></label>
    <label>Password<input required minLength={mode==='register'?8:undefined} type="password" value={form.password} onChange={e=>setForm({...form,password:e.target.value})} placeholder="••••••••" autoComplete={mode==='login'?'current-password':'new-password'}/></label>
    <button className="primary full" disabled={loading}>{loading?'Please wait…':mode==='login'?'Sign in':'Create account'}<ArrowRight size={18}/></button></form>
    <div className="auth-switch">{mode==='login'?"Don't have an account? ":'Already registered? '}
      <button className="link" onClick={()=>{setMode(mode==='login'?'register':'login');setError('')}}>{mode==='login'?'Register as client':'Sign in'}</button></div>
  </div></div></main>;
}
function Stat({label,value,icon:Icon,note}){return <div className="stat"><div className="stat-top"><span>{label}</span><span className="stat-icon"><Icon size={19}/></span></div><div className="stat-value">{value}</div><div className="stat-note">{note}</div></div>}
function UserForm({initial,save,onClose}){
  const [v,setV]=useState(initial?{...initial,password:''}:emptyUser);const [busy,setBusy]=useState(false);const [error,setError]=useState('');
  async function submit(e){e.preventDefault();setBusy(true);setError('');try{await save(v);onClose()}catch(err){setError(err.message)}finally{setBusy(false)}}
  return <form className="stack" onSubmit={submit}>{error&&<div className="error">{error}</div>}
    <label>Username<input required value={v.username} onChange={e=>setV({...v,username:e.target.value})}/></label>
    <label>Full name<input required value={v.fullName} onChange={e=>setV({...v,fullName:e.target.value})}/></label>
    <label>Email<input required type="email" value={v.email} onChange={e=>setV({...v,email:e.target.value})}/></label>
    <label>Password <span className="muted">{initial?'(leave empty to keep current password)':'(min. 8 characters)'}</span><input type="password" minLength={8} required={!initial} value={v.password} onChange={e=>setV({...v,password:e.target.value})}/></label>
    <label>Role<select value={v.role} onChange={e=>setV({...v,role:e.target.value})}><option value="CLIENT">Client</option><option value="ADMIN">Administrator</option></select></label>
    <div className="modal-actions"><button type="button" className="secondary" onClick={onClose}>Cancel</button><button className="primary" disabled={busy}>{busy?'Saving…':'Save user'}</button></div>
  </form>;
}
function DeviceForm({initial,save,onClose}){
  const [v,setV]=useState(initial||emptyDevice);const [busy,setBusy]=useState(false);const [error,setError]=useState('');
  async function submit(e){e.preventDefault();setBusy(true);setError('');try{await save({...v,maxConsumption:Number(v.maxConsumption)});onClose()}catch(err){setError(err.message)}finally{setBusy(false)}}
  return <form className="stack" onSubmit={submit}>{error&&<div className="error">{error}</div>}
    <label>Device name<input required value={v.name} onChange={e=>setV({...v,name:e.target.value})} placeholder="Smart Meter – Office"/></label>
    <label>Maximum consumption (kWh)<input required type="number" min="0.01" step="0.01" value={v.maxConsumption} onChange={e=>setV({...v,maxConsumption:e.target.value})}/></label>
    <label>Description<textarea rows="3" value={v.description||''} onChange={e=>setV({...v,description:e.target.value})} placeholder="Device location or technical notes"/></label>
    <div className="modal-actions"><button type="button" className="secondary" onClick={onClose}>Cancel</button><button className="primary" disabled={busy}>{busy?'Saving…':'Save device'}</button></div>
  </form>;
}

function ConsumptionChart({devices,token}){
  const [deviceId,setDeviceId]=useState('');
  const [day,setDay]=useState(()=>{const d=new Date();return `${d.getFullYear()}-${String(d.getMonth()+1).padStart(2,'0')}-${String(d.getDate()).padStart(2,'0')}`;});
  const [data,setData]=useState([]),[error,setError]=useState(''),[loading,setLoading]=useState(false);
  useEffect(()=>{if(!devices.some(d=>d.id===deviceId))setDeviceId(devices[0]?.id||'');},[devices,deviceId]);
  useEffect(()=>{
    if(!deviceId){setData([]);return;}
    let active=true;setLoading(true);setError('');
    request(`/api/monitoring/devices/${encodeURIComponent(deviceId)}/daily?day=${day}`,token)
      .then(rows=>{if(active)setData(rows);}).catch(e=>{if(active){setError(e.message);setData([]);}})
      .finally(()=>{if(active)setLoading(false);});
    return()=>{active=false};
  },[deviceId,day,token]);
  const hourly=Array.from({length:24},(_,h)=>{
    const row=data.find(r=>Number(String(r.hour_start).slice(11,13))===h);
    return {hour:h,value:row?Number(row.total_kwh):0};
  });
  const max=Math.max(0.1,...hourly.map(h=>h.value));
  return <div className="panel consumption-panel">
    <div className="panel-heading"><div><h2>Historical energy consumption</h2><p>Hourly energy usage for your devices (kWh)</p></div><BarChart3 size={23}/></div>
    <div className="chart-filters"><label>Device <select value={deviceId} onChange={e=>setDeviceId(e.target.value)}>{devices.map(d=><option key={d.id} value={d.id}>{d.name}</option>)}</select></label>
      <label>Day <input type="date" value={day} onChange={e=>setDay(e.target.value)}/></label></div>
    {!devices.length?<div className="empty">No devices assigned to your account.</div>:
    <>{error&&<div className="error">{error}</div>}{loading&&<p className="muted">Loading consumption…</p>}
    <div className="chart-scroll"><div className="bar-chart" role="img" aria-label="Hourly consumption chart">
      {hourly.map(({hour,value})=><div key={hour} className="bar-slot" title={`${hour}:00 – ${value.toFixed(5)} kWh`}>
        <span className="bar-number">{value>0?value.toFixed(2):''}</span>
        <div className="bar-track"><div className="bar-fill" style={{height:`${value/max*100}%`}}/></div>
        <small>{String(hour).padStart(2,'0')}</small></div>)}
    </div></div><p className="muted">X: hour (00–23) · Y: energy consumed (kWh) · Daily total: {hourly.reduce((s,h)=>s+h.value,0).toFixed(5)} kWh</p></>}
  </div>;
}

function Dashboard({session,onLogout}){
  const admin=session.role==='ADMIN';const [section,setSection]=useState('overview');
  const [users,setUsers]=useState([]);const [devices,setDevices]=useState([]);const [notice,setNotice]=useState('');
  const [error,setError]=useState('');const [busy,setBusy]=useState(false);const [modal,setModal]=useState(null);const token=session.token;
  // Keep the notification socket alive across all pages, including dashboard and chat.
  const [alerts,setAlerts]=useState([]);
  const alertsConnected=useChannel(token,'notifications',event=>{
    if(event.type==='OVERCONSUMPTION')setAlerts(previous=>[event,...previous].slice(0,30));
  });
  const refresh=useCallback(async()=>{
    setBusy(true);setError('');try{
      if(admin){const [us,ds]=await Promise.all([request('/api/users',token),request('/api/devices',token)]);setUsers(us);setDevices(ds)}
      else setDevices(await request('/api/devices/mine',token));
    }catch(err){setError(err.message);if(/token|unauthorized|expired/i.test(err.message))onLogout();}
    finally{setBusy(false)}
  },[admin,token,onLogout]);
  useEffect(()=>{refresh()},[refresh]);
  async function act(fn){setError('');setNotice('');try{await fn();await refresh();setNotice('Changes saved successfully.')}catch(err){setError(err.message)}}
  const assigned=devices.filter(d=>d.assignedUserId).length;
  async function saveUser(v){await actRequest(`/api/users${modal?.data?`/${modal.data.id}`:''}`,modal?.data?'PUT':'POST',v)}
  async function saveDevice(v){await actRequest(`/api/devices${modal?.data?`/${modal.data.id}`:''}`,modal?.data?'PUT':'POST',v)}
  async function actRequest(path,method,body){await request(path,token,{method,body:JSON.stringify(body)});await refresh();setNotice('Changes saved successfully.');}
  async function remove(path,message){if(!window.confirm(message))return;await act(()=>request(path,token,{method:'DELETE'}))}
  async function assign(id,userId){await act(()=>request(`/api/devices/${id}/assignment`,token,{method:'PUT',body:JSON.stringify({userId})}));}
  const menu=admin?[['overview',LayoutDashboard,'Overview'],['users',Users,'Users'],['devices',Cpu,'Devices'],['support',MessageCircle,'Support']]:[['overview',LayoutDashboard,'My dashboard'],['devices',Cpu,'My devices'],['consumption',BarChart3,'Consumption'],['alerts',Bell,'Alerts'],['support',MessageCircle,'Support']];
  return <div className="app-shell"><aside className="sidebar"><div className="brand"><span className="brand-mark"><Zap size={21}/></span><span>GridPulse<span className="brand-dot">.</span></span></div>
    <div className="nav-label">WORKSPACE</div><nav>{menu.map(([id,Icon,label])=><button key={id} className={`nav-item ${section===id?'active':''}`} onClick={()=>setSection(id)}><Icon size={19}/>{label}</button>)}</nav>
    <div className="sidebar-bottom"><span className="nav-label">YOUR ACCOUNT</span><div className="account"><div className="avatar">{session.username.slice(0,2).toUpperCase()}</div><div className="account-text"><strong>{session.username}</strong><small>{admin?'Administrator':'Client'}</small></div></div><button className="signout" onClick={onLogout}><LogOut size={17}/> Sign out</button></div>
  </aside><div className="main-area"><header className="topbar"><div className="breadcrumbs">Workspace <span>/</span> {section==='overview'?'Overview':section==='users'?'User management':section==='consumption'?'Consumption':section==='support'?'Support':section==='alerts'?'Alerts':admin?'Device management':'My devices'}</div><div className="header-right">{!admin&&<button className="text-button" onClick={()=>setSection('alerts')}><Bell size={16}/> Alerts ({alerts.length})</button>}<span className="status"><span className="live-dot"/> System online</span><span className="role-tag">{session.role}</span></div></header>
    <main className="content"><div className="page-heading"><div><div className="eyebrow dark">ENERGY MANAGEMENT SYSTEM</div><h1>{section==='overview'?'Energy overview':section==='users'?'User management':section==='consumption'?'Historical consumption':section==='support'?'Customer support':section==='alerts'?'Live alerts':admin?'Device management':'My devices'}</h1>
      <p>{section==='overview'?admin?'Manage devices and access to your connected infrastructure.':'Your assigned energy metering devices in one place.':section==='users'?'Create and manage platform accounts and permissions.':section==='consumption'?'Explore your energy usage by day and device.':section==='support'?'Real-time messages and rule-based help.':section==='alerts'?'Overconsumption notifications from your devices.':admin?'Configure smart meters and their user associations.':'Meters currently linked to your account.'}</p></div>
      <div className="actions"><button className="secondary" onClick={refresh} disabled={busy}><RefreshCw size={17} className={busy?'spin':''}/> Refresh</button>
      {admin&&section==='users'&&<button className="primary" onClick={()=>setModal({type:'user'})}><Plus size={18}/> New user</button>}
      {admin&&section==='devices'&&<button className="primary" onClick={()=>setModal({type:'device'})}><Plus size={18}/> Add device</button>}</div></div>
      {error&&<div className="error"><AlertCircle size={17}/>{error}</div>}
      {notice&&<div className="success"><CheckCircle2 size={17}/>{notice}<button className="icon-btn" onClick={()=>setNotice('')}><X size={15}/></button></div>}
      {section==='overview'&&<><div className="stats-grid"><Stat label={admin?'Total devices':'My devices'} value={devices.length} icon={Cpu} note="Registered energy meters"/>
        <Stat label="Assigned devices" value={assigned} icon={Link2} note="Connected to user accounts"/>
        <Stat label={admin?'Total users':'Your access'} value={admin?users.length:'Client'} icon={admin?Users:ShieldCheck} note={admin?'Registered platform accounts':'Role-based authorization'}/></div>
        <div className="panel"><div className="panel-heading"><div><h2>Devices snapshot</h2><p>A quick look at registered smart meters</p></div><button className="text-button" onClick={()=>setSection('devices')}>View all <ArrowRight size={16}/></button></div>
          <DeviceTable devices={devices.slice(0,5)} users={users} admin={false}/></div></>}
      {section==='consumption'&&!admin&&<ConsumptionChart devices={devices} token={token}/>}
      {section==='support'&&<SupportChat token={token} admin={admin}/>}
      {section==='alerts'&&!admin&&<Alerts items={alerts} connected={alertsConnected}/>}
      {section==='users'&&admin&&<div className="panel"><div className="panel-heading"><div><h2>All accounts <span className="count">{users.length}</span></h2><p>Administrators can manage user profiles and roles</p></div></div>
        <div className="table-wrap"><table><thead><tr><th>USER</th><th>USERNAME</th><th>ROLE</th><th>EMAIL</th><th className="right">ACTIONS</th></tr></thead>
          <tbody>{users.map(u=><tr key={u.id}><td><div className="person"><span className="small-avatar">{u.fullName.slice(0,1)}</span><b>{u.fullName}</b></div></td><td>{u.username}</td><td><span className={`pill ${u.role==='ADMIN'?'admin-pill':''}`}>{u.role}</span></td><td>{u.email}</td><td className="right"><button className="table-action" title="Edit user" onClick={()=>setModal({type:'user',data:u})}><Pencil size={17}/></button><button className="table-action danger" disabled={u.id===session.userId} title="Delete user" onClick={()=>remove(`/api/users/${u.id}`,`Delete user ${u.username}? Their devices will be unassigned.`)}><Trash2 size={17}/></button></td></tr>)}</tbody></table>
          {users.length===0&&<div className="empty">No users found.</div>}</div></div>}
      {section==='devices'&&<div className="panel"><div className="panel-heading"><div><h2>{admin?'All devices':'Assigned devices'} <span className="count">{devices.length}</span></h2><p>{admin?'Edit devices and link them to users':'Your current device inventory'}</p></div></div>
        <DeviceTable devices={devices} users={users} admin={admin} onEdit={d=>setModal({type:'device',data:d})} onDelete={d=>remove(`/api/devices/${d.id}`,`Delete device ${d.name}?`)} onAssign={(d)=>setModal({type:'assign',data:d})} onUnassign={d=>act(()=>request(`/api/devices/${d.id}/assignment`,token,{method:'DELETE'}))}/></div>}
      <div className="footer">GRIDPULSE EMS <span>•</span> DISTRIBUTED SYSTEMS 2026–2027</div>
    </main></div>
    {modal?.type==='user'&&<Modal title={modal.data?'Edit user':'New user'} subtitle="Manage account details and access role" onClose={()=>setModal(null)}><UserForm initial={modal.data} onClose={()=>setModal(null)} save={saveUser}/></Modal>}
    {modal?.type==='device'&&<Modal title={modal.data?'Edit device':'Add device'} subtitle="Smart metering device configuration" onClose={()=>setModal(null)}><DeviceForm initial={modal.data} onClose={()=>setModal(null)} save={saveDevice}/></Modal>}
    {modal?.type==='assign'&&<Modal title="Assign device" subtitle={modal.data.name} onClose={()=>setModal(null)}><div className="stack"><label>Choose a user<select id="selected-user" defaultValue=""><option value="" disabled>Select account</option>{users.map(u=><option key={u.id} value={u.id}>{u.fullName} ({u.username})</option>)}</select></label>
      <div className="modal-actions"><button className="secondary" onClick={()=>setModal(null)}>Cancel</button><button className="primary" onClick={async()=>{const id=document.getElementById('selected-user').value;if(!id){setError('Select a user first');return;}await assign(modal.data.id,id);setModal(null)}}>Assign device</button></div></div></Modal>}
  </div>;
}
function DeviceTable({devices,users,admin,onEdit,onDelete,onAssign,onUnassign}){
  return <div className="table-wrap"><table><thead><tr><th>DEVICE</th><th>MAX CONSUMPTION</th><th>ASSIGNED TO</th>{admin&&<th className="right">ACTIONS</th>}</tr></thead><tbody>{devices.map(d=>{
    const owner=users.find(u=>u.id===d.assignedUserId);
    return <tr key={d.id}><td><div className="device-name"><span className="device-icon"><Gauge size={20}/></span><span><b>{d.name}</b><small>{d.description||'Smart energy meter'}</small></span></div></td>
      <td><strong>{Number(d.maxConsumption).toLocaleString(undefined,{maximumFractionDigits:2})}</strong> <span className="muted">kWh</span></td>
      <td>{d.assignedUserId?<span className="owner"><span className="tiny-dot"/>{owner?owner.username:admin?'Unknown user':'You'}</span>:<span className="unassigned">Unassigned</span>}</td>
      {admin&&<td className="right"><button className="table-action" title="Edit device" onClick={()=>onEdit(d)}><Pencil size={17}/></button><button className="table-action" title="Assign device" onClick={()=>onAssign(d)}><Link2 size={17}/></button>
      {d.assignedUserId&&<button className="table-action" title="Unassign device" onClick={()=>onUnassign(d)}><Unlink size={17}/></button>}
      <button className="table-action danger" title="Delete device" onClick={()=>onDelete(d)}><Trash2 size={17}/></button></td>}</tr>;
  })}</tbody></table>{devices.length===0&&<div className="empty"><Layers size={28}/> No devices to display.</div>}</div>;
}
export default function App(){
  const [session,setSession]=useState(()=>{try{return JSON.parse(sessionStorage.getItem('ems_session')||'null')}catch{return null}});
  const login=data=>{sessionStorage.setItem('ems_session',JSON.stringify(data));setSession(data)};
  const logout=useCallback(()=>{sessionStorage.removeItem('ems_session');setSession(null)},[]);
  return session?<Dashboard session={session} onLogout={logout}/>:<AuthScreen onAuthenticated={login}/>;
}
