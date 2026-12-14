const crypto=require('node:crypto');
const secret=process.env.WS_TICKET_SECRET;
function makeTicket(identity){
 if(!secret||secret.length<32)throw Error('WS_TICKET_SECRET must contain 32+ characters');
 const data=Buffer.from(JSON.stringify({...identity,exp:Date.now()+30000,nonce:crypto.randomUUID()})).toString('base64url');
 const sig=crypto.createHmac('sha256',secret).update(data).digest('base64url');
 return data+'.'+sig;
}
function verifyTicket(ticket){
 if(!secret||!ticket||typeof ticket!=='string')throw Error('Invalid ticket');
 const [data,sig,extra]=ticket.split('.');if(!data||!sig||extra)throw Error('Invalid ticket');
 const expected=crypto.createHmac('sha256',secret).update(data).digest();
 const actual=Buffer.from(sig,'base64url');
 if(expected.length!==actual.length||!crypto.timingSafeEqual(expected,actual))throw Error('Invalid ticket signature');
 const t=JSON.parse(Buffer.from(data,'base64url').toString());
 if(!t.userId||!['ADMIN','CLIENT'].includes(t.role)||!t.nonce||Date.now()>t.exp)throw Error('Expired/invalid ticket');
 return t;
}
module.exports={makeTicket,verifyTicket};
