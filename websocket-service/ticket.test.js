process.env.WS_TICKET_SECRET='123456789012345678901234567890123456';
const {test}=require('node:test'),assert=require('node:assert/strict');const {makeTicket,verifyTicket}=require('./ticket');
test('signed ticket roundtrip',()=>{const t=makeTicket({userId:'abc',role:'CLIENT'});assert.equal(verifyTicket(t).userId,'abc');});
test('tampered ticket rejected',()=>{const t=makeTicket({userId:'abc',role:'CLIENT'});assert.throws(()=>verifyTicket(t.slice(0,-2)+'xx'));});
